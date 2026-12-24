package dev.aptitudes.ability;

import dev.aptitudes.logic.HealRules;
import dev.aptitudes.Aptitudes;
import dev.aptitudes.data.ModAttachments;
import dev.aptitudes.logic.AttributeApplier;
import dev.aptitudes.role.AffinityRules;
import dev.aptitudes.role.Element;
import dev.aptitudes.role.ElementProgress;
import dev.aptitudes.role.ElementTable;
import dev.aptitudes.role.Fusion;
import dev.aptitudes.role.Role;
import dev.aptitudes.role.RoleData;
import dev.aptitudes.role.RoleManager;
import dev.aptitudes.util.SessionCleanup;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * V103 (fase 2): afinidad por uso de los elementos del Chamán, con sus pasivas de combate (nivel 2, solo el elemento activo) y
 * su utilidad fuera de combate (nivel 3, cualquier elemento colocado). Cifras en {@link AffinityRules}; los puntos se guardan
 * en {@link ElementProgress}. Luz y Sombra, desde la fase 3.
 *
 * <p>Cada lanzamiento da afinidad una sola vez, cuando se conocen sus elementos ({@link #onCast}) y un objetivo válido (el daño
 * o la curación que causa, quizá ticks después). El identificador de lanzamiento de {@link CombatEvents} une las dos mitades.
 */
public final class ElementEvolution {
	private static final int MAX_CASTS = 16;
	private static final int MAX_TARGETS = 64;
	/** La pantalla se actualiza cada tantos puntos, no con cada lanzamiento. */
	private static final int SYNC_STEP = 5;

	private static final Identifier SPEED = Aptitudes.id("affinity/speed");
	private static final Identifier GLIDE = Aptitudes.id("affinity/glide");
	private static final Identifier ARMOR = Aptitudes.id("affinity/armor");
	private static final Identifier BREAK_SPEED = Aptitudes.id("affinity/break_speed");

	private static final Map<Item, Item> SMELTED = Map.of(Items.RAW_IRON, Items.IRON_INGOT, Items.RAW_COPPER, Items.COPPER_INGOT,
			Items.RAW_GOLD, Items.GOLD_INGOT);

	private static final class Cast {
		private List<String> elements;
		private UUID target;
		private boolean paid;
	}

	/** Mapa que olvida su entrada más antigua al pasarse de {@code limit}. */
	private static <K, V> Map<K, V> bounded(int limit) {
		return new LinkedHashMap<>() {
			@Override
			protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
				return size() > limit;
			}
		};
	}

	private static final class State {
		private final Map<Long, Cast> casts = bounded(MAX_CASTS);
		private final Map<UUID, Integer> targets = bounded(MAX_TARGETS);
		private long windUntil;
		private long waterReadyAt;
	}

	private static final Map<UUID, State> STATES =
			SessionCleanup.global().playerMap("elementalist.affinity", new HashMap<>());

	private ElementEvolution() {
	}

	public static void register() {
		CombatEvents.addListener(new CombatEvents.Listener() {
			@Override
			public void onDamage(CombatEvents.DamageEvent event) {
				damaged(event);
			}

			@Override
			public void onHeal(ServerPlayerEntity healer, LivingEntity target, HealRules.Kind kind, double effective, double over, int tick) {
				CombatEvents.Scope scope = CombatEvents.current();
				if (kind.support() && effective > 0 && target != healer && scope != null && !scope.derived() && scope.owner().equals(healer.getUuid())) {
					reached(healer, scope.cast(), target);
				}
			}
		});
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if (player instanceof ServerPlayerEntity sp) smelt(sp, pos, state);
		});
	}

	// ------------------------------------------------------------------ Consulta

	/** Nivel (1–3) de un elemento; los que no se pueden elegir se quedan en 1. */
	public static int level(ServerPlayerEntity p, Element element) {
		return RoleManager.elementProgress(p).level(element.key());
	}

	public static int level(ServerPlayerEntity p, Fusion fusion) {
		ElementProgress progress = RoleManager.elementProgress(p);
		return AffinityRules.fusionLevel(progress.level(fusion.first()), progress.level(fusion.second()));
	}

	/** ¿Tiene la pasiva de combate de {@code element}? (elemento activo a nivel 2 o más). */
	private static boolean combat(ServerPlayerEntity p, Element element) {
		RoleData data = RoleManager.get(p);
		return data.isActive(Role.ELEMENTALIST) && data.activeElement() == element && level(p, element) >= 2;
	}

	/** ¿Tiene la utilidad de {@code element}? (elemento colocado a nivel 3, aunque no esté activo). */
	private static boolean utility(ServerPlayerEntity p, Element element) {
		RoleData data = RoleManager.get(p);
		return data.isActive(Role.ELEMENTALIST) && data.masters(element) && level(p, element) >= 3;
	}

	/** Bonificación del entorno a los golpes de {@code element}. */
	static double environment(ServerPlayerEntity p, String element) {
		ServerWorld world = p.getServerWorld();
		BlockPos pos = p.getBlockPos();
		boolean favorable = switch (element) {
			case "water" -> world.hasRain(pos);
			case "fire" -> world.getDimension().ultrawarm();
			case "earth" -> world.getRegistryKey() == World.OVERWORLD && pos.getY() < world.getSeaLevel() && !world.isSkyVisible(pos);
			case "shadow" -> world.isNight();
			default -> false;
		};
		return favorable ? AffinityRules.ENVIRONMENT : 1;
	}

	// ------------------------------------------------------------------ Afinidad

	/** Lanzamiento aceptado: anota sus elementos y activa las pasivas de Viento y Luz. */
	static void onCast(ServerPlayerEntity p, Element active, @Nullable Fusion fusion) {
		State s = state(p);
		Cast cast = s.casts.computeIfAbsent(CombatEvents.lastCast(), id -> new Cast());
		cast.elements = fusion != null ? List.of(fusion.first(), fusion.second())
				: ElementTable.selectable(active.key()) ? List.of(active.key()) : List.of();
		pay(p, s, cast);
		if (combat(p, Element.WIND)) s.windUntil = KitSupport.now(p) + AffinityRules.WIND_TICKS;
		if (combat(p, Element.LIGHT)) {
			for (PlayerEntity ally : Targeting.playersAround(p, AffinityRules.LIGHT_RADIUS)) {
				if (ally.getHealth() < ally.getMaxHealth()) CombatEvents.heal(p, ally, AffinityRules.LIGHT_HEAL, HealRules.Kind.SUPPORT);
			}
		}
	}

	private static void reached(ServerPlayerEntity p, long id, LivingEntity target) {
		if (id == 0 || !RoleManager.get(p).isActive(Role.ELEMENTALIST)) return;
		State s = state(p);
		Cast cast = s.casts.computeIfAbsent(id, k -> new Cast());
		if (cast.target == null) cast.target = target.getUuid();
		pay(p, s, cast);
	}

	private static void pay(ServerPlayerEntity p, State s, Cast cast) {
		if (cast.paid || cast.target == null || cast.elements == null) return;
		cast.paid = true;
		if (cast.elements.isEmpty()) return;
		double gain = AffinityRules.gain(cast.elements.size() > 1, s.targets.merge(cast.target, 1, Integer::sum));
		for (String element : cast.elements) {
			setPoints(p, element, RoleManager.elementProgress(p).points(element) + gain);
		}
	}

	/** Fija los puntos de un elemento y avisa si sube de nivel (también lo usa {@code /roles admin affinity}). */
	public static void setPoints(ServerPlayerEntity p, String element, double points) {
		ElementProgress before = RoleManager.elementProgress(p);
		ElementProgress after = before.withPoints(element, points);
		if (after.points(element) == before.points(element)) return;
		p.setAttached(ModAttachments.ELEMENT_PROGRESS, after);
		int level = after.level(element);
		if (level > before.level(element)) {
			Element e = Element.byKey(element).orElseThrow();
			p.sendMessage(Text.translatable("aptitudes.element.evolved", Text.translatable(e.translationKey()),
					Text.translatable(e.levelKey(level))).withColor(e.color(level)), false);
			Targeting.burst(p.getServerWorld(), e.particle(), p, 40, 0.9);
			KitSupport.sound(p, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.2f);
		}
		boolean step = (int) after.points(element) / SYNC_STEP != (int) before.points(element) / SYNC_STEP;
		if (step || level != before.level(element)) RoleManager.sync(p);
	}

	// ------------------------------------------------------------------ Pasivas

	private static void damaged(CombatEvents.DamageEvent event) {
		ServerPlayerEntity p = event.attacker();
		if (event.derived() || event.autonomous() || !Targeting.isHostileImpactTarget(p, event.victim())) return;
		boolean dummy = Targeting.isDummy(event.victim()); // ENT-1: sin afinidad ni cura
		if (!dummy) reached(p, event.cast(), event.victim());
		if (!dummy && combat(p, Element.WATER) && p.getHealth() < p.getMaxHealth()
				&& (p.isTouchingWaterOrRain() || event.victim().isTouchingWaterOrRain())) {
			State s = state(p);
			long now = KitSupport.now(p);
			if (now >= s.waterReadyAt) {
				s.waterReadyAt = now + AffinityRules.WATER_COOLDOWN_TICKS;
				CombatEvents.heal(p, p, AffinityRules.WATER_HEAL, HealRules.Kind.SELF);
			}
		}
		if (combat(p, Element.LIGHTNING) && p.getRandom().nextFloat() < AffinityRules.LIGHTNING_CHANCE) {
			LivingEntity from = event.victim();
			double radius = AffinityRules.LIGHTNING_RADIUS;
			p.getWorld().getEntitiesByClass(LivingEntity.class, from.getBoundingBox().expand(radius),
							e -> e != from && Targeting.isHostileTo(p, e) && e.squaredDistanceTo(from) <= radius * radius).stream()
					.min(Comparator.comparingDouble(from::squaredDistanceTo)).ifPresent(next -> {
						ElementFx.arc(p, Element.LIGHTNING, middle(from), middle(next));
						next.damage(KitSupport.magic(p), event.amount() * AffinityRules.LIGHTNING_DAMAGE);
					});
		}
	}

	private static Vec3d middle(LivingEntity e) {
		return e.getPos().add(0, e.getHeight() / 2, 0);
	}

	/** Fuego: más daño a los objetivos ardiendo. Sombra: por la espalda. Va dentro del tope {@code maxDamageMultiplier}. */
	static float outgoing(ServerPlayerEntity p, LivingEntity target) {
		if (target.isOnFire() && combat(p, Element.FIRE)) return AffinityRules.FIRE_BURNING_DAMAGE;
		return Targeting.isBehind(p, target) && combat(p, Element.SHADOW) ? AffinityRules.SHADOW_BACK_DAMAGE : 1f;
	}

	/** Sombra: parte de la distancia normal a la que las criaturas detectan a {@code target} (la usa {@code DetectionMixin}). */
	public static double detection(LivingEntity target) {
		return target instanceof ServerPlayerEntity p && utility(p, Element.SHADOW) ? AffinityRules.SHADOW_DETECTION : 1;
	}

	/** Viento: media caída si aterrizas agachado. */
	static float incoming(ServerPlayerEntity p, DamageSource source, float amount) {
		return source.isIn(DamageTypeTags.IS_FALL) && p.isSneaking() && utility(p, Element.WIND)
				? amount * AffinityRules.GLIDE_FALL_DAMAGE : amount;
	}

	/** Fuego: los bloques de magma y las hogueras no te dañan. */
	static boolean ignores(ServerPlayerEntity p, DamageSource source) {
		return (source.isOf(DamageTypes.HOT_FLOOR) || source.isOf(DamageTypes.CAMPFIRE)) && utility(p, Element.FIRE);
	}

	/** Fuego: a veces la mena recién minada cae ya fundida. */
	private static void smelt(ServerPlayerEntity p, BlockPos pos, BlockState state) {
		if (!state.isIn(ConventionalBlockTags.ORES) || !utility(p, Element.FIRE)
				|| p.getRandom().nextFloat() >= AffinityRules.SMELT_CHANCE) return;
		ServerWorld world = p.getServerWorld();
		// El botín aparece después de este evento. Lo que tira un jugador tiene dueño y no se funde.
		AbilityState.schedule(p.getServer(), 1, () -> {
			for (ItemEntity drop : world.getEntitiesByClass(ItemEntity.class, new Box(pos).expand(0.5),
					e -> e.getItemAge() <= 3 && e.getOwner() == null)) {
				ItemStack raw = drop.getStack();
				Item ingot = SMELTED.get(raw.getItem());
				if (ingot != null && raw.getCount() <= AffinityRules.SMELT_MAX_STACK) drop.setStack(new ItemStack(ingot, raw.getCount()));
			}
		});
	}

	/**
	 * Rayo: llama a la lluvia una vez por día de juego (agachado con el Orbe elemental y Rayo activo).
	 *
	 * @return {@code false} si no tiene esta utilidad, para que el orbe haga su acción normal
	 */
	public static boolean callRain(ServerPlayerEntity p) {
		if (RoleManager.get(p).activeElement() != Element.LIGHTNING || !utility(p, Element.LIGHTNING)) return false;
		ServerWorld world = p.getServerWorld();
		ElementProgress progress = RoleManager.elementProgress(p);
		long today = world.getTimeOfDay() / 24000L;
		String key;
		if (world.getRegistryKey() != World.OVERWORLD || !world.getGameRules().getBoolean(GameRules.DO_WEATHER_CYCLE)
				|| world.isRaining()) {
			key = "rain_unavailable";
		} else if (!AffinityRules.canCallRain(today, progress.lastRainDay())) {
			key = "rain_used";
		} else {
			world.setWeather(0, AffinityRules.RAIN_DURATION_TICKS, true, false);
			p.setAttached(ModAttachments.ELEMENT_PROGRESS, progress.withRainDay(today));
			KitSupport.sound(p, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.2f);
			key = "rain_called";
		}
		p.sendMessage(Text.translatable("aptitudes.element." + key), true);
		return true;
	}

	/** Cada 4 ticks: modificadores que dependen de dónde estás y de lo que haces; cada segundo, los efectos lentos. */
	static void tick(MinecraftServer server) {
		long now = server.getTicks();
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
			if (!p.isAlive() || p.isSpectator()) continue;
			State s = STATES.get(p.getUuid());
			boolean gust = s != null && now < s.windUntil && combat(p, Element.WIND);
			boolean wind = utility(p, Element.WIND);
			// getAttacker() vuelve a ser null 5 s después del último golpe recibido.
			boolean calm = p.getAttacker() == null && p.getAttacking() == null;
			modifier(p, EntityAttributes.GENERIC_MOVEMENT_SPEED, SPEED, gust || (wind && calm) ? AffinityRules.WIND_SPEED : 0,
					Operation.ADD_MULTIPLIED_BASE);
			modifier(p, EntityAttributes.GENERIC_GRAVITY, GLIDE,
					wind && p.isSneaking() && p.fallDistance > 1.5f ? AffinityRules.GLIDE_GRAVITY : 0, Operation.ADD_MULTIPLIED_BASE);
			modifier(p, EntityAttributes.GENERIC_ARMOR, ARMOR,
					combat(p, Element.EARTH) && natural(p.getSteppingBlockState()) ? AffinityRules.EARTH_ARMOR : 0, Operation.ADD_VALUE);
			boolean earth = utility(p, Element.EARTH);
			modifier(p, EntityAttributes.PLAYER_BLOCK_BREAK_SPEED, BREAK_SPEED,
					earth && p.getMainHandStack().isIn(ItemTags.PICKAXES) ? AffinityRules.EARTH_BREAK_SPEED : 0,
					Operation.ADD_MULTIPLIED_BASE);
			if (utility(p, Element.LIGHT)) {
				p.removeStatusEffect(StatusEffects.BLINDNESS);
				p.removeStatusEffect(StatusEffects.DARKNESS);
			}
			if (now % 20 != 0) continue;
			if (utility(p, Element.SHADOW) && p.getWorld().getLightLevel(p.getBlockPos()) <= AffinityRules.SHADOW_LIGHT_LEVEL) {
				// Más de 200 ticks: por debajo, la pantalla parpadea.
				p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, true, false));
			}
			if (utility(p, Element.WATER)) {
				if (p.isSubmergedInWater()) p.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 60, 0, true, false));
				if (now % AffinityRules.RAIN_HEAL_TICKS == 0 && p.getHealth() < p.getMaxHealth()
						&& p.getServerWorld().hasRain(p.getBlockPos())) CombatEvents.heal(p, p, 1f, HealRules.Kind.REGEN);
			}
			if (earth && now % AffinityRules.CROP_TICKS == 0) RolePassives.growAround(p, 4, 1);
		}
	}

	private static boolean natural(BlockState state) {
		return state.isIn(BlockTags.DIRT) || state.isIn(BlockTags.SAND) || state.isIn(BlockTags.BASE_STONE_OVERWORLD)
				|| state.isIn(BlockTags.BASE_STONE_NETHER) || state.isOf(Blocks.GRAVEL) || state.isOf(Blocks.CLAY);
	}

	/** Solo toca el atributo si cambia, para no enviarlo al cliente cinco veces por segundo. */
	static void modifier(ServerPlayerEntity p, RegistryEntry<EntityAttribute> attribute, Identifier id, double value,
								 Operation operation) {
		EntityAttributeInstance instance = p.getAttributeInstance(attribute);
		if (instance == null) return;
		EntityAttributeModifier current = instance.getModifier(id);
		if ((current == null ? 0 : current.value()) != value) AttributeApplier.set(instance, id, value, operation);
	}

	private static State state(ServerPlayerEntity p) {
		return STATES.computeIfAbsent(p.getUuid(), id -> new State());
	}
}

package dev.aptitudes.ability;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.item.weapon.RoleWeapons;
import dev.aptitudes.logic.AttributeApplier;
import dev.aptitudes.logic.StanceRules;
import dev.aptitudes.logic.StanceRules.Phase;
import dev.aptitudes.logic.StanceRules.Stat;
import dev.aptitudes.logic.StanceRules.Template;
import dev.aptitudes.role.Role;
import dev.aptitudes.role.RoleManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * EST-1: mecánica de las posturas de combate en el servidor. Cada {@link #CHECK_EVERY} ticks decide, con {@link StanceRules}, si el
 * jugador lleva en la mano el arma (base o de Maestro) de su rol principal y si está en combate, y aplica los efectos de su plantilla:
 * ventaja y contrapartida en combate, y un efecto fuera de combate. Los atributos van con {@link AttributeApplier#set} (un id estable
 * por estadística) y solo se tocan al cambiar de postura o de fase; la energía, la curación y el daño cuerpo a cuerpo se consultan
 * con {@link #multiplier}. La postura visual la decide el cliente aparte ({@code StanceClient}). Opción {@code stanceMechanics}.
 */
public final class StanceMechanics {
	private static final int CHECK_EVERY = 5;
	private static final double ENEMY_RANGE = 10;

	private static final class State {
		int timer;
		long lastCombatTick = -1_000_000L; // nunca: sin riesgo de desbordar al restar
		/** Lo aplicado ahora: {@code null} = nada (o desconocido tras entrar; se limpia todo). */
		Template template;
		Phase phase = Phase.NONE;
		boolean cleaned;
	}

	private record Target(RegistryEntry<EntityAttribute> attribute, Operation operation) {}

	private static final Map<Stat, Target> ATTRIBUTES = new EnumMap<>(Stat.class);
	private static final Map<UUID, State> STATES = dev.aptitudes.util.SessionCleanup.global()
			.playerMap("stance_mechanics", new HashMap<>());

	static {
		ATTRIBUTES.put(Stat.ATTACK_SPEED, new Target(EntityAttributes.GENERIC_ATTACK_SPEED, Operation.ADD_MULTIPLIED_TOTAL));
		ATTRIBUTES.put(Stat.ARMOR, new Target(EntityAttributes.GENERIC_ARMOR, Operation.ADD_VALUE));
		ATTRIBUTES.put(Stat.SNEAK_SPEED, new Target(EntityAttributes.PLAYER_SNEAKING_SPEED, Operation.ADD_MULTIPLIED_BASE));
		ATTRIBUTES.put(Stat.ENTITY_REACH, new Target(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE, Operation.ADD_VALUE));
		ATTRIBUTES.put(Stat.MOVE_SPEED, new Target(EntityAttributes.GENERIC_MOVEMENT_SPEED, Operation.ADD_MULTIPLIED_TOTAL));
		ATTRIBUTES.put(Stat.SAFE_FALL, new Target(EntityAttributes.GENERIC_SAFE_FALL_DISTANCE, Operation.ADD_VALUE));
		ATTRIBUTES.put(Stat.KNOCKBACK_RESIST, new Target(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, Operation.ADD_VALUE));
		ATTRIBUTES.put(Stat.BREAK_SPEED, new Target(EntityAttributes.PLAYER_BLOCK_BREAK_SPEED, Operation.ADD_MULTIPLIED_BASE));
		ATTRIBUTES.put(Stat.LUCK, new Target(EntityAttributes.GENERIC_LUCK, Operation.ADD_VALUE));
	}

	private StanceMechanics() {
	}

	private static Identifier id(Stat stat) {
		return Aptitudes.id("stance/" + stat.name().toLowerCase(java.util.Locale.ROOT));
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(StanceMechanics::tick);
		// Golpear o recibir daño cuenta como combate (como en la postura visual).
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (entity instanceof ServerPlayerEntity victim) markCombat(victim);
			if (source.getAttacker() instanceof ServerPlayerEntity attacker && attacker != entity) markCombat(attacker);
		});
		// Al reaparecer la entidad es nueva: se olvida lo aplicado para limpiar y volver a aplicar.
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> STATES.remove(newPlayer.getUuid()));
	}

	private static void markCombat(ServerPlayerEntity player) {
		if (player.getServer() == null) return;
		STATES.computeIfAbsent(player.getUuid(), id -> new State()).lastCombatTick = player.getServer().getTicks();
	}

	private static void tick(MinecraftServer server) {
		if (server.getTicks() % CHECK_EVERY != 0) return;
		boolean enabled = Aptitudes.config().stanceMechanics;
		long now = server.getTicks();
		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
			State s = STATES.computeIfAbsent(player.getUuid(), id -> new State());
			Template template = null;
			Phase phase = Phase.NONE;
			if (enabled && !player.isSpectator()) {
				Role primary = RoleManager.get(player).primary();
				Role held = RoleWeapons.roleOf(player.getMainHandStack().getItem());
				StanceRules.Stance stance = primary != null && primary == held ? StanceRules.forRole(primary.key()) : null;
				boolean engaged = stance != null && (now - s.lastCombatTick < CHECK_EVERY || enemyNear(player));
				int t = s.timer;
				for (int i = 0; i < CHECK_EVERY; i++) t = StanceRules.nextTimer(t, engaged && i == 0);
				s.timer = t;
				phase = StanceRules.phase(stance != null, !player.isAlive(), s.timer);
				if (phase != Phase.NONE) template = stance.template();
			} else {
				s.timer = 0;
			}
			if (!s.cleaned) {
				// Primera vez que se ve al jugador (entrada o reaparición): sus modificadores guardados pueden ser de otra postura.
				clearAll(player);
				s.cleaned = true;
				s.template = null;
				s.phase = Phase.NONE;
			}
			if (template == s.template && phase == s.phase) continue;
			apply(player, template, phase);
			s.template = template;
			s.phase = phase;
		}
	}

	private static boolean enemyNear(ServerPlayerEntity player) {
		return !player.getServerWorld().getEntitiesByClass(HostileEntity.class, player.getBoundingBox().expand(ENEMY_RANGE),
				HostileEntity::isAlive).isEmpty();
	}

	private static void apply(ServerPlayerEntity player, Template template, Phase phase) {
		for (Map.Entry<Stat, Target> e : ATTRIBUTES.entrySet()) {
			double amount = template == null ? 0 : StanceRules.amount(template, phase, e.getKey());
			AttributeApplier.set(player, e.getValue().attribute(), id(e.getKey()), amount, e.getValue().operation());
		}
	}

	private static void clearAll(ServerPlayerEntity player) {
		apply(player, null, Phase.NONE);
	}

	/**
	 * Multiplicador de una estadística en fracción ({@code ENERGY_REGEN}, {@code HEALING} o {@code MELEE_DAMAGE}) según la postura
	 * aplicada ahora; 1 si no hay ninguna o la opción está desactivada.
	 */
	public static double multiplier(ServerPlayerEntity player, Stat stat) {
		if (!Aptitudes.config().stanceMechanics) return 1.0;
		State s = STATES.get(player.getUuid());
		if (s == null || s.template == null) return 1.0;
		return StanceRules.multiplier(s.template, s.phase, stat);
	}
}

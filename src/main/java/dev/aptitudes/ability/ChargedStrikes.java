package dev.aptitudes.ability;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.boss.AttackTags;
import dev.aptitudes.config.AptitudesConfig;
import dev.aptitudes.elite.ElitePosture;
import dev.aptitudes.elite.Elites;
import dev.aptitudes.item.ModItems;
import dev.aptitudes.logic.ChargeRules;
import dev.aptitudes.logic.FxIds;
import dev.aptitudes.party.PartyManager;
import dev.aptitudes.sound.ModSounds;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * INT-2 (fase B): golpe cargado sin tecla nueva. Las reglas puras están en {@link ChargeRules}.
 *
 * <p>Cada tick del servidor se mira, por jugador, si sostiene un arma válida (espadas y hojas de evolución, hachas, lanzas, tridentes,
 * mazas y vendas de monje), si está quieto o agachado y si su ataque vanilla está recargado. El golpe se juzga con el estado del tick
 * anterior porque el juego reinicia la recarga del ataque antes de aplicar el daño. Estado en memoria, solo del hilo del servidor.</p>
 */
public final class ChargedStrikes {
	/** Ámbar del golpe cargado: común a los 20 roles. */
	private static final int COLOR = 0xFFB040;
	/** Espera del escudo roto: la misma que deja un hacha vanilla (5 s). */
	private static final int SHIELD_BREAK_TICKS = 100;

	private static final class State {
		int charge;
		boolean swingReady;
		boolean hurt;
		double x;
		double z;
		boolean placed;
	}

	private static final Map<UUID, State> STATES = new HashMap<>();

	private ChargedStrikes() {}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(ChargedStrikes::tick);
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (entity instanceof ServerPlayerEntity p && damageTaken > 0) {
				State s = STATES.get(p.getUuid());
				if (s != null) s.hurt = true;
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> STATES.remove(handler.getPlayer().getUuid()));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> STATES.clear());
	}

	/** Armas que pueden cargar el golpe: cuerpo a cuerpo, lanzas y armas de evolución cuerpo a cuerpo. */
	static boolean chargeable(Item item) {
		return item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem || item instanceof MaceItem
				|| item == ModItems.HAND_WRAPS;
	}

	private static void tick(MinecraftServer server) {
		AptitudesConfig cfg = Aptitudes.config();
		if (!cfg.chargedStrikeEnabled) {
			STATES.clear();
			return;
		}
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
			State s = STATES.computeIfAbsent(p.getUuid(), id -> new State());
			boolean holds = p.isAlive() && !p.isSpectator() && chargeable(p.getMainHandStack().getItem());
			boolean still = !s.placed || ChargeRules.still(p.getX() - s.x, p.getZ() - s.z, p.isSneaking());
			int before = s.charge;
			int ticks = chargeTicks(p, cfg);
			s.charge = ChargeRules.next(s.charge, holds, still, s.hurt, ticks);
			s.hurt = false;
			s.x = p.getX();
			s.z = p.getZ();
			s.placed = true;
			s.swingReady = p.getAttackCooldownProgress(0.5f) >= ChargeRules.FULL_SWING;
			if (ChargeRules.justReady(before, s.charge, ticks)) {
				// Aviso de carga lista: un destello en el arma (todos lo ven) y un tintineo solo para quien carga.
				FxEvents.on(p, FxIds.CHARGE_READY, COLOR, 0f, p.getRotationVec(1.0f), p.getRandom().nextInt());
				p.playSoundToPlayer(ModSounds.CHARGE_READY, SoundCategory.PLAYERS, 0.6f, 1.0f);
			}
		}
	}

	/**
	 * Golpe cargado: si {@code player} golpea directamente con la carga lista, devuelve el multiplicador y gasta la carga; si no, 1.
	 * {@code RolePassives.modifyOutgoingDamage} lo multiplica dentro del multiplicador combinado (y del tope {@code maxDamageMultiplier}).
	 * Contra un jugador que bloquea, le rompe el escudo (5 s, como un hacha) si el daño entre ellos está permitido; contra un élite o
	 * campeón, quita postura extra.
	 */
	public static float multiplier(ServerPlayerEntity player, LivingEntity target, DamageSource source) {
		AptitudesConfig cfg = Aptitudes.config();
		if (!cfg.chargedStrikeEnabled || source.getSource() != player || !(player.getWorld() instanceof ServerWorld world)) return 1f;
		State s = STATES.get(player.getUuid());
		if (s == null || !chargeable(player.getMainHandStack().getItem())
				|| !ChargeRules.charged(s.charge, chargeTicks(player, cfg), s.swingReady ? 1f : 0f)) return 1f;
		s.charge = 0;

		if (target instanceof ServerPlayerEntity victim && victim.isBlocking() && canHurt(player, victim)) {
			// Como un hacha vanilla: escudo en espera 5 s, deja de bloquear (el golpe entra) y suena/se ve el escudo roto (estado 30).
			victim.getItemCooldownManager().set(Items.SHIELD, SHIELD_BREAK_TICKS);
			victim.stopUsingItem();
			world.sendEntityStatus(victim, (byte) 30);
		}
		if (target instanceof MobEntity mob && (Elites.isElite(mob) || Elites.isChampion(mob))) {
			ElitePosture.drain(mob, world, ChargeRules.POSTURE_DAMAGE, AttackTags.of());
		}
		// INT-2 (fase C): el golpe cargado del Lancero empuja.
		double push = ChainStyles.enabled() ? dev.aptitudes.logic.ChainRules.chargedKnockback(ChainStyles.of(player)) : 0.0;
		if (push > 0) target.takeKnockback(push, player.getX() - target.getX(), player.getZ() - target.getZ());
		Vec3d at = new Vec3d(target.getX(), target.getBodyY(0.55), target.getZ());
		FxEvents.onAt(player, at, FxIds.CHARGED_STRIKE, COLOR, 0f, player.getRotationVec(1.0f), player.getRandom().nextInt());
		world.playSound(null, at.x, at.y, at.z, ModSounds.CHARGED_STRIKE, SoundCategory.PLAYERS, 1.0f, 0.92f + player.getRandom().nextFloat() * 0.12f);
		player.sendMessage(Text.translatable("charge.aptitudes.strike").formatted(Formatting.GOLD), true);
		return ChargeRules.multiplier(cfg.chargedStrikeBonus);
	}

	/** Ticks de carga: los configurados; con la fase C, la mitad con combo alto y menos para el Mago ({@code ChainRules}). */
	private static int chargeTicks(ServerPlayerEntity player, AptitudesConfig cfg) {
		if (!ChainStyles.enabled()) return cfg.chargedStrikeTicks;
		return dev.aptitudes.logic.ChainRules.chargeTicks(cfg.chargedStrikeTicks, Combos.current(player), ChainStyles.of(player));
	}

	/** El daño entre dos jugadores está permitido: PvP del servidor y fuego amigo del grupo (lo decide su líder). */
	private static boolean canHurt(ServerPlayerEntity attacker, ServerPlayerEntity victim) {
		return attacker.shouldDamagePlayer(victim) && !PartyManager.blocksFriendlyDamage(attacker, victim);
	}
}

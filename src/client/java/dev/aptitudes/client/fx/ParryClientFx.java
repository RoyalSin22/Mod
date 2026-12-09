package dev.aptitudes.client.fx;

import dev.aptitudes.ability.ParticleFx;
import dev.aptitudes.logic.PlayerAnimIds;
import dev.aptitudes.network.FxEventPayload;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;

import java.util.Random;

/**
 * INT-2 (fase A): la parada y el golpe de gracia, iguales para los 20 roles. La parada hace barrer el escudo hacia fuera
 * ({@code parry_deflect}) y deja un abanico dorado delante del que para (rojizo si la criatura es un élite o campeón y lo que pierde
 * es postura; plateado y más pequeño si es una parada tardía); el golpe de gracia remata con una estocada ({@code parry_riposte}) y un tajo en el punto de impacto. El gesto sigue
 * la opción {@code playerAnimations}; las partículas, {@code impactFeedback} y {@code fxIntensity}.
 */
final class ParryClientFx {
	private static final int GOLD = 0xFFC94A;
	private static final int EMBER = 0xFF7A3A;
	private static final int STEEL = 0xCFD8DC;

	private ParryClientFx() {
	}

	/** Dirección horizontal del evento, o hacia delante si viene vacía. */
	private static Vec3d horizontal(FxEventPayload p, Entity fallback) {
		Vec3d d = new Vec3d(p.dx(), 0, p.dz());
		if (d.lengthSquared() > 1e-4) return d.normalize();
		Vec3d look = fallback != null ? fallback.getRotationVec(1.0f) : new Vec3d(0, 0, 1);
		Vec3d flat = new Vec3d(look.x, 0, look.z);
		return flat.lengthSquared() > 1e-4 ? flat.normalize() : new Vec3d(0, 0, 1);
	}

	static void parry(ClientWorld world, FxEventPayload p) {
		Entity e = FxClient.entity(world, p.entityId());
		if (e != null) PlayerAnims.play(e, PlayerAnimIds.PARRY_DEFLECT);
		if (!FeedbackClientFx.enabled()) return;
		boolean late = p.power() >= 1.5f; // ParryRules.FX_LATE
		boolean posture = !late && p.power() >= 0.5f;
		Random rng = new Random(p.seed());
		Vec3d base = e != null ? e.getPos() : new Vec3d(p.x(), p.y(), p.z());
		Vec3d front = horizontal(p, e);
		Vec3d side = new Vec3d(-front.z, 0, front.x);
		Vec3d at = base.add(front.multiply(0.75)).add(0, 1.15, 0);
		ParticleEffect tint = ParticleFx.transition(late ? STEEL : posture ? EMBER : GOLD, 0xFFFFFF, late ? 0.8f : 1.1f);
		// Abanico de chispas que se abre hacia el atacante, como el filo del escudo al desviar.
		int fan = FxClient.n(late ? 7 : 16);
		for (int i = 0; i < fan; i++) {
			double a = (i / (double) Math.max(1, fan - 1) - 0.5) * Math.PI * 0.9;
			Vec3d dir = front.multiply(Math.cos(a)).add(side.multiply(Math.sin(a))).multiply(0.18 + rng.nextDouble() * 0.08);
			FxClient.spawn(tint, at.x, at.y + (rng.nextDouble() - 0.5) * 0.3, at.z, dir.x, 0.02 + rng.nextDouble() * 0.04, dir.z);
		}
		if (late) return; // la tardía no aturde: sin destello ni sacudida
		FxClient.spawn(ParticleTypes.FLASH, at.x, at.y, at.z, 0, 0, 0);
		if (posture) {
			// Postura: chispas pesadas que caen, el golpe le ha costado al élite.
			int heavy = FxClient.n(6);
			for (int i = 0; i < heavy; i++) {
				FxClient.spawn(ParticleTypes.LAVA, at.x + front.x * 0.4, at.y, at.z + front.z * 0.4, 0, 0, 0);
			}
		}
		if (FxClient.isLocal(p.entityId())) {
			ScreenDynamics.shake(0.12f, 90, 26);
			ScreenDynamics.fovPunch(-1.5f, 30, 40, 160);
		}
	}

	static void riposte(ClientWorld world, FxEventPayload p) {
		Entity e = FxClient.entity(world, p.entityId());
		if (e != null) PlayerAnims.playWithFade(e, PlayerAnimIds.PARRY_RIPOSTE);
		if (!FeedbackClientFx.enabled()) return;
		Random rng = new Random(p.seed());
		Vec3d c = new Vec3d(p.x(), p.y(), p.z());
		Vec3d front = horizontal(p, e);
		Vec3d side = new Vec3d(-front.z, 0, front.x);
		// Tajo diagonal: una línea de chispas que cruza el punto de impacto de arriba-izquierda a abajo-derecha.
		ParticleEffect tint = ParticleFx.transition(GOLD, 0xFFFFFF, 1.3f);
		int slash = FxClient.n(14);
		for (int i = 0; i < slash; i++) {
			double t = i / (double) Math.max(1, slash - 1) - 0.5;
			Vec3d pos = c.add(side.multiply(t * 1.2)).add(0, -t * 0.9, 0);
			FxClient.spawn(tint, pos.x, pos.y, pos.z, front.x * 0.05, 0, front.z * 0.05);
		}
		FxClient.spawn(ParticleTypes.SWEEP_ATTACK, c.x, c.y, c.z, 0, 0, 0);
		int crits = FxClient.n(10);
		for (int i = 0; i < crits; i++) {
			double a = rng.nextDouble() * Math.PI * 2;
			FxClient.spawn(ParticleTypes.CRIT, c.x, c.y, c.z, Math.cos(a) * 0.25 + front.x * 0.2, 0.05 + rng.nextDouble() * 0.15,
					Math.sin(a) * 0.25 + front.z * 0.2);
		}
		if (FxClient.isLocal(p.entityId())) {
			ScreenDynamics.shake(0.22f, 120, 22);
			FxClient.flash(GOLD, 0.12f);
		}
	}
}

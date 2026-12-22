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
 * INT-2 (fase B): golpe cargado, igual para los 20 roles. Al cargarse, un destello ámbar en la mano del arma (lo ven todos: es la
 * señal de que va a llegar un golpe fuerte); al soltarlo, el remate {@code charged_strike}, una onda de polvo y chispas pesadas en el
 * punto de impacto y una sacudida para quien golpea. El gesto sigue {@code playerAnimations}; las partículas, {@code impactFeedback} y
 * {@code fxIntensity}.
 */
final class ChargeClientFx {
	private static final int AMBER = 0xFFB040;

	private ChargeClientFx() {
	}

	static void ready(ClientWorld world, FxEventPayload p) {
		if (!FeedbackClientFx.enabled()) return;
		Entity e = FxClient.entity(world, p.entityId());
		if (e == null) return;
		Vec3d hand = FxClient.handPos(e, true);
		ParticleEffect glint = ParticleFx.transition(AMBER, 0xFFFFFF, 0.9f);
		Random rng = new Random(p.seed());
		int n = FxClient.n(8);
		for (int i = 0; i < n; i++) {
			double a = Math.PI * 2 * i / n;
			FxClient.spawn(glint, hand.x + Math.cos(a) * 0.18, hand.y + (rng.nextDouble() - 0.5) * 0.15, hand.z + Math.sin(a) * 0.18,
					0, 0.02, 0);
		}
		FxClient.spawn(ParticleTypes.END_ROD, hand.x, hand.y, hand.z, 0, 0.01, 0);
	}

	static void strike(ClientWorld world, FxEventPayload p) {
		Entity e = FxClient.entity(world, p.entityId());
		if (e != null) PlayerAnims.playWithFade(e, PlayerAnimIds.CHARGED_STRIKE);
		if (!FeedbackClientFx.enabled()) return;
		Random rng = new Random(p.seed());
		Vec3d c = new Vec3d(p.x(), p.y(), p.z());
		ParticleEffect tint = ParticleFx.transition(AMBER, 0xFFFFFF, 1.4f);
		int sparks = FxClient.n(18);
		for (int i = 0; i < sparks; i++) {
			double a = rng.nextDouble() * Math.PI * 2;
			double up = 0.05 + rng.nextDouble() * 0.2;
			FxClient.spawn(tint, c.x, c.y, c.z, Math.cos(a) * 0.3, up, Math.sin(a) * 0.3);
		}
		// Onda en el suelo bajo el objetivo.
		double groundY = c.y - 0.9;
		int ring = FxClient.n(14);
		for (int i = 0; i < ring; i++) {
			double a = Math.PI * 2 * i / ring;
			FxClient.spawn(ParticleTypes.POOF, c.x, groundY, c.z, Math.cos(a) * 0.25, 0.01, Math.sin(a) * 0.25);
		}
		FxClient.spawn(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 0, 0, 0);
		if (FxClient.isLocal(p.entityId())) {
			ScreenDynamics.shake(0.3f, 160, 20);
			ScreenDynamics.fovPunch(-2.5f, 30, 50, 200);
		}
	}
}

package dev.aptitudes.network;

import dev.aptitudes.Aptitudes;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/**
 * Cliente → servidor (CFG-1 fase 2): petición de aplicar un perfil de dificultad ({@code ConfigProfileRules.Profile#id}). El
 * servidor comprueba el permiso, aplica los valores del perfil, los valida con {@code AptitudesConfig.validated} y reenvía la
 * configuración, igual que una edición de un campo.
 */
public record ConfigProfilePayload(String profile) implements CustomPayload {
	public static final Id<ConfigProfilePayload> ID = new Id<>(Aptitudes.id("config_profile"));
	public static final PacketCodec<RegistryByteBuf, ConfigProfilePayload> CODEC = PacketCodec.tuple(
			PacketCodecs.string(16), ConfigProfilePayload::profile,
			ConfigProfilePayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}

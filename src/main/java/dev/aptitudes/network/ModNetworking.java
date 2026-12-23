package dev.aptitudes.network;

import dev.aptitudes.ability.AbilityManager;
import dev.aptitudes.data.PlayerAttribute;
import dev.aptitudes.logic.ProgressManager;
import dev.aptitudes.role.Element;
import dev.aptitudes.role.Role;
import dev.aptitudes.role.RoleManager;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class ModNetworking {
	/** Límite por paquete para que un cliente modificado no pueda forzar bucles grandes. */
	private static final int MAX_AMOUNT_PER_REQUEST = 100;

	/** v66 (auditoría): límite de frecuencia de las peticiones que construyen paquetes, abren pantallas o avisan a otros. */
	private static final RequestLimiter LIMITER = new RequestLimiter();

	private static boolean allowed(net.minecraft.server.network.ServerPlayerEntity player, String action, long interval) {
		var server = player.getServer();
		return server == null || LIMITER.tryAcquire(player.getUuid(), action, server.getTicks(), interval);
	}

	private ModNetworking() {
	}

	public static void registerCommon() {
		PayloadTypeRegistry.playS2C().register(SyncProgressPayload.ID, SyncProgressPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(RoleSyncPayload.ID, RoleSyncPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(EnergyPayload.ID, EnergyPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(CooldownPayload.ID, CooldownPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ComboPayload.ID, ComboPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(EclipsePayload.ID, EclipsePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(BossHudPayload.ID, BossHudPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ConfigSyncPayload.ID, ConfigSyncPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenConfigPayload.ID, OpenConfigPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(MorphPayload.ID, MorphPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(FormSyncPayload.ID, FormSyncPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(UniqueSyncPayload.ID, UniqueSyncPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(StatsPayload.ID, StatsPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenBonfirePayload.ID, OpenBonfirePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenRolesPayload.ID, OpenRolesPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(MechanicPayload.ID, MechanicPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ResourcePayload.ID, ResourcePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ScreenFxPayload.ID, ScreenFxPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(CastAnimationPayload.ID, CastAnimationPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(DamageNumberPayload.ID, DamageNumberPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(SkillXpPayload.ID, SkillXpPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(PartySyncPayload.ID, PartySyncPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(LevelUpPayload.ID, LevelUpPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(OpenAccessoriesPayload.ID, OpenAccessoriesPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(RequestStatsPayload.ID, RequestStatsPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(AllocatePointsPayload.ID, AllocatePointsPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(UseAbilityPayload.ID, UseAbilityPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(RoleActionPayload.ID, RoleActionPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ConfigEditPayload.ID, ConfigEditPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ConfigProfilePayload.ID, ConfigProfilePayload.CODEC); // CFG-1
		PayloadTypeRegistry.playC2S().register(PartyActionPayload.ID, PartyActionPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ContractActionPayload.ID, ContractActionPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ContractViewPayload.ID, ContractViewPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(KeystonePayload.ID, KeystonePayload.CODEC); // v46.1
		PayloadTypeRegistry.playS2C().register(SynergyPayload.ID, SynergyPayload.CODEC); // v65 C5
		PayloadTypeRegistry.playS2C().register(FxEventPayload.ID, FxEventPayload.CODEC); // V77
		PayloadTypeRegistry.playS2C().register(TutorialPayload.ID, TutorialPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(MasteryPayload.ID, MasteryPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ThreatPayload.ID, ThreatPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ForgePreviewPayload.ID, ForgePreviewPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(FlaskQuotePayload.ID, FlaskQuotePayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ForgeActionPayload.ID, ForgeActionPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(GrimoirePayload.ID, GrimoirePayload.CODEC); // v61
		PayloadTypeRegistry.playC2S().register(GrimoireRequestPayload.ID, GrimoireRequestPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(LorePayload.ID, LorePayload.CODEC); // v67 (T7a)
		ServerPlayNetworking.registerGlobalReceiver(ForgeActionPayload.ID, (payload, context) -> {
			var player = context.player();
			if (payload.action() == ForgeActionPayload.OPEN_TEMPER || payload.action() == ForgeActionPayload.OPEN_FLASKS) {
				if (payload.syncId() != player.playerScreenHandler.syncId
						|| player.currentScreenHandler != player.playerScreenHandler
						|| !player.currentScreenHandler.getCursorStack().isEmpty()) return;
				if (payload.action() == ForgeActionPayload.OPEN_TEMPER) {
					dev.aptitudes.souls.SoulsManager.openTempering(player);
				} else if (payload.revision() == 0) {
					dev.aptitudes.souls.SoulsManager.openFlaskUpgrades(player);
				}
			} else if (player.currentScreenHandler instanceof dev.aptitudes.forge.ForgeScreenHandler handler) {
				handler.handle(player, payload);
			} else if (player.currentScreenHandler instanceof dev.aptitudes.souls.FlaskScreenHandler handler) {
				handler.handle(player, payload);
			}
		});
		// v30: el índice es la oferta (aceptar) o la ranura activa (abandonar, entregar, cobrar); se valida en ContractManager.
		ServerPlayNetworking.registerGlobalReceiver(ContractActionPayload.ID, (payload, context) -> {
			if (payload.offer() < 0 || payload.offer() >= dev.aptitudes.contract.ContractRules.OFFERS_PER_DAY) return;
			var player = context.player();
			if (!allowed(player, "contract", 3)) return;
			if (payload.action() == ContractActionPayload.REQUEST) { dev.aptitudes.contract.ContractManager.sync(player); return; }
			switch (payload.action()) {
				case ContractActionPayload.ACCEPT -> dev.aptitudes.contract.ContractManager.accept(player, payload.offer());
				case ContractActionPayload.ABANDON -> dev.aptitudes.contract.ContractManager.abandon(player, payload.offer());
				case ContractActionPayload.DELIVER -> dev.aptitudes.contract.ContractManager.deliver(player, payload.offer());
				case ContractActionPayload.CLAIM -> dev.aptitudes.contract.ContractManager.claim(player, payload.offer());
				default -> { }
			}
			dev.aptitudes.contract.ContractManager.sync(player); // la pantalla ve el resultado al momento
		});
		ServerPlayNetworking.registerGlobalReceiver(PartyActionPayload.ID, (payload, context) -> {
			var player = context.player();
			switch (payload.action()) {
				case PartyActionPayload.REQUEST_SYNC -> dev.aptitudes.party.PartyManager.requestSync(player);
				case PartyActionPayload.INVITE -> {
					if (payload.target() == null || !allowed(player, "invite", 20)) return;
					var target = player.getServer().getPlayerManager().getPlayer(payload.target());
					if (target != null) dev.aptitudes.party.PartyManager.invite(player, target);
				}
				case PartyActionPayload.LEAVE -> dev.aptitudes.party.PartyManager.leave(player);
				case PartyActionPayload.KICK -> dev.aptitudes.party.PartyManager.kick(player, payload.target());
				case PartyActionPayload.TOGGLE_FRIENDLY_FIRE -> dev.aptitudes.party.PartyManager.toggleFriendlyFire(player);
				case PartyActionPayload.SET_SHARE -> dev.aptitudes.party.PartyManager.setShare(player, payload.value());
				default -> { }
			}
		});

		// En 1.21 los handlers se ejecutan ya en el hilo del servidor.
		ServerPlayNetworking.registerGlobalReceiver(AllocatePointsPayload.ID, (payload, context) -> {
			PlayerAttribute[] attrs = PlayerAttribute.values();
			int index = payload.attributeIndex();
			if (index < 0 || index >= attrs.length) return;
			int amount = Math.max(1, Math.min(MAX_AMOUNT_PER_REQUEST, payload.amount()));
			ProgressManager.allocate(context.player(), attrs[index], amount);
		});

		ServerPlayNetworking.registerGlobalReceiver(LevelUpPayload.ID,
				(payload, context) -> dev.aptitudes.souls.SoulsManager.levelUp(context.player(), payload.allocations()));

		ServerPlayNetworking.registerGlobalReceiver(RequestStatsPayload.ID, (payload, context) -> {
			if (allowed(context.player(), "stats", 5)) {
				context.responseSender().sendPacket(dev.aptitudes.logic.StatPreview.build(context.player()));
			}
		});

		ServerPlayNetworking.registerGlobalReceiver(UseAbilityPayload.ID,
				(payload, context) -> AbilityManager.use(context.player(), payload.slot()));

		ServerPlayNetworking.registerGlobalReceiver(OpenAccessoriesPayload.ID, (payload, context) -> {
			if (allowed(context.player(), "accessories", 10)) dev.aptitudes.accessory.Accessories.open(context.player());
		});
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT
				.register((handler, server) -> LIMITER.forget(handler.player.getUuid()));
		ServerPlayNetworking.registerGlobalReceiver(RoleActionPayload.ID, (payload, context) -> {
			var player = context.player();
			switch (payload.action()) {
				case RoleActionPayload.SET_PRIMARY, RoleActionPayload.SET_SECONDARY -> {
					Role role = Role.byIndex(payload.roleIndex());
					if (role == null) return;
					RoleManager.ChangeResult result =
							RoleManager.setRole(player, role, payload.action() == RoleActionPayload.SET_PRIMARY);
					if (result == RoleManager.ChangeResult.NEEDS_RITUAL) {
						player.sendMessage(Text.translatable("aptitudes.role.needs_ritual").formatted(Formatting.RED), true);
					}
				}
				case RoleActionPayload.UPGRADE_NODE -> {
					RoleManager.UpgradeResult result = RoleManager.upgrade(player, payload.nodeId());
					if (result != RoleManager.UpgradeResult.OK) {
						player.sendMessage(Text.translatable("aptitudes.role.upgrade."
								+ result.name().toLowerCase(java.util.Locale.ROOT)).formatted(Formatting.RED), true);
					}
				}
				case RoleActionPayload.CHOOSE_ELEMENT -> {
					Element element = Element.byIndex(payload.roleIndex());
					if (element == null) return;
					elementResult(player, RoleManager.chooseElement(player, element));
				}
				case RoleActionPayload.SWAP_ELEMENT -> {
					Element element = Element.byIndex(payload.roleIndex());
					Element old = Element.byKey(payload.nodeId()).orElse(null);
					if (element == null || old == null) return;
					elementResult(player, RoleManager.swapElement(player, old, element));
				}
				case RoleActionPayload.SELECT_ELEMENT -> {
					Element element = Element.byIndex(payload.roleIndex());
					if (element != null) RoleManager.selectElement(player, element);
				}
				case RoleActionPayload.CYCLE_ELEMENT -> RoleManager.cycleElement(player);
				case RoleActionPayload.RESPEC_TREE -> {
					Role role = Role.byIndex(payload.roleIndex());
					if (role == null || !allowed(player, "respec", 20)) return;
					int spent = RoleManager.get(player).spentPoints(role);
					int cost = RoleManager.respecCost(RoleManager.get(player), role);
					var result = RoleManager.respecPaid(player, role);
					Text roleName = Text.translatable(role.translationKey());
					if (result == dev.aptitudes.role.RespecRules.Result.OK) {
						player.sendMessage(Text.translatable("aptitudes.respec.done", roleName, spent, cost)
								.formatted(Formatting.GREEN), true);
					} else {
						player.sendMessage(Text.translatable("aptitudes.respec." + result.name().toLowerCase(java.util.Locale.ROOT),
								roleName, cost).formatted(Formatting.RED), true);
					}
				}
				case RoleActionPayload.CLAIM_WEAPON -> {
					Role role = Role.byIndex(payload.roleIndex());
					int tier = "2".equals(payload.nodeId()) ? 2 : 1;
					if (role != null) RoleManager.claimWeapon(player, role, tier);
				}
				case RoleActionPayload.EQUIP_1, RoleActionPayload.EQUIP_2 ->
						RoleManager.equip(player, payload.nodeId(), payload.action() == RoleActionPayload.EQUIP_1 ? 0 : 1);
				case RoleActionPayload.SELECT_FORM -> {
					dev.aptitudes.morph.MorphForm form = dev.aptitudes.morph.MorphForm.byIndex(payload.roleIndex());
					if (form != null) dev.aptitudes.morph.MorphManager.select(player, form);
				}
				case RoleActionPayload.EVOLVE -> {
					Role role = Role.byIndex(payload.roleIndex());
					if (role == null) return;
					RoleManager.EvolveResult result = RoleManager.evolve(player, role);
					if (result != RoleManager.EvolveResult.OK) {
						player.sendMessage(Text.translatable("aptitudes.evolve."
								+ result.name().toLowerCase(java.util.Locale.ROOT)).formatted(Formatting.RED), true);
					}
				}
				default -> {
					// acción desconocida: se ignora (cliente modificado o versión distinta)
				}
			}
		});
	}

	/** Avisa al jugador de por qué no se aceptó su elección de elemento. */
	private static void elementResult(net.minecraft.server.network.ServerPlayerEntity player, RoleManager.ElementResult result) {
		if (result == RoleManager.ElementResult.OK) return;
		player.sendMessage(Text.translatable("aptitudes.element." + result.name().toLowerCase(java.util.Locale.ROOT))
				.formatted(Formatting.RED), true);
	}
}

package dev.aptitudes.client;

import dev.aptitudes.ability.AbilityManager;
import dev.aptitudes.client.fx.CastAnimations;
import dev.aptitudes.client.hud.AbilityHud;
import dev.aptitudes.client.hud.BossHud;
import dev.aptitudes.client.screen.AptitudesScreen;
import dev.aptitudes.client.screen.ForgeScreen;
import dev.aptitudes.client.screen.FlaskScreen;
import dev.aptitudes.client.screen.RolesScreen;
import dev.aptitudes.forge.ForgeScreenHandler;
import dev.aptitudes.souls.FlaskScreenHandler;
import dev.aptitudes.network.FlaskQuotePayload;
import dev.aptitudes.forge.ForgeWeapons;
import dev.aptitudes.network.ForgePreviewPayload;
import dev.aptitudes.network.CastAnimationPayload;
import dev.aptitudes.network.FormSyncPayload;
import dev.aptitudes.network.MorphPayload;
import dev.aptitudes.network.BossHudPayload;
import dev.aptitudes.network.UniqueSyncPayload;
import dev.aptitudes.network.CooldownPayload;
import dev.aptitudes.network.EnergyPayload;
import dev.aptitudes.network.RoleActionPayload;
import dev.aptitudes.network.RoleSyncPayload;
import dev.aptitudes.network.SyncProgressPayload;
import dev.aptitudes.network.UseAbilityPayload;
import dev.aptitudes.sync.ClientCache;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AptitudesClient implements ClientModInitializer {
	private static final String CATEGORY = "category.aptitudes";
	/** Teclas por defecto: V/B (principal), N/M (secundario), R (definitiva), H (única), Z (característica). */
	private static final int[] DEFAULT_ABILITY_KEYS =
			{GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_N, GLFW.GLFW_KEY_M, GLFW.GLFW_KEY_R, GLFW.GLFW_KEY_H,
				GLFW.GLFW_KEY_Z};

	private static KeyBinding openSkillsKey;
	private static KeyBinding openRolesKey;
	private static KeyBinding cycleElementKey;
	/** Ticks que hay que mantener la tecla de elemento para abrir la rueda. */
	private static final int WHEEL_HOLD_TICKS = 5;
	/** Ticks que lleva pulsada la tecla de elemento; -1 si no hay pulsación pendiente. */
	private static int elementKeyTicks = -1;
	private static KeyBinding toggleHudKey;
	private static KeyBinding accessoriesKey;
	private static KeyBinding openPartyKey;
	private static final KeyBinding[] abilityKeys = new KeyBinding[AbilityManager.SLOTS];

	/** V103: un toque pasa al siguiente elemento; mantener la tecla abre la rueda. */
	private static void tickElementKey(net.minecraft.client.MinecraftClient client) {
		boolean pressed = false;
		while (cycleElementKey.wasPressed()) pressed = true;
		if (pressed && elementKeyTicks < 0) elementKeyTicks = 0;
		if (client.player == null || client.currentScreen != null) elementKeyTicks = -1;
		if (elementKeyTicks < 0) return;
		if (cycleElementKey.isPressed()) {
			if (++elementKeyTicks < WHEEL_HOLD_TICKS) return;
			if (!dev.aptitudes.client.screen.ElementWheelScreen.choices().isEmpty()) {
				client.setScreen(new dev.aptitudes.client.screen.ElementWheelScreen(cycleElementKey));
			}
		} else if (ClientPlayNetworking.canSend(RoleActionPayload.ID)) {
			ClientPlayNetworking.send(new RoleActionPayload(RoleActionPayload.CYCLE_ELEMENT, 0, ""));
		}
		elementKeyTicks = -1;
	}

	@Override
	public void onInitializeClient() {
		ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
			AlchemyTooltips.adjust(stack, context, lines);
			dev.aptitudes.boss.BossManager.appendTooltip(stack, lines);
			ForgeWeapons.appendTooltip(stack, lines);
			if (stack.getItem() instanceof dev.aptitudes.boss.BossCoreItem) lines.add(net.minecraft.text.Text.translatable("boss.aptitudes.core_hint"));
			ItemTooltips.append(stack, lines); // v62: sello de rol, daño por segundo y rareza
		});
		openSkillsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.aptitudes.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY));
		openRolesKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.aptitudes.roles", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORY));
		cycleElementKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.aptitudes.cycle_element", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));
		ClientConfig.load();
		GuideLookup.register(CATEGORY); // v61
		dev.aptitudes.client.model.HandheldModels.register(); // v62: armas 3D en la mano
		dev.aptitudes.client.render.BossRenderers.register(); // v63: jefes animados (GeckoLib)
		dev.aptitudes.client.render.MobRenderers.register(); // v65: Osario Quebrado
		dev.aptitudes.item.GuideBookItem.opener = () -> net.minecraft.client.MinecraftClient.getInstance()
				.setScreen(new dev.aptitudes.client.screen.GuideScreen());
		toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.aptitudes.toggle_hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, CATEGORY));
		accessoriesKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.aptitudes.accessories", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Y, CATEGORY));
		openPartyKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.aptitudes.party", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, CATEGORY));
		net.minecraft.client.gui.screen.ingame.HandledScreens.register(dev.aptitudes.accessory.AccessoryScreenHandler.TYPE,
				dev.aptitudes.client.screen.AccessoryScreen::new);
		net.minecraft.client.gui.screen.ingame.HandledScreens.register(dev.aptitudes.world.GuildCrafting.SCREEN,
				dev.aptitudes.client.screen.GuildDeskScreen::new);
		net.minecraft.client.gui.screen.ingame.HandledScreens.register(ForgeScreenHandler.REFORGE, ForgeScreen::new);
		net.minecraft.client.gui.screen.ingame.HandledScreens.register(ForgeScreenHandler.TEMPER, ForgeScreen::new);
		net.minecraft.client.gui.screen.ingame.HandledScreens.register(FlaskScreenHandler.TYPE, FlaskScreen::new);
		ClientPlayNetworking.registerGlobalReceiver(FlaskQuotePayload.ID, (payload, context) -> {
			if (context.client().currentScreen instanceof FlaskScreen screen) screen.setQuote(payload);
		});
		ClientPlayNetworking.registerGlobalReceiver(ForgePreviewPayload.ID, (payload, context) -> context.client().execute(() -> {
			if (context.client().currentScreen instanceof ForgeScreen screen) screen.setPreview(payload);
		}));
		net.minecraft.client.gui.screen.ingame.HandledScreens.register(dev.aptitudes.contract.ContractBoardScreenHandler.TYPE,
				dev.aptitudes.client.screen.ContractBoardScreen::new);
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.ContractViewPayload.ID,
				(payload, context) -> context.client().execute(() -> dev.aptitudes.client.contract.ContractClientState.set(payload)));
		for (int i = 0; i < abilityKeys.length; i++) {
			abilityKeys[i] = KeyBindingHelper.registerKeyBinding(new KeyBinding(
					"key.aptitudes.ability_" + (i + 1), InputUtil.Type.KEYSYM, DEFAULT_ABILITY_KEYS[i], CATEGORY));
		}

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			ClientRoleState.tick();
			ClientEclipse.tick(client);
			ClientMorphs.tick(client);
			while (toggleHudKey.wasPressed()) {
				// Mayús + O: configuración del HUD (posición, escala, qué se muestra).
				if (net.minecraft.client.gui.screen.Screen.hasShiftDown()) {
					if (client.currentScreen == null) client.setScreen(new dev.aptitudes.client.screen.HudConfigScreen());
					continue;
				}
				ClientConfig.get().hudVisible = !ClientConfig.get().hudVisible;
				ClientConfig.save();
				if (client.player != null) {
					client.player.sendMessage(net.minecraft.text.Text.translatable(ClientConfig.get().hudVisible
							? "aptitudes.hud.shown" : "aptitudes.hud.hidden"), true);
				}
			}
			while (accessoriesKey.wasPressed()) {
				if (client.player != null && client.currentScreen == null
						&& ClientPlayNetworking.canSend(dev.aptitudes.network.OpenAccessoriesPayload.ID)) {
					ClientPlayNetworking.send(new dev.aptitudes.network.OpenAccessoriesPayload());
				}
			}
			while (openPartyKey.wasPressed()) {
				if (client.player != null && client.currentScreen == null) client.setScreen(new dev.aptitudes.client.screen.PartyScreen());
			}
			while (openSkillsKey.wasPressed()) {
				if (client.player != null && client.currentScreen == null) client.setScreen(new AptitudesScreen());
			}
			while (openRolesKey.wasPressed()) {
				if (client.player != null && client.currentScreen == null) client.setScreen(new RolesScreen());
			}
			tickElementKey(client);
			for (int i = 0; i < abilityKeys.length; i++) {
				while (abilityKeys[i].wasPressed()) {
					if (client.player != null && ClientPlayNetworking.canSend(UseAbilityPayload.ID)) {
						ClientPlayNetworking.send(new UseAbilityPayload(i));
					}
				}
			}
		});

		// Los receptores se ejecutan en el hilo del cliente (comportamiento por defecto en 1.21).
		ClientPlayNetworking.registerGlobalReceiver(SyncProgressPayload.ID,
				(payload, context) -> ClientCache.update(context.player().getUuid(), payload));
		ClientPlayNetworking.registerGlobalReceiver(RoleSyncPayload.ID,
				(payload, context) -> ClientRoleState.onSync(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.MasteryPayload.ID,
				(payload, context) -> dev.aptitudes.sync.ClientMastery.update(context.player().getUuid(), payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.ThreatPayload.ID,
				(payload, context) -> dev.aptitudes.client.hud.ThreatHud.onPayload(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.PartySyncPayload.ID,
				(payload, context) -> PartyClientState.onSync(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.GrimoirePayload.ID,
				(payload, context) -> ClientGrimoire.onPayload(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.LorePayload.ID,
				(payload, context) -> ClientLore.onPayload(payload)); // v67 (T7a)
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.TutorialPayload.ID,
				(payload, context) -> ClientTutorial.onPayload(payload));
		ClientPlayNetworking.registerGlobalReceiver(EnergyPayload.ID,
				(payload, context) -> ClientRoleState.onEnergy(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.ResourcePayload.ID,
				(payload, context) -> ClientRoleState.onResources(payload));
		ClientPlayNetworking.registerGlobalReceiver(CooldownPayload.ID,
				(payload, context) -> ClientRoleState.onCooldown(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.ComboPayload.ID,
				(payload, context) -> dev.aptitudes.client.hud.ComboHud.onCombo(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.KeystonePayload.ID,
				(payload, context) -> dev.aptitudes.client.hud.KeystoneHud.onPayload(payload)); // v46.1
		dev.aptitudes.client.fx.FxClient.register(); // V77: efectos de batalla
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.SynergyPayload.ID,
				(payload, context) -> dev.aptitudes.client.hud.SynergyHud.activateSynergy(payload.index())); // v65 C5
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.EclipsePayload.ID,
				(payload, context) -> ClientEclipse.onPayload(payload));
		ClientPlayNetworking.registerGlobalReceiver(BossHudPayload.ID,
				(payload, context) -> BossHud.onPayload(context.client(), payload));
		// v40: configuración del servidor (valores reales en tooltips y pantalla de configuración).
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.ConfigSyncPayload.ID,
				(payload, context) -> ClientServerConfig.onSync(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.OpenConfigPayload.ID,
				(payload, context) -> context.client().setScreen(new dev.aptitudes.client.screen.ConfigScreen(null)));

		ClientPlayNetworking.registerGlobalReceiver(MorphPayload.ID,
				(payload, context) -> ClientMorphs.set(payload.player(), payload.typeId()));
		ClientPlayNetworking.registerGlobalReceiver(FormSyncPayload.ID,
				(payload, context) -> ClientExtraState.onForms(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.StatsPayload.ID,
				(payload, context) -> ClientExtraState.onStats(payload));
		ClientPlayNetworking.registerGlobalReceiver(UniqueSyncPayload.ID,
				(payload, context) -> ClientExtraState.onUniques(payload));

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ClientCache.clear();
			ClientRoleState.clear();
			ClientMorphs.clear();
			ClientExtraState.clear();
			dev.aptitudes.client.hud.ClientFx.clear();
			dev.aptitudes.client.fx.FxClient.clear(); // V77
			CastAnimations.clear();
			AbilityHud.clear();
			BossHud.clear();
			ClientEclipse.clear();
			ClientServerConfig.clear();
			PartyClientState.clear();
			ClientTutorial.clear();
			ClientGrimoire.clear();
			ClientLore.clear(); // v67 (T7a)
			dev.aptitudes.client.hud.TutorialHud.clear();
			dev.aptitudes.client.hud.ComboHud.clear();
			dev.aptitudes.client.hud.ThreatHud.clear();
		});

		HudRenderCallback.EVENT.register(AbilityHud::render);
		HudRenderCallback.EVENT.register(dev.aptitudes.client.hud.ClientFx::renderHud);
		HudRenderCallback.EVENT.register(dev.aptitudes.client.hud.ComboHud::render);
		HudRenderCallback.EVENT.register(dev.aptitudes.client.hud.EclipseHud::render);
		HudRenderCallback.EVENT.register(BossHud::render);
		HudRenderCallback.EVENT.register(dev.aptitudes.client.hud.PartyHud::render);
		HudRenderCallback.EVENT.register(dev.aptitudes.client.hud.TutorialHud::render);
		HudRenderCallback.EVENT.register(dev.aptitudes.client.hud.ThreatHud::render);
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(
				dev.aptitudes.client.hud.ClientFx::renderWorld);
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(CastAnimations::render);
		ClientPlayNetworking.registerGlobalReceiver(CastAnimationPayload.ID,
				(payload, context) -> CastAnimations.receive(context.client(), payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.MechanicPayload.ID,
				(payload, context) -> AbilityHud.onMechanics(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.ScreenFxPayload.ID,
				(payload, context) -> dev.aptitudes.client.hud.ClientFx.onScreenFx(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.DamageNumberPayload.ID,
				(payload, context) -> dev.aptitudes.client.hud.ClientFx.onDamageNumber(payload));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.SkillXpPayload.ID,
				(payload, context) -> dev.aptitudes.client.hud.ClientFx.onSkillXp(payload));

		// Hoguera: modelo con planos de fuego recortados.
		net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(
				dev.aptitudes.block.ModBlocks.BONFIRE, net.minecraft.client.render.RenderLayer.getCutout());
		net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(
				dev.aptitudes.block.ModBlocks.ARENA_FOG, net.minecraft.client.render.RenderLayer.getTranslucent());
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.OpenRolesPayload.ID,
				(payload, context) -> context.client().setScreen(new RolesScreen()));
		ClientPlayNetworking.registerGlobalReceiver(dev.aptitudes.network.OpenBonfirePayload.ID,
				(payload, context) -> context.client().setScreen(new AptitudesScreen(true)));
	}

	public static KeyBinding abilityKey(int slot) {
		return abilityKeys[slot];
	}
}

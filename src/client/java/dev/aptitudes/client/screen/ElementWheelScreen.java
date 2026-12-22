package dev.aptitudes.client.screen;

import dev.aptitudes.client.ClientRoleState;
import dev.aptitudes.logic.ElementWheelRules;
import dev.aptitudes.network.RoleActionPayload;
import dev.aptitudes.network.RoleSyncPayload;
import dev.aptitudes.role.AffinityRules;
import dev.aptitudes.role.Element;
import dev.aptitudes.role.Fusion;
import dev.aptitudes.role.Role;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.util.List;

/**
 * V103: rueda de elementos del Chamán. Se abre al mantener la tecla de cambio y elige al soltarla; el servidor valida la
 * elección. No pausa y deja que el jugador siga moviéndose.
 */
public final class ElementWheelScreen extends Screen {
	private static final int RADIUS = 52;
	private static final int CARD_W = 62;
	private static final int CARD_H = 18;

	private final KeyBinding key;

	public ElementWheelScreen(KeyBinding key) {
		super(Text.translatable("screen.aptitudes.roles.elements"));
		this.key = key;
	}

	/** Elementos dominados si el Chamán es rol activo y hay algo que elegir; si no, lista vacía. */
	public static List<Element> choices() {
		RoleSyncPayload data = ClientRoleState.data();
		if (data == null || (data.primaryRole() != Role.ELEMENTALIST && data.secondaryRole() != Role.ELEMENTALIST)) return List.of();
		List<Element> elements = data.elementList();
		return elements.size() > 1 ? elements : List.of();
	}

	private int hovered(double mouseX, double mouseY, int count) {
		return ElementWheelRules.sector(mouseX - width / 2.0, mouseY - height / 2.0, count);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		List<Element> elements = choices();
		RoleSyncPayload data = ClientRoleState.data();
		Element active = data == null ? null : data.activeElementValue();
		int hover = hovered(mouseX, mouseY, elements.size());
		int cx = width / 2;
		int cy = height / 2;
		for (int i = 0; i < elements.size(); i++) {
			Element e = elements.get(i);
			double a = ElementWheelRules.angle(i, elements.size());
			int x = cx + (int) Math.round(Math.cos(a) * RADIUS * 1.3) - CARD_W / 2;
			int y = cy + (int) Math.round(Math.sin(a) * RADIUS) - CARD_H / 2;
			ctx.fill(x, y, x + CARD_W, y + CARD_H, i == hover ? 0xC0000000 | (e.color() & 0xFFFFFF) : 0xC0101420);
			ctx.drawBorder(x, y, CARD_W, CARD_H, e == active ? 0xFFFFFFFF : 0xFF000000 | e.color());
			Text name = UiStyle.fit(textRenderer, Text.translatable(e.translationKey()), CARD_W - 6);
			ctx.drawCenteredTextWithShadow(textRenderer, name, x + CARD_W / 2, y + 5,
					i == hover ? 0xFFFFFFFF : 0xFF000000 | e.color());
		}
		// En el centro, la fusión que saldría al pasar del elemento activo al señalado.
		Element target = hover < 0 ? null : elements.get(hover);
		Fusion fusion = target == null || active == null ? null : Fusion.of(active.key(), target.key());
		if (fusion != null) {
			ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable(fusion.translationKey(
							AffinityRules.fusionLevel(data.elementLevel(active), data.elementLevel(target)))), cx, cy - 4,
					0xFF000000 | fusion.color());
		} else if (target != null && target.selectable()) {
			int level = data.elementLevel(target);
			ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable(target.levelKey(level)), cx, cy - 4,
					0xFF000000 | target.color(level));
		}
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		// Sin desenfoque ni oscurecer: la rueda se usa en pleno combate.
	}

	/** Al abrir una pantalla Minecraft suelta todas las teclas: se vuelve a leer el movimiento del teclado. */
	@Override
	public void tick() {
		if (client == null || client.player == null || choices().isEmpty()) {
			close();
			return;
		}
		var o = client.options;
		for (KeyBinding move : new KeyBinding[]{o.forwardKey, o.backKey, o.leftKey, o.rightKey, o.jumpKey, o.sneakKey, o.sprintKey}) {
			InputUtil.Key bound = KeyBindingHelper.getBoundKeyOf(move);
			if (bound.getCategory() == InputUtil.Type.KEYSYM && bound.getCode() != InputUtil.UNKNOWN_KEY.getCode()) {
				move.setPressed(InputUtil.isKeyPressed(client.getWindow().getHandle(), bound.getCode()));
			}
		}
	}

	private void choose(double mouseX, double mouseY) {
		List<Element> elements = choices();
		int index = hovered(mouseX, mouseY, elements.size());
		if (index >= 0 && ClientPlayNetworking.canSend(RoleActionPayload.ID)) {
			ClientPlayNetworking.send(new RoleActionPayload(RoleActionPayload.SELECT_ELEMENT, elements.get(index).ordinal(), ""));
		}
		close();
	}

	@Override
	public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
		if (!key.matchesKey(keyCode, scanCode)) return super.keyReleased(keyCode, scanCode, modifiers);
		choose(mouseX(), mouseY());
		return true;
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (!key.matchesMouse(button)) return super.mouseReleased(mouseX, mouseY, button);
		choose(mouseX, mouseY);
		return true;
	}

	private double mouseX() {
		return client.mouse.getX() * width / client.getWindow().getWidth();
	}

	private double mouseY() {
		return client.mouse.getY() * height / client.getWindow().getHeight();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}

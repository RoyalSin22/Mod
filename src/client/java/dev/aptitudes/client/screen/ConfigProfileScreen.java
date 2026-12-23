package dev.aptitudes.client.screen;

import dev.aptitudes.client.ClientServerConfig;
import dev.aptitudes.config.AptitudesConfig;
import dev.aptitudes.config.ConfigFieldRules;
import dev.aptitudes.config.ConfigProfileRules;
import dev.aptitudes.config.ConfigProfileRules.Profile;
import dev.aptitudes.network.ConfigProfilePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * CFG-1 fase 2: elegir un perfil de dificultad (Casual / Normal / Souls). Muestra, por opción, el valor actual y el de cada
 * perfil; al elegir uno pide confirmación y lo envía al servidor, que comprueba el permiso y lo valida. Cabe en 300×200.
 */
public class ConfigProfileScreen extends Screen {
	private static final int ROW_H = 10;
	private static final int COL_W = 46;
	private final Screen parent;
	private int left, top, w, h;

	public ConfigProfileScreen(Screen parent) {
		super(Text.translatable("screen.aptitudes.config.profile.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		w = MathHelper.clamp(width - 20, 300, 420);
		h = MathHelper.clamp(height - 16, 200, 240);
		left = (width - w) / 2;
		top = (height - h) / 2;
		boolean editable = ClientServerConfig.canEdit() && ClientPlayNetworking.canSend(ConfigProfilePayload.ID);
		int bw = (w - 40) / 3;
		int y = top + h - 48;
		for (int i = 0; i < Profile.values().length; i++) {
			Profile p = Profile.values()[i];
			ButtonWidget b = ButtonWidget.builder(name(p), btn -> confirm(p)).dimensions(left + 10 + i * (bw + 10), y, bw, 18).build();
			b.active = editable;
			addDrawableChild(b);
		}
		addDrawableChild(ButtonWidget.builder(ScreenTexts.CANCEL, b -> close()).dimensions(width / 2 - 50, top + h - 24, 100, 18).build());
	}

	private static Text name(Profile p) {
		return Text.translatable("screen.aptitudes.config.profile." + p.id());
	}

	private void confirm(Profile p) {
		client.setScreen(new ConfirmScreen(ok -> {
			if (ok && ClientServerConfig.canEdit() && ClientPlayNetworking.canSend(ConfigProfilePayload.ID)) {
				ClientPlayNetworking.send(new ConfigProfilePayload(p.id()));
				client.setScreen(parent);
			} else {
				client.setScreen(this);
			}
		}, Text.translatable("screen.aptitudes.config.profile.confirm_title", name(p)),
				Text.translatable("screen.aptitudes.config.profile.confirm")));
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.renderBackground(ctx, mouseX, mouseY, delta);
		UiStyle.window(ctx, left, top, w, h);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		ctx.drawTextWithShadow(textRenderer, title.copy().formatted(Formatting.BOLD), left + 12, top + 8, UiStyle.GOLD);
		Text hint = Text.translatable(ClientServerConfig.canEdit() ? "screen.aptitudes.config.profile.hint" : "screen.aptitudes.config.readonly");
		ctx.drawText(textRenderer, hint, left + 12, top + 20, UiStyle.MUTED, false);
		// Tabla: opción | actual | Casual | Normal | Souls.
		int nameW = w - 24 - 4 * COL_W;
		int y = top + 34;
		int x0 = left + 12 + nameW;
		ctx.drawText(textRenderer, Text.translatable("screen.aptitudes.config.profile.current"), x0, y, UiStyle.GOLD, false);
		for (int i = 0; i < Profile.values().length; i++) {
			ctx.drawText(textRenderer, name(Profile.values()[i]), x0 + (i + 1) * COL_W, y, UiStyle.GOLD, false);
		}
		y += ROW_H + 2; // filas desde top + 46: caben las 10 opciones con h = 200
		AptitudesConfig cfg = ClientServerConfig.get();
		Map<String, String> normal = ConfigProfileRules.values(Profile.NORMAL);
		int maxRows = Math.max(1, (top + h - 54 - y) / ROW_H);
		int row = 0;
		for (String option : normal.keySet()) {
			if (row++ >= maxRows) break;
			UiStyle.label(ctx, textRenderer, Text.literal(option), left + 12, y, nameW - 4, UiStyle.TEXT);
			ctx.drawText(textRenderer, Text.literal(current(cfg, option)), x0, y, UiStyle.TEXT, false);
			for (int i = 0; i < Profile.values().length; i++) {
				ctx.drawText(textRenderer, Text.literal(ConfigProfileRules.values(Profile.values()[i]).get(option)), x0 + (i + 1) * COL_W, y,
						UiStyle.MUTED, false);
			}
			y += ROW_H;
		}
	}

	private static String current(AptitudesConfig cfg, String option) {
		for (Field f : ConfigFieldRules.editableFields(AptitudesConfig.class)) {
			if (!f.getName().equals(option)) continue;
			try {
				return ConfigFieldRules.format(f.get(cfg));
			} catch (IllegalAccessException e) {
				return "?";
			}
		}
		return "?";
	}
}

package dev.aptitudes.tools;

import dev.aptitudes.dungeon.CampLayout;
import dev.aptitudes.dungeon.CampMaterials;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Cortes de las mismas celdas que se exportan a WorldEdit, sin leer el mundo del jugador. */
final class CampSections {
	private static final int R = CampLayout.R;
	private static final String SYMBOLS = "123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz+*#%@";
	private final Map<String, Character> key = new LinkedHashMap<>();
	private final CampLayout plan;
	private final StringBuilder out = new StringBuilder();

	private CampSections(CampLayout plan) { this.plan = plan; }

	static void write(Path file, CampLayout plan) throws IOException {
		var sections = new CampSections(plan);
		sections.draw();
		Files.writeString(file, sections.out);
	}

	private void draw() {
		out.append("# ").append(plan.shape()).append(" · ").append(plan.kind()).append("\n\n")
				.append("Muestra de llanura con la piedra del esquema de revisión. Cada carácter equivale a un bloque. ")
				.append("En planta X crece al este y Z al sur, desde −14 hasta 14. ")
				.append("El origen corresponde a los pies del jugador. ")
				.append("El punto indica aire o terreno sin intervenir.\n\n")
				.append("| Punto | X | Y | Z |\n|---|---:|---:|---:|\n");
		point("Entrada", plan.entrance());
		point("Capitán", plan.captain());
		point("Cofre visible", plan.visibleChest());
		point("Alijo", plan.hiddenChest());
		for (int i = 0; i < 8; i++) point("Encuentro " + (i + 1), plan.encounter(i));
		out.append("\nSe usan los primeros 4, 6 u 8 encuentros según el anillo. El capitán queda aparte.\n");
		for (int side = 0; side < 4; side++) elevation(side, false);
		elevation(0, true);
		for (int y = CampLayout.BOTTOM; y <= CampLayout.TOP; y++) {
			begin("Planta Y = " + y);
			for (int z = -R; z <= R; z++) {
				for (int x = -R; x <= R; x++) out.append(symbol(x, y, z));
				out.append('\n');
			}
			out.append("```\n");
		}
		out.append("\n## Materiales de la muestra\n\n```text\n");
		key.forEach((state, symbol) -> out.append(symbol).append("  ").append(state).append('\n'));
		out.append("```\n");
	}

	private void point(String label, int[] pos) {
		out.append("| ").append(label).append(" | ").append(pos[0]).append(" | ")
				.append(pos[1]).append(" | ").append(pos[2]).append(" |\n");
	}

	private void begin(String label) { out.append("\n## ").append(label).append("\n\n```text\n"); }

	private char symbol(int x, int y, int z) {
		String block = CampExport.state(plan, CampMaterials.PLAINS, x, y, z);
		return block.equals("minecraft:air") ? '.' : key.computeIfAbsent(block, k -> SYMBOLS.charAt(key.size()));
	}

	private void elevation(int side, boolean section) {
		String[] names = {"sur", "este", "norte", "oeste"};
		begin(section ? "Corte por el capitán, Z = " + plan.captain()[2] : "Vista desde el " + names[side]);
		for (int y = CampLayout.TOP; y >= CampLayout.BOTTOM; y--) {
			for (int u = -R; u <= R; u++) {
				char block = '.';
				if (section) block = symbol(u, y, plan.captain()[2]);
				else for (int d = R; d >= -R && block == '.'; d--) {
					int x = switch (side) { case 0 -> u; case 1 -> d; case 2 -> -u; default -> -d; };
					int z = switch (side) { case 0 -> d; case 1 -> -u; case 2 -> -d; default -> u; };
					block = symbol(x, y, z);
				}
				out.append(block);
			}
			out.append('\n');
		}
		out.append("```\n");
	}
}

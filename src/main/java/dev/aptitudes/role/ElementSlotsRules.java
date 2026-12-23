package dev.aptitudes.role;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * V103: casillas de elementos, cambios ganados con el nivel y conversión de los elementos guardados antes del rediseño.
 * Puro (sin Minecraft), con pruebas.
 */
public final class ElementSlotsRules {
	private static final int[] SLOT_LEVELS = {1, 10, 20};
	private static final int[] ADVANCED_LEVELS = {40, 50};
	/** Nivel del rol que abre Luz y Sombra. */
	public static final int ADVANCED_LEVEL = ADVANCED_LEVELS[0];
	public static final int MAX_SLOTS = SLOT_LEVELS.length;
	/** Se gana un cambio de elemento cada tantos niveles del rol. */
	public static final int LEVELS_PER_SWAP = 5;

	/** Elementos retirados con heredero. Los demás retirados (veneno, cristal, sonido) dejan la casilla libre. */
	private static final Map<String, String> HEIRS = Map.of("magma", "fire", "ice", "water", "plant", "earth", "void", "shadow");

	/** Elementos ya convertidos e índice del activo dentro de la lista. */
	public record Converted(List<String> elements, int active) {
	}

	private ElementSlotsRules() {
	}

	/** Casillas de elementos base a ese nivel del rol. */
	public static int slots(int level) {
		return count(SLOT_LEVELS, level);
	}

	/** Casillas de Luz y Sombra a ese nivel del rol. */
	public static int advancedSlots(int level) {
		return count(ADVANCED_LEVELS, level);
	}

	private static int count(int[] levels, int level) {
		int count = 0;
		for (int required : levels) if (level >= required) count++;
		return count;
	}

	/** Casillas del grupo de {@code element} (base, o Luz y Sombra) a ese nivel del rol. */
	public static int slotsFor(String element, int level) {
		return ElementTable.isAdvanced(element) ? advancedSlots(level) : slots(level);
	}

	/** Un cambio solo sustituye un elemento por otro de su mismo grupo: Luz y Sombra no ocupan casillas base, ni al revés. */
	public static boolean canSwap(String old, String element) {
		return ElementTable.selectable(old) && ElementTable.selectable(element)
				&& ElementTable.isAdvanced(old) == ElementTable.isAdvanced(element);
	}

	/** Nivel de la siguiente casilla, base o avanzada (0 si ya están todas). */
	public static int nextSlotLevel(int level) {
		for (int required : SLOT_LEVELS) if (level < required) return required;
		for (int required : ADVANCED_LEVELS) if (level < required) return required;
		return 0;
	}

	public static int swapsLeft(int level, int used) {
		return Math.max(0, level / LEVELS_PER_SWAP - Math.max(0, used));
	}

	/** Elemento actual que corresponde a uno guardado, o {@code null} si queda como elección libre. */
	@Nullable
	public static String convertKey(String saved) {
		String key = saved.toLowerCase(Locale.ROOT);
		key = HEIRS.getOrDefault(key, key);
		return ElementTable.selectable(key) ? key : null;
	}

	/**
	 * Convierte los elementos guardados: quita repetidos y los que no caben a ese nivel (quedan como elección libre) y
	 * recalcula el índice del activo. Aplicarlo dos veces da lo mismo.
	 */
	public static Converted convert(List<String> saved, int active, int level) {
		List<String> out = new ArrayList<>();
		int base = 0;
		int advanced = 0;
		for (String old : saved) {
			String key = convertKey(old);
			if (key == null || out.contains(key)) continue;
			if (ElementTable.isAdvanced(key) ? advanced >= advancedSlots(level) : base >= slots(level)) continue;
			if (ElementTable.isAdvanced(key)) advanced++;
			else base++;
			out.add(key);
		}
		String wasActive = saved.isEmpty() ? null : convertKey(saved.get(Math.floorMod(active, saved.size())));
		return new Converted(List.copyOf(out), Math.max(0, out.indexOf(wasActive)));
	}
}

package dev.aptitudes.item;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Reglas para limpiar los mundos que usaron runas (desde la v32 hasta su retirada). Puro (sin Minecraft). Los ids son los que quedaron guardados:
 * no se cambian ni se borran mientras se quiera abrir esos mundos.
 */
public final class LegacyRuneRules {
	/** Runas que existieron; el objeto se llamaba {@code rune_<id>}. */
	public static final List<String> IDS = List.of("flame", "leech", "swift", "force", "eclipse", "frost", "thunder", "guard");
	/** Clave de los datos personalizados del arma ({@code slot_0} y {@code slot_1} dentro). */
	public static final String DATA_KEY = "aptitudes_runes";
	public static final int SOCKETS = 2;
	/** Modificadores de atributo que las runas de Fuerza y Aceleración dejaban fijados en el arma. */
	private static final Set<String> MODIFIERS = Set.of("rune_force", "rune_swift");

	private LegacyRuneRules() {
	}

	public static String itemPath(String id) {
		return "rune_" + id;
	}

	public static boolean isRuneModifier(String namespace, String path) {
		return "aptitudes".equals(namespace) && MODIFIERS.contains(path);
	}

	/** Fragmentos de alma que se devuelven por las runas engarzadas: uno por runa válida y distinta. */
	public static int refund(List<String> slots) {
		Set<String> valid = new LinkedHashSet<>();
		for (String id : slots) if (id != null && IDS.contains(id)) valid.add(id);
		return Math.min(SOCKETS, valid.size());
	}
}

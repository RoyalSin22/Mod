package dev.aptitudes.guide;

import java.util.Map;
import java.util.Set;

/**
 * Reglas puras de desbloqueo de lore del Grimorio (v67, T7a).
 *
 * <p>Define qué entradas de lore se desbloquean en cada evento: encuentros con NPCs, derrotas de jefes,
 * cambios de mundo, etc. Sin dependencias de Minecraft.
 */
public final class LoreRules {
	private LoreRules() {
	}

	/** Lore desbloqueado al hablar con el aldeano del gremio e iniciar la Niebla de almas (T1). */
	public static final String LORE_SOUL_FOG_TRIGGER = "soul_fog_triggered";

	/** Lore desbloqueado al hablar con el aldeano del gremio e iniciar la Lluvia de brasas (T1). */
	public static final String LORE_EMBER_RAIN_TRIGGER = "ember_rain_triggered";

	/** Lore del Custodio desbloqueado al vencerlo o entrar en su cámara (T4). */
	public static final String LORE_CUSTODIAN_DEFEATED = "custodian_lore_unlocked";

	/** Lore desbloqueado al completar la cámara de diamante y obtener el Damnorath (T4). */
	/** El texto del id se conserva tal cual ("behelit_lore_unlocked"): ya está guardado en los progresos de los jugadores. El objeto se llama Damnorath. */
	public static final String LORE_ARTIFACT_FOUND = "behelit_lore_unlocked";

	/** Lore desbloqueado al sacrificar el Damnorath en la Hoguera (T5). */
	public static final String LORE_ECLIPSE_SACRIFICE = "eclipse_sacrifice_lore";

	/**
	 * Crónica objetiva del Eclipse (EVENT-003): la anota quien está en el Overworld cuando un jugador convoca el Eclipse,
	 * con el Damnorath o con el Astrolabio del Ocaso (2026-12-09). Separada del sacrificio porque el Astrolabio no consume reliquia.
	 */
	public static final String LORE_ECLIPSE_WITNESSED = "eclipse_witnessed_lore";

	/** Lore desbloqueado al sobrevivir o presenciar el final del Eclipse (T1, T5). */
	public static final String LORE_ECLIPSE_AFTERMATH = "eclipse_aftermath_lore";

	/** Lore desbloqueado al superar la Cripta de la Niebla bajo el Templo del Custodio (V69). */
	public static final String LORE_CRYPT_CLEARED = "crypt_cleared_lore";

	/** V72: lore del segundo arco, que se revela al sobrevivir a un segundo Eclipse. */
	public static final String LORE_UNFINISHED_OATH = "unfinished_oath_lore";

	/** LOR-2 (2026-12-16): el Coloso de las Tres Torres cae y el Mariscal queda vencido (D-38, D-39). */
	public static final String LORE_MARSHAL_FALLEN = "marshal_fallen_lore";

	/** LOR-2: cae el primer Guardián Desmontado (vasallo) de las Tres Torres (D-38). */
	public static final String LORE_VASSAL_FALLEN = "vassal_fallen_lore";

	/** LOR-2: cae el campeón de un campamento de la ruta (V90). */
	public static final String LORE_CAMP_CHAMPION_DEFEATED = "camp_champion_lore";

	/** V72: marca interna (no revela entradas por sí sola): el jugador ya sobrevivió a un Eclipse. */
	public static final String MARKER_ECLIPSE_SURVIVED = "eclipse_survived_once";

	/** Todas las ids de lore válidas en T7a. */
	private static final Set<String> ALL_VALID_IDS = Set.of(
			LORE_SOUL_FOG_TRIGGER,
			LORE_EMBER_RAIN_TRIGGER,
			LORE_CUSTODIAN_DEFEATED,
			LORE_ARTIFACT_FOUND,
			LORE_ECLIPSE_SACRIFICE,
			LORE_ECLIPSE_WITNESSED,
			LORE_ECLIPSE_AFTERMATH,
			LORE_CRYPT_CLEARED,
			LORE_UNFINISHED_OATH,
			LORE_MARSHAL_FALLEN,
			LORE_VASSAL_FALLEN,
			LORE_CAMP_CHAMPION_DEFEATED,
			MARKER_ECLIPSE_SURVIVED
	);

	/**
	 * MEM-1: aviso en el chat al desbloquear estas entradas por un evento (textos de {@code lore_catalog.py}, MESSAGES).
	 * Las demás entradas se desbloquean sin aviso.
	 */
	private static final Map<String, String> NOTICES = Map.of(
			LORE_SOUL_FOG_TRIGGER, "lore.aptitudes.soul_fog_trigger",
			LORE_EMBER_RAIN_TRIGGER, "lore.aptitudes.ember_rain_trigger",
			LORE_CUSTODIAN_DEFEATED, "lore.aptitudes.custodian_defeated",
			LORE_ARTIFACT_FOUND, "lore.aptitudes.behelit_found",
			LORE_ECLIPSE_SACRIFICE, "lore.aptitudes.eclipse_sacrifice",
			LORE_ECLIPSE_AFTERMATH, "lore.aptitudes.eclipse_aftermath");

	/** Clave del aviso que acompaña al desbloqueo de esa entrada, o {@code null} si no lleva aviso. */
	public static String noticeKey(String loreId) {
		return loreId == null ? null : NOTICES.get(loreId);
	}

	/** Valida que un id de lore sea válido. */
	public static boolean isValidLoreId(String loreId) {
		return ALL_VALID_IDS.contains(loreId);
	}

	/** Retorna todas las ids de lore válidas. */
	public static Set<String> validLoreIds() {
		return Set.copyOf(ALL_VALID_IDS);
	}

	/**
	 * Desbloqueos al hablar con el aldeano del gremio.
	 *
	 * @param whichEvent cuál evento se activó: "fog" para Niebla, "rain" para Lluvia
	 * @return ids de lore a desbloquear
	 */
	public static Set<String> unlocksOnGuildmasterTalk(String whichEvent) {
		return switch (whichEvent) {
			case "fog" -> Set.of(LORE_SOUL_FOG_TRIGGER);
			case "rain" -> Set.of(LORE_EMBER_RAIN_TRIGGER);
			default -> Set.of();
		};
	}

	/** Desbloqueos al derrotar o encontrar al Custodio (T4, presencia en su cámara). */
	public static Set<String> unlocksOnCustodianEncounter() {
		return Set.of(LORE_CUSTODIAN_DEFEATED);
	}

	/** Desbloqueos al completar la cámara de diamante (T4). */
	public static Set<String> unlocksOnDiamondChamberComplete() {
		return Set.of(LORE_ARTIFACT_FOUND);
	}

	/** Desbloqueos al sacrificar el Damnorath en la Hoguera (T5). */
	public static Set<String> unlocksOnDamnorathSacrifice() {
		return Set.of(LORE_ECLIPSE_SACRIFICE);
	}

	/**
	 * Desbloqueos al convocar un Eclipse (D-13, 2026-12-08; crónica con el Astrolabio, 2026-12-09). Las dos convocatorias anotan
	 * la crónica objetiva ({@link #LORE_ECLIPSE_WITNESSED}); solo el sacrificio del Damnorath anota además la entrada del
	 * sacrificio («La llama consumió la reliquia»). El comando y el calendario no llaman a este método.
	 */
	public static Set<String> unlocksOnEclipseStart(boolean damnorathSacrifice) {
		return damnorathSacrifice ? Set.of(LORE_ECLIPSE_SACRIFICE, LORE_ECLIPSE_WITNESSED) : Set.of(LORE_ECLIPSE_WITNESSED);
	}

	/**
	 * Migración al entrar (2026-12-09): antes la crónica del Eclipse dependía de {@link #LORE_ECLIPSE_SACRIFICE}. Quien ya la
	 * tenía conserva la crónica recibiendo {@link #LORE_ECLIPSE_WITNESSED}. Vacío si no hace falta nada.
	 *
	 * @param has si el jugador ya tiene ese id de lore
	 */
	public static Set<String> migrateOnJoin(java.util.function.Predicate<String> has) {
		return has.test(LORE_ECLIPSE_SACRIFICE) && !has.test(LORE_ECLIPSE_WITNESSED) ? Set.of(LORE_ECLIPSE_WITNESSED) : Set.of();
	}

	/** Desbloqueos al finalizar el Eclipse (evento global). */
	public static Set<String> unlocksOnEclipseEnd() {
		return Set.of(LORE_ECLIPSE_AFTERMATH);
	}

	/** Desbloqueos al derrotar al campeón final de la Cripta de la Niebla (V69). */
	public static Set<String> unlocksOnCryptCleared() {
		return Set.of(LORE_CRYPT_CLEARED);
	}

	/**
	 * V72: desbloqueos al sobrevivir a un Eclipse. La primera vez solo anota la marca; la segunda revela además
	 * «El juramento sin cumplir» (el Santuario de las Dos Verdades, su fuente original, no existe).
	 *
	 * @param has si el jugador ya tiene ese id de lore
	 */
	public static Set<String> unlocksOnEclipseSurvived(java.util.function.Predicate<String> has) {
		return has.test(MARKER_ECLIPSE_SURVIVED) ? Set.of(MARKER_ECLIPSE_SURVIVED, LORE_UNFINISHED_OATH) : Set.of(MARKER_ECLIPSE_SURVIVED);
	}

	/** LOR-2: al vencer al Coloso de las Tres Torres (el Mariscal). */
	public static Set<String> unlocksOnColossusFallen() {
		return Set.of(LORE_MARSHAL_FALLEN);
	}

	/** LOR-2: al caer un Guardián Desmontado de las Tres Torres. */
	public static Set<String> unlocksOnVassalFallen() {
		return Set.of(LORE_VASSAL_FALLEN);
	}

	/** LOR-2: al vencer al campeón de un campamento. */
	public static Set<String> unlocksOnCampChampionDefeated() {
		return Set.of(LORE_CAMP_CHAMPION_DEFEATED);
	}
}

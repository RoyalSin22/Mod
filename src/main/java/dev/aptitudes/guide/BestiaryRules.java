package dev.aptitudes.guide;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Bestiario del grimorio (v61, G1): catálogo cerrado de criaturas y jefes, qué entradas desbloquea una
 * muerte y saneado de los recuentos guardados o recibidos. Puro: sin clases de Minecraft.
 *
 * <p>Los ids de entrada se guardan en el jugador: no se renombran; las entradas nuevas se añaden al final.</p>
 */
public final class BestiaryRules {
	/** Tope de cada recuento: evita desbordamientos con granjas de criaturas. */
	public static final int MAX_COUNT = 999_999;
	/** Tope defensivo de entradas al leer datos guardados o un paquete. */
	public static final int MAX_ENTRIES = 256;

	public enum Kind { CREATURE, ELITE, BOSS }

	public enum Region { OVERWORLD, NETHER, END, ANY }

	/**
	 * Una página del bestiario.
	 *
	 * @param id       clave guardada y sufijo de los textos ({@code bestiary.aptitudes.<id>.tip})
	 * @param entity   tipo de entidad que se dibuja y del que salen las estadísticas (null: sin modelo)
	 * @param bossKind id de {@code BossKind} para los jefes propios (null en los demás)
	 * @param icon     objeto del índice y del buscador
	 * @param drops    botín principal (ids de objeto), solo informativo
	 */
	public record Entry(String id, Kind kind, Region region, String entity, String bossKind, String icon, List<String> drops) {
		public Entry {
			drops = List.copyOf(drops);
		}

		public String tipKey() { return "bestiary.aptitudes." + id + ".tip"; }

		/** Texto de ambientación de la carta (v67, G1). */
		public String loreKey() { return "bestiary.aptitudes." + id + ".lore"; }
	}

	private static final List<Entry> ENTRIES;
	private static final Map<String, Entry> BY_ID = new LinkedHashMap<>();
	private static final Map<String, Entry> BY_ENTITY = new LinkedHashMap<>();
	private static final Map<String, Entry> BY_BOSS = new LinkedHashMap<>();

	static {
		List<Entry> out = new ArrayList<>();
		// v67 (G1): el bestiario solo tiene criaturas, jefes y élites del mod; las de Minecraft se retiraron.
		out.add(new Entry("elite", Kind.ELITE, Region.ANY, null, null, "aptitudes:elite_essence",
				List.of("aptitudes:elite_essence", "aptitudes:soul_shard")));
		out.add(new Entry("champion", Kind.ELITE, Region.ANY, null, null, "aptitudes:champion_heart",
				List.of("aptitudes:champion_heart", "aptitudes:elite_essence", "aptitudes:soul_shard")));
		boss(out, "tower_sentinel", Region.OVERWORLD, "minecraft:wither_skeleton", "aptitudes:tower_core");
		boss(out, "shrine_oracle", Region.OVERWORLD, "minecraft:evoker", "aptitudes:shrine_sigil");
		boss(out, "camp_champion", Region.OVERWORLD, "minecraft:vindicator", "aptitudes:warlord_medallion");
		boss(out, "eclipse_herald", Region.OVERWORLD, "minecraft:wither_skeleton", "aptitudes:eclipse_core");
		// v63: jefes animados (GeckoLib); se añaden al final.
		out.add(new Entry("faceless_colossus", Kind.BOSS, Region.OVERWORLD, "aptitudes:faceless_colossus", null,
				"aptitudes:faceless_colossus_spawn_egg",
				List.of("aptitudes:champion_heart", "aptitudes:soul_shard", "aptitudes:elite_essence")));
		out.add(new Entry("dismantled_guardian", Kind.BOSS, Region.OVERWORLD, "aptitudes:dismantled_guardian", null,
				"aptitudes:dismantled_guardian_spawn_egg", List.of("aptitudes:soul_shard", "aptitudes:elite_essence")));
		out.add(new Entry("ancient_automaton", Kind.BOSS, Region.OVERWORLD, "aptitudes:ancient_automaton", null,
				"aptitudes:ancient_automaton_spawn_egg", List.of("aptitudes:soul_shard", "aptitudes:elite_essence")));
		// v65: criaturas nuevas, al final.
		out.add(new Entry("osario_quebrado", Kind.CREATURE, Region.OVERWORLD, "aptitudes:osario_quebrado", null,
				"aptitudes:osario_quebrado_spawn_egg", List.of("aptitudes:nucleo_osario", "aptitudes:soul_shard")));
		out.add(new Entry("errante_velado", Kind.CREATURE, Region.OVERWORLD, "aptitudes:errante_velado", null,
				"aptitudes:errante_velado_spawn_egg", List.of("aptitudes:jiron_velo_espectral", "aptitudes:soul_shard")));
		// v65: escorificador de hierro (Nether y Lluvia de brasas).
		out.add(new Entry("escorificador_hierro", Kind.CREATURE, Region.NETHER, "aptitudes:escorificador_hierro", null,
				"aptitudes:escorificador_hierro_spawn_egg", List.of("aptitudes:soul_shard")));
		// v67 (G1): Custodio de las Cuatro Llaves (guardián de los templos); se añade al final.
		out.add(new Entry("custodio", Kind.CREATURE, Region.OVERWORLD, "aptitudes:custodio_cuatro_llaves", null,
				"aptitudes:custodian_key_diamond", List.of("aptitudes:custodian_key_copper", "aptitudes:custodian_key_iron",
						"aptitudes:custodian_key_gold", "aptitudes:custodian_key_diamond")));
		// V68: Gran Osario Quebrado, jefe de la Niebla; se añade al final. Con él el bestiario tiene 14 entradas.
		out.add(new Entry("gran_osario_quebrado", Kind.BOSS, Region.OVERWORLD, "aptitudes:gran_osario_quebrado", null,
				"aptitudes:craneo_gran_osario", List.of("aptitudes:craneo_gran_osario", "aptitudes:soul_shard")));
		ENTRIES = Collections.unmodifiableList(out);
		for (Entry e : ENTRIES) {
			if (BY_ID.put(e.id(), e) != null) throw new IllegalStateException("Entrada duplicada: " + e.id());
			if (e.bossKind() != null) BY_BOSS.put(e.bossKind(), e);
			else if (e.entity() != null) BY_ENTITY.put(e.entity(), e);
		}
	}

	private BestiaryRules() {}

	private static void boss(List<Entry> out, String kind, Region region, String entity, String core) {
		out.add(new Entry("boss_" + kind, Kind.BOSS, region, entity, kind, core, List.of(core, "aptitudes:soul_shard")));
	}

	public static List<Entry> entries() { return ENTRIES; }

	public static Entry byId(String id) { return id == null ? null : BY_ID.get(id); }

	public static boolean known(String id) { return BY_ID.containsKey(id); }

	/** Clave de nombre: la del juego para criaturas, la del jefe propio o una propia para élites. */
	public static String nameKey(Entry entry) {
		if (entry.bossKind() != null) return "boss.aptitudes." + entry.bossKind();
		if (entry.kind() == Kind.ELITE) return "bestiary.aptitudes." + entry.id() + ".name";
		String entity = entry.entity();
		int colon = entity.indexOf(':');
		return "entity." + entity.substring(0, colon) + "." + entity.substring(colon + 1);
	}

	/**
	 * Entradas que desbloquea una muerte. Un jefe propio desbloquea su página y la de la criatura base;
	 * un campeón cuenta también como élite.
	 *
	 * @param entityId id del tipo ({@code minecraft:zombie})
	 * @param bossKind id del jefe propio o null
	 */
	public static List<String> unlockedBy(String entityId, String bossKind, boolean elite, boolean champion) {
		List<String> out = new ArrayList<>(3);
		if (bossKind != null) {
			Entry boss = BY_BOSS.get(bossKind);
			if (boss != null) out.add(boss.id());
		}
		Entry base = entityId == null ? null : BY_ENTITY.get(entityId);
		if (base != null) out.add(base.id());
		// Los jefes propios se generan como campeones: su página ya cuenta, no la de los élites.
		if (bossKind == null) {
			if (elite || champion) out.add("elite");
			if (champion) out.add("champion");
		}
		return out;
	}

	/** Partes de una carta que se revelan con las muertes (v67, G1). */
	public enum Section { IDENTITY, STATS, TIPS, LORE }

	/** Muertes necesarias para ver cada parte de la carta de una criatura o un élite: nombre, estadísticas, consejos y lore. */
	private static final int[] REVEAL_COMMON = {1, 3, 5, 10};
	/** Los jefes se matan pocas veces: casi todo se ve con la primera muerte. */
	private static final int[] REVEAL_BOSS = {1, 1, 1, 2};

	/** Muertes necesarias para ver {@code section} en una carta de ese tipo. */
	public static int revealAt(Kind kind, Section section) {
		return (kind == Kind.BOSS ? REVEAL_BOSS : REVEAL_COMMON)[section.ordinal()];
	}

	/** Rareza de una entrada: decide cuántas muertes hacen falta para revelar cada parte (BES-1). */
	public enum Rarity {
		COMMON(new int[] {1, 3, 5, 10}),
		RARE(new int[] {1, 2, 3, 5}),
		GUARDIAN(new int[] {1, 1, 1, 2}),
		EXCEPTIONAL(new int[] {1, 1, 1, 1});

		private final int[] thresholds;

		Rarity(int[] thresholds) {
			this.thresholds = thresholds;
		}

		/** Muertes necesarias para ver {@code section}. */
		public int at(Section section) {
			return thresholds[section.ordinal()];
		}
	}

	/** Excepciones por id a la regla por tipo. */
	private static final Map<String, Rarity> RARITY_OVERRIDES = Map.of(
			"custodio", Rarity.RARE,
			"gran_osario_quebrado", Rarity.EXCEPTIONAL);

	/** Rareza de una entrada: excepción por id, si no los jefes son guardianes y el resto comunes. */
	public static Rarity rarityOf(Entry entry) {
		Rarity override = RARITY_OVERRIDES.get(entry.id());
		if (override != null) return override;
		return entry.kind() == Kind.BOSS ? Rarity.GUARDIAN : Rarity.COMMON;
	}

	/** Muertes necesarias para ver {@code section} en la carta de esa entrada. */
	public static int revealAt(Entry entry, Section section) {
		return rarityOf(entry).at(section);
	}

	/** ¿Con {@code kills} muertes se ve esa parte de la carta de la entrada? */
	public static boolean revealed(Entry entry, Section section, int kills) {
		return kills >= revealAt(entry, section);
	}

	/** Muertes que faltan para ver esa parte de la entrada (0 si ya se ve). */
	public static int killsMissing(Entry entry, Section section, int kills) {
		return Math.max(0, revealAt(entry, section) - Math.max(0, kills));
	}

	/** ¿Con {@code kills} muertes se ve esa parte de la carta? */
	public static boolean revealed(Kind kind, Section section, int kills) {
		return kills >= revealAt(kind, section);
	}

	/** Muertes que faltan para ver esa parte (0 si ya se ve). */
	public static int killsMissing(Kind kind, Section section, int kills) {
		return Math.max(0, revealAt(kind, section) - Math.max(0, kills));
	}

	/** Suma uno con tope. */
	public static int increment(int current) {
		return current >= MAX_COUNT ? MAX_COUNT : Math.max(0, current) + 1;
	}

	/** Quita ids desconocidos y recuentos no válidos; orden estable. */
	public static Map<String, Integer> sanitize(Map<String, Integer> raw) {
		Map<String, Integer> out = new TreeMap<>();
		if (raw == null) return out;
		for (Map.Entry<String, Integer> e : raw.entrySet()) {
			if (out.size() >= MAX_ENTRIES) break;
			Integer count = e.getValue();
			if (!known(e.getKey()) || count == null || count <= 0) continue;
			out.put(e.getKey(), Math.min(MAX_COUNT, count));
		}
		return out;
	}

	public static int unlocked(Map<String, Integer> kills, Kind kind) {
		int n = 0;
		for (Entry e : ENTRIES) if ((kind == null || e.kind() == kind) && kills.getOrDefault(e.id(), 0) > 0) n++;
		return n;
	}

	/** «Cronista»: ¿se ha descubierto (al menos una muerte) cada entrada del bestiario? */
	public static boolean complete(Map<String, Integer> kills) {
		return kills != null && !ENTRIES.isEmpty() && unlocked(kills, null) >= total(null);
	}

	public static int total(Kind kind) {
		int n = 0;
		for (Entry e : ENTRIES) if (kind == null || e.kind() == kind) n++;
		return n;
	}
}

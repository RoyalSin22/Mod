package dev.aptitudes.role;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Estado persistente de roles de un jugador. Igual que {@code PlayerProgress},
 * los puntos de árbol disponibles se derivan (nivel − rangos comprados) en lugar
 * de almacenarse.
 */
public final class RoleData {
	private static final Codec<Map<String, Integer>> INT_MAP = Codec.unboundedMap(Codec.STRING, Codec.INT);

	public static final Codec<RoleData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.STRING.optionalFieldOf("primary", "").forGetter(d -> d.primary == null ? "" : d.primary.key()),
			Codec.STRING.optionalFieldOf("secondary", "").forGetter(d -> d.secondary == null ? "" : d.secondary.key()),
			INT_MAP.optionalFieldOf("levels", Map.of()).forGetter(d -> toNames(d.levels)),
			INT_MAP.optionalFieldOf("xp", Map.of()).forGetter(d -> toNames(d.xp)),
			INT_MAP.optionalFieldOf("ranks", Map.of()).forGetter(d -> new HashMap<>(d.ranks)),
			Codec.DOUBLE.optionalFieldOf("energy", 0.0).forGetter(d -> d.energy),
			Codec.LONG.optionalFieldOf("last_change", Long.MIN_VALUE).forGetter(d -> d.lastRoleChange),
			Codec.STRING.listOf().optionalFieldOf("elements", List.of())
					.forGetter(d -> d.elements.stream().map(Element::key).toList()),
			Codec.INT.optionalFieldOf("active_element", 0).forGetter(d -> d.activeElement),
			INT_MAP.optionalFieldOf("tiers", Map.of()).forGetter(d -> toNames(d.tiers)),
			INT_MAP.optionalFieldOf("trials", Map.of()).forGetter(d -> toNames(d.trials)),
			Codec.STRING.listOf().optionalFieldOf("boss_slain", List.of())
					.forGetter(d -> d.bossSlain.stream().map(Role::key).toList()),
			INT_MAP.optionalFieldOf("loadout", Map.of()).forGetter(d -> toNames(d.loadout)),
			Codec.INT.optionalFieldOf("rebirths", 0).forGetter(d -> d.rebirths)
	).apply(instance, RoleData::new));

	/**
	 * C2: contador que sube con todo cambio de lo que leen {@code PathEffects.all} y {@code Keystones.active} (rangos, roles
	 * y evolución). No se guarda: un {@code RoleData} nuevo empieza en 0 y la caché distingue por identidad del objeto.
	 */
	private int version;
	@Nullable private Role primary;
	@Nullable private Role secondary;
	private final EnumMap<Role, Integer> levels;
	private final EnumMap<Role, Integer> xp;
	private final Map<String, Integer> ranks;
	private double energy;
	/** Tiempo del mundo (ticks) del último cambio de rol. */
	private long lastRoleChange;
	/** Elementos dominados por el Chamán, en orden de elección (casillas en {@link ElementSlotsRules}). */
	private final List<Element> elements;
	/** Índice dentro de {@link #elements} del elemento activo. */
	private int activeElement;
	/** Nivel de evolución por rol (ver {@link Evolution}). */
	private final EnumMap<Role, Integer> tiers;
	/** Progreso de la prueba de Maestro por rol. */
	private final EnumMap<Role, Integer> trials;
	/** Roles con los que se ha derrotado a un jefe (requisito del Definitivo). */
	private final EnumSet<Role> bossSlain;
	/** Activas equipadas por rol, empaquetadas: ranura 1 + ranura 2 × 4 (índices 0-3 de {@code RoleTree.actives}). */
	private final EnumMap<Role, Integer> loadout;
	/** Cambios de rol concedidos por el ritual de la Ofrenda de renacimiento y aún no usados. */
	private int rebirths;

	public RoleData() {
		this("", "", Map.of(), Map.of(), Map.of(), 0.0, Long.MIN_VALUE, List.of(), 0, Map.of(), Map.of(), List.of(),
				Map.of(), 0);
	}

	private RoleData(String primary, String secondary, Map<String, Integer> levels, Map<String, Integer> xp,
					 Map<String, Integer> ranks, double energy, long lastRoleChange,
					 List<String> elements, int activeElement, Map<String, Integer> tiers,
					 Map<String, Integer> trials, List<String> bossSlain, Map<String, Integer> loadout,
					 int rebirths) {
		this.primary = Role.byKey(primary).orElse(null);
		this.secondary = Role.byKey(secondary).orElse(null);
		if (this.secondary == this.primary) this.secondary = null;
		this.levels = fromNames(levels);
		this.xp = fromNames(xp);
		this.ranks = new HashMap<>();
		ranks.forEach((id, r) -> {
			if (RoleTree.get(id) != null && r > 0) this.ranks.put(id, Math.min(r, RoleTree.get(id).maxRank()));
		});
		this.energy = Math.max(0.0, energy);
		this.lastRoleChange = lastRoleChange;
		this.elements = new ArrayList<>();
		setElements(ElementSlotsRules.convert(elements, activeElement, level(Role.ELEMENTALIST))); // V103: mundos anteriores
		this.tiers = fromNames(tiers);
		this.tiers.replaceAll((r, t) -> Math.min(t, Evolution.ULTIMATE));
		this.trials = fromNames(trials);
		this.bossSlain = EnumSet.noneOf(Role.class);
		for (String key : bossSlain) Role.byKey(key).ifPresent(this.bossSlain::add);
		this.loadout = fromNames(loadout);
		this.rebirths = Math.max(0, Math.min(9, rebirths));
	}

	public int version() { return version; }
	public int rebirths() { return rebirths; }
	public void setRebirths(int value) { this.rebirths = Math.max(0, Math.min(9, value)); }

	/** Índice (0-7) de la activa equipada en la ranura {@code which} (0 o 1) del rol. Por defecto A y B. */
	public int equipped(Role role, int which) {
		Integer packed = loadout.get(role);
		if (packed == null) return which;
		return LoadoutCodec.decode(packed, which);
	}

	/** Equipa la activa {@code index} en la ranura {@code which}; si ya estaba en la otra, se intercambian. */
	public void equip(Role role, int which, int index) {
		int first = equipped(role, 0);
		int second = equipped(role, 1);
		if (which == 0) {
			if (second == index) second = first;
			first = index;
		} else {
			if (first == index) first = second;
			second = index;
		}
		loadout.put(role, LoadoutCodec.encode(first, second));
	}

	public int tier(Role role) { return tiers.getOrDefault(role, Evolution.BASE); }
	public void setTier(Role role, int tier) { tiers.put(role, Math.max(0, Math.min(Evolution.ULTIMATE, tier))); version++; }
	public int trialProgress(Role role) { return trials.getOrDefault(role, 0); }
	public void addTrialProgress(Role role, int amount) {
		trials.merge(role, amount, (a, b) -> (int) Math.min(Integer.MAX_VALUE, (long) a + b));
	}
	public boolean hasSlainBoss(Role role) { return bossSlain.contains(role); }
	public void markBossSlain(Role role) { bossSlain.add(role); }

	@Nullable public Role primary() { return primary; }
	@Nullable public Role secondary() { return secondary; }
	public void setPrimary(@Nullable Role role) { this.primary = role; version++; }
	public void setSecondary(@Nullable Role role) { this.secondary = role; version++; }

	public boolean isActive(Role role) {
		return role == primary || role == secondary;
	}

	public int level(Role role) { return levels.getOrDefault(role, 0); }
	public void setLevel(Role role, int value) { levels.put(role, Math.max(0, value)); }
	public int xp(Role role) { return xp.getOrDefault(role, 0); }
	public void setXp(Role role, int value) { xp.put(role, Math.max(0, value)); }

	public int rank(String nodeId) { return ranks.getOrDefault(nodeId, 0); }
	public void setRank(String nodeId, int rank) {
		version++;
		if (rank <= 0) ranks.remove(nodeId);
		else ranks.put(nodeId, Math.min(rank, RoleTree.get(nodeId) != null ? RoleTree.get(nodeId).maxRank() : RoleNode.MAX_RANK));
	}
	/** Vista de solo lectura: los cambios pasan por {@link #setRank} y {@link #clearRanks} para subir {@link #version()}. */
	public Map<String, Integer> ranks() { return Collections.unmodifiableMap(ranks); }

	public int spentPoints(Role role) {
		int sum = 0;
		for (RoleNode node : RoleTree.nodes(role)) sum += rank(node.id());
		return sum;
	}

	/** Reinicia el árbol de un rol. En el Elementalista también libera los elementos dominados. */
	public void clearRanks(Role role) {
		version++;
		for (RoleNode node : RoleTree.nodes(role)) ranks.remove(node.id());
		if (role == Role.ELEMENTALIST) clearElements();
	}

	public List<Element> elements() { return Collections.unmodifiableList(elements); }

	public boolean masters(Element element) { return elements.contains(element); }

	/** Elementos dominados del grupo de {@code element} (Luz y Sombra tienen casillas propias). */
	public int elementsLike(Element element) {
		return (int) elements.stream().filter(e -> e.advanced() == element.advanced()).count();
	}

	public boolean addElement(Element element) {
		if (elements.contains(element)) return false;
		elements.add(element);
		return true;
	}

	/** Cambia un elemento dominado por otro en la misma posición. */
	public boolean replaceElement(Element old, Element element) {
		int index = elements.indexOf(old);
		if (index < 0 || elements.contains(element)) return false;
		elements.set(index, element);
		return true;
	}

	/** Activa un elemento dominado; {@code false} si no se domina o ya estaba activo. */
	public boolean selectElement(Element element) {
		int index = elements.indexOf(element);
		if (index < 0 || index == activeElement) return false;
		activeElement = index;
		return true;
	}

	/** Quita los elementos que ya no caben al nivel actual (p. ej., si un administrador lo bajó). */
	public boolean trimElements() {
		int before = elements.size();
		setElements(ElementSlotsRules.convert(elements.stream().map(Element::key).toList(), activeElement,
				level(Role.ELEMENTALIST)));
		return elements.size() != before;
	}

	private void setElements(ElementSlotsRules.Converted converted) {
		elements.clear();
		for (String key : converted.elements()) Element.byKey(key).ifPresent(elements::add);
		activeElement = elements.isEmpty() ? 0 : Math.floorMod(converted.active(), elements.size());
	}

	public void clearElements() {
		elements.clear();
		activeElement = 0;
	}

	@Nullable
	public Element activeElement() {
		return elements.isEmpty() ? null : elements.get(activeElement);
	}

	public int activeElementIndex() { return activeElement; }

	public void cycleElement() {
		if (!elements.isEmpty()) activeElement = (activeElement + 1) % elements.size();
	}

	public double energy() { return energy; }
	public void setEnergy(double value) { this.energy = Math.max(0.0, value); }

	public long lastRoleChange() { return lastRoleChange; }
	public void setLastRoleChange(long time) { this.lastRoleChange = time; }

	private static Map<String, Integer> toNames(EnumMap<Role, Integer> map) {
		Map<String, Integer> out = new HashMap<>();
		map.forEach((k, v) -> {
			if (v != 0) out.put(k.key(), v);
		});
		return out;
	}

	private static EnumMap<Role, Integer> fromNames(Map<String, Integer> map) {
		EnumMap<Role, Integer> out = new EnumMap<>(Role.class);
		map.forEach((k, v) -> Role.byKey(k.toLowerCase(Locale.ROOT)).ifPresent(r -> out.put(r, Math.max(0, v))));
		return out;
	}
}

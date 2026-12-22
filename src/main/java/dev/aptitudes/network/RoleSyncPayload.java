package dev.aptitudes.network;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.role.AffinityRules;
import dev.aptitudes.role.Element;
import dev.aptitudes.role.Role;
import dev.aptitudes.role.RoleData;
import dev.aptitudes.role.RoleRules;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servidor → cliente: estado completo de roles. Incluye las reglas para que la
 * GUI calcule puntos y XP con los valores del servidor.
 *
 * @param slotCooldowns ticks restantes de enfriamiento de cada ranura (0-3)
 * @param rebirths cambios de rol concedidos por el ritual de la Hoguera y aún no usados
 * @param elementSwaps cambios de elemento disponibles del Chamán (V103)
 * @param affinity puntos de afinidad por ordinal de {@link Element} (V103)
 */
public record RoleSyncPayload(int primary, int secondary, int[] levels, int[] xp, Map<String, Integer> ranks,
							  RoleRules rules, int[] slotCooldowns, int rebirths,
							  int[] elements, int activeElement,
							  int[] tiers, int[] trials, int bossMask, int[] loadout,
							  int elementSwaps, int[] affinity) implements CustomPayload {

	public static final Id<RoleSyncPayload> ID = new Id<>(Aptitudes.id("role_sync"));
	public static final PacketCodec<PacketByteBuf, RoleSyncPayload> CODEC =
			PacketCodec.of(RoleSyncPayload::write, RoleSyncPayload::read);
	private static final int MAX_ENTRIES = 512;

	public static RoleSyncPayload of(RoleData data, RoleRules rules, int[] slotCooldowns, int rebirths,
									 int elementSwaps, int[] affinity) {
		Role[] roles = Role.values();
		int[] levels = new int[roles.length];
		int[] xp = new int[roles.length];
		for (Role r : roles) {
			levels[r.ordinal()] = data.level(r);
			xp[r.ordinal()] = data.xp(r);
		}
		return new RoleSyncPayload(
				data.primary() == null ? -1 : data.primary().ordinal(),
				data.secondary() == null ? -1 : data.secondary().ordinal(),
				levels, xp, new HashMap<>(data.ranks()), rules, slotCooldowns, rebirths,
				data.elements().stream().mapToInt(Element::ordinal).toArray(), data.activeElementIndex(),
				perRole(data::tier), perRole(data::trialProgress), bossMask(data),
				perRole(r -> dev.aptitudes.role.LoadoutCodec.encode(data.equipped(r, 0), data.equipped(r, 1))), elementSwaps, affinity);
	}

	private static int[] perRole(java.util.function.ToIntFunction<Role> f) {
		Role[] roles = Role.values();
		int[] out = new int[roles.length];
		for (Role r : roles) out[r.ordinal()] = f.applyAsInt(r);
		return out;
	}

	private static int bossMask(RoleData data) {
		int mask = 0;
		for (Role r : Role.values()) if (data.hasSlainBoss(r)) mask |= 1 << r.ordinal();
		return mask;
	}

	public int tier(Role r) { return r.ordinal() < tiers.length ? tiers[r.ordinal()] : 0; }
	public int trial(Role r) { return r.ordinal() < trials.length ? trials[r.ordinal()] : 0; }
	public boolean bossSlain(Role r) { return (bossMask & (1 << r.ordinal())) != 0; }

	public List<Element> elementList() {
		List<Element> out = new ArrayList<>();
		for (int index : elements) {
			Element e = Element.byIndex(index);
			if (e != null) out.add(e);
		}
		return out;
	}

	public int affinity(Element e) { return e.ordinal() < affinity.length ? affinity[e.ordinal()] : 0; }
	/** Nivel de afinidad (1–3). */
	public int elementLevel(Element e) { return AffinityRules.level(affinity(e)); }

	@Nullable
	public Element activeElementValue() {
		List<Element> list = elementList();
		return list.isEmpty() ? null : list.get(Math.floorMod(activeElement, list.size()));
	}

	@Nullable public Role primaryRole() { return Role.byIndex(primary); }
	@Nullable public Role secondaryRole() { return Role.byIndex(secondary); }
	public int level(Role r) { return r.ordinal() < levels.length ? levels[r.ordinal()] : 0; }
	public int xp(Role r) { return r.ordinal() < xp.length ? xp[r.ordinal()] : 0; }
	public int rank(String nodeId) { return ranks.getOrDefault(nodeId, 0); }

	/** Índice (0-7) de la activa equipada en la ranura {@code which} (0/1) del rol. */
	public int equipped(Role r, int which) {
		if (r.ordinal() >= loadout.length) return which; // por defecto A y B
		return dev.aptitudes.role.LoadoutCodec.decode(loadout[r.ordinal()], which);
	}

	private void write(PacketByteBuf buf) {
		buf.writeVarInt(primary);
		buf.writeVarInt(secondary);
		writeArray(buf, levels);
		writeArray(buf, xp);
		buf.writeVarInt(ranks.size());
		ranks.forEach((k, v) -> {
			buf.writeString(k, 64);
			buf.writeVarInt(v);
		});
		buf.writeVarInt(rules.maxLevel());
		buf.writeDouble(rules.xpBase());
		buf.writeDouble(rules.xpExponent());
		buf.writeVarInt(rules.pointsEveryLevels());
		buf.writeVarInt(rules.masterBonusPoints());
		buf.writeVarInt(rules.ultimateBonusPoints());
		writeArray(buf, slotCooldowns);
		buf.writeVarInt(rebirths);
		writeArray(buf, elements);
		buf.writeVarInt(activeElement);
		writeArray(buf, tiers);
		writeArray(buf, trials);
		buf.writeVarInt(bossMask);
		writeArray(buf, loadout);
		buf.writeVarInt(elementSwaps);
		writeArray(buf, affinity);
	}

	private static RoleSyncPayload read(PacketByteBuf buf) {
		int primary = buf.readVarInt();
		int secondary = buf.readVarInt();
		int[] levels = readArray(buf);
		int[] xp = readArray(buf);
		int count = buf.readVarInt();
		if (count < 0 || count > MAX_ENTRIES) throw new IllegalArgumentException("Demasiados rangos: " + count);
		Map<String, Integer> ranks = new HashMap<>();
		for (int i = 0; i < count; i++) ranks.put(buf.readString(64), buf.readVarInt());
		RoleRules rules = new RoleRules(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readVarInt(),
				buf.readVarInt(), buf.readVarInt());
		int[] cooldowns = readArray(buf);
		int roleChange = buf.readVarInt();
		int[] elements = readArray(buf);
		int activeElement = buf.readVarInt();
		int[] tiers = readArray(buf);
		int[] trials = readArray(buf);
		int bossMask = buf.readVarInt();
		int[] loadout = readArray(buf);
		int elementSwaps = buf.readVarInt();
		int[] affinity = readArray(buf);
		return new RoleSyncPayload(primary, secondary, levels, xp, ranks, rules, cooldowns, roleChange,
				elements, activeElement, tiers, trials, bossMask, loadout, elementSwaps, affinity);
	}

	private static void writeArray(PacketByteBuf buf, int[] values) {
		buf.writeVarInt(values.length);
		for (int v : values) buf.writeVarInt(v);
	}

	private static int[] readArray(PacketByteBuf buf) {
		int length = buf.readVarInt();
		if (length < 0 || length > 64) throw new IllegalArgumentException("Longitud inválida: " + length);
		int[] values = new int[length];
		for (int i = 0; i < length; i++) values[i] = buf.readVarInt();
		return values;
	}

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}

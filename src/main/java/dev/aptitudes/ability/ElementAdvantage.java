package dev.aptitudes.ability;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.role.Element;
import dev.aptitudes.role.ElementTable;
import dev.aptitudes.role.Fusion;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * V103: ventaja elemental contra criaturas. El elemento de cada criatura sale de las etiquetas de datos
 * {@code data/aptitudes/tags/entity_type/element_*}; las que no están en ninguna son neutras.
 */
public final class ElementAdvantage {
	private static final Map<String, TagKey<EntityType<?>>> TAGS = new LinkedHashMap<>();

	static {
		for (String element : ElementTable.BASES) {
			TAGS.put(element, TagKey.of(RegistryKeys.ENTITY_TYPE, Aptitudes.id("element_" + element)));
		}
	}

	private ElementAdvantage() {
	}

	/** Elemento de la criatura, o {@code null} si es neutra o si ya tiene sus propias debilidades (MEC-2), que no se suman a estas. */
	@Nullable
	private static String elementOf(LivingEntity target) {
		if (dev.aptitudes.mob.ElementAffinity.covers(target)) return null;
		for (var entry : TAGS.entrySet()) {
			if (target.getType().isIn(entry.getValue())) return entry.getKey();
		}
		return null;
	}

	/** Ventaja contra {@code target} y entorno de {@code p}. */
	public static float of(ServerPlayerEntity p, Element element, LivingEntity target) {
		return (float) (ElementTable.multiplier(element.key(), elementOf(target)) * ElementEvolution.environment(p, element.key()));
	}

	public static float of(ServerPlayerEntity p, Fusion fusion, LivingEntity target) {
		double environment = (ElementEvolution.environment(p, fusion.first()) + ElementEvolution.environment(p, fusion.second())) / 2;
		return (float) (ElementTable.multiplier(fusion, elementOf(target)) * environment);
	}
}

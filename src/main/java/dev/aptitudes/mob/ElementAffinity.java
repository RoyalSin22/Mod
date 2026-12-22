package dev.aptitudes.mob;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.role.Element;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.function.BooleanSupplier;

/**
 * MEC-2: aplica {@link ElementAffinityRules} al daño elemental. Las habilidades de elementos abren un ámbito con
 * {@link #during} mientras reparten su daño, y {@code RolePassives.modifyOutgoingDamage} multiplica cada golpe dentro del
 * ámbito por la afinidad de la víctima ({@link #multiplier}). Fuera de un ámbito (golpes normales, otros roles) no cambia
 * nada. Solo se usa desde el hilo del servidor; los ámbitos anidados restauran el anterior al salir.
 */
public final class ElementAffinity {
	@Nullable private static String first;
	@Nullable private static String second;

	private ElementAffinity() {}

	/** Ejecuta {@code action} con {@code element} como elemento del daño. */
	public static boolean during(Element element, BooleanSupplier action) {
		return during(id(element), null, action);
	}

	/** Igual, para golpes de dos elementos (fusiones): se aplica la media de los dos. */
	public static boolean during(Element element, @Nullable Element other, BooleanSupplier action) {
		return during(id(element), other == null ? null : id(other), action);
	}

	private static boolean during(String a, @Nullable String b, BooleanSupplier action) {
		String prevFirst = first, prevSecond = second;
		first = a;
		second = b;
		try {
			return action.getAsBoolean();
		} finally {
			first = prevFirst;
			second = prevSecond;
		}
	}

	/** Multiplicador del golpe en curso contra {@code target}: 1 fuera de un ámbito, si la opción está apagada o sin afinidad. */
	public static float multiplier(LivingEntity target) {
		if (first == null || !Aptitudes.config().elementAffinities) return 1.0f;
		String entity = Registries.ENTITY_TYPE.getId(target.getType()).toString();
		double m = second == null ? ElementAffinityRules.multiplier(entity, first) : ElementAffinityRules.multiplier(entity, first, second);
		return (float) m;
	}

	private static String id(Element element) {
		return element.name().toLowerCase(Locale.ROOT);
	}
}

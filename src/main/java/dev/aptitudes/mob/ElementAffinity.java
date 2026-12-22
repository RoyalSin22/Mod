package dev.aptitudes.mob;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.role.Element;
import dev.aptitudes.role.Fusion;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;

/**
 * MEC-2: aplica {@link ElementAffinityRules} al daño elemental. Las habilidades de elementos abren un ámbito con
 * {@link #during} mientras reparten su daño, y {@code RolePassives.modifyOutgoingDamage} multiplica cada golpe dentro del
 * ámbito por la afinidad de la víctima ({@link #multiplier}). Fuera de un ámbito (golpes normales, otros roles) no cambia
 * nada. Solo se usa desde el hilo del servidor; los ámbitos anidados restauran el anterior al salir.
 */
public final class ElementAffinity {
	@Nullable private static String element;
	@Nullable private static Fusion fusion;

	private ElementAffinity() {}

	/** Ejecuta {@code action} con {@code element} como elemento del daño. */
	public static boolean during(Element element, BooleanSupplier action) {
		return during(element.key(), null, action);
	}

	/** Igual, para una fusión: su propia afinidad o, si la criatura no la tiene, la media de sus dos elementos. */
	public static boolean during(Fusion fusion, BooleanSupplier action) {
		return during(null, fusion, action);
	}

	private static boolean during(@Nullable String newElement, @Nullable Fusion newFusion, BooleanSupplier action) {
		String prevElement = element;
		Fusion prevFusion = fusion;
		element = newElement;
		fusion = newFusion;
		try {
			return action.getAsBoolean();
		} finally {
			element = prevElement;
			fusion = prevFusion;
		}
	}

	/** Multiplicador del golpe en curso contra {@code target}: 1 fuera de un ámbito, si la opción está apagada o sin afinidad. */
	public static float multiplier(LivingEntity target) {
		if ((element == null && fusion == null) || !Aptitudes.config().elementAffinities) return 1.0f;
		String entity = entityId(target);
		double m = fusion != null ? ElementAffinityRules.fusionMultiplier(entity, fusion) : ElementAffinityRules.multiplier(entity, element);
		return (float) m;
	}

	/** ¿Manda aquí esta tabla? Entonces no se suma el ciclo de ventaja de V103 ({@code ability/ElementAdvantage}). */
	public static boolean covers(LivingEntity target) {
		return Aptitudes.config().elementAffinities && ElementAffinityRules.TABLE.containsKey(entityId(target));
	}

	private static String entityId(LivingEntity target) {
		return Registries.ENTITY_TYPE.getId(target.getType()).toString();
	}
}

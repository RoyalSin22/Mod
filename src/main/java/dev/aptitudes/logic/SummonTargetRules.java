package dev.aptitudes.logic;

import java.util.Comparator;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/**
 * ENT-1: orden de preferencia de lo que ataca por su cuenta (invocaciones, dron y torre Tesla): primero los enemigos
 * reales, del más cercano al más lejano; el muñeco de entrenamiento, solo como último recurso.
 */
public final class SummonTargetRules {
	private SummonTargetRules() {
	}

	public static <T> Comparator<T> order(Predicate<? super T> isDummy, ToDoubleFunction<? super T> distance) {
		return Comparator.<T, Boolean>comparing(candidate -> isDummy.test(candidate)).thenComparingDouble(distance);
	}
}

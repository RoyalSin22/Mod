package dev.aptitudes.mob.ai;

import java.util.ArrayList;
import java.util.List;

/**
 * IA-1: ¿toca un {@link TelegraphedMove.Area} la caja de un objetivo? Todo va relativo a los pies del mob, con el frente
 * {@code (fx, fz)} unitario y la escala del mob. Se usa el punto más cercano de la caja, no su centro, para que las
 * criaturas anchas no esquiven por el centro. Puro (generaliza {@code OsarioStrikeRules.contact}).
 */
public final class TelegraphedGeometry {
	private static final double EPSILON = 1e-9;

	private TelegraphedGeometry() {}

	public record Bounds(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {}

	public record Point(double x, double y, double z) {}

	/**
	 * Punto de contacto (para la línea de visión) o null si el área no toca la caja. La caja va relativa al origen del
	 * área: los pies del mob o, para {@link TelegraphedMove.Shape#MARK}, el punto fijado bajo el objetivo.
	 */
	public static Point contact(TelegraphedMove.Area area, Bounds box, double fx, double fz, double scale) {
		double lower = Math.max(box.minY(), area.minY() * scale), upper = Math.min(box.maxY(), area.maxY() * scale);
		if (lower > upper + EPSILON) return null;
		double y = Math.clamp((area.minY() + area.maxY()) * .5 * scale, lower, Math.max(lower, upper));
		double radius = area.radius() * scale;
		return switch (area.shape()) {
			case CIRCLE, MARK -> {
				double ahead = area.shape() == TelegraphedMove.Shape.MARK ? 0 : area.offset() * scale;
				double cx = fx * ahead, cz = fz * ahead;
				double x = Math.clamp(cx, box.minX(), box.maxX()), z = Math.clamp(cz, box.minZ(), box.maxZ());
				yield sq(x - cx) + sq(z - cz) <= sq(radius) + EPSILON ? new Point(x, y, z) : null;
			}
			case RING -> {
				double x = Math.clamp(0, box.minX(), box.maxX()), z = Math.clamp(0, box.minZ(), box.maxZ());
				if (sq(x) + sq(z) > sq(radius) + EPSILON) yield null;
				double far = Math.max(sq(box.minX()), sq(box.maxX())) + Math.max(sq(box.minZ()), sq(box.maxZ()));
				double inner = area.inner() * scale;
				if (far < sq(inner) - EPSILON) yield null;
				// Punto de la caja en la dirección de su centro, a una distancia dentro del anillo.
				double mx = (box.minX() + box.maxX()) * .5, mz = (box.minZ() + box.maxZ()) * .5;
				double len = Math.hypot(mx, mz);
				if (len < EPSILON) yield new Point(Math.clamp(inner, box.minX(), box.maxX()), y, z);
				double d = Math.clamp(len, inner, radius);
				yield new Point(Math.clamp(mx / len * d, box.minX(), box.maxX()), y, Math.clamp(mz / len * d, box.minZ(), box.maxZ()));
			}
			case CONE -> {
				if (box.minX() <= 0 && box.maxX() >= 0 && box.minZ() <= 0 && box.maxZ() >= 0) yield new Point(0, y, 0);
				double sin = Math.sin(Math.toRadians(area.halfAngle())), cos = Math.cos(Math.toRadians(area.halfAngle()));
				List<Point> polygon = rectangle(box, y);
				for (int side : new int[] {-1, 1}) {
					polygon = clip(polygon, sin * fx + side * cos * fz, sin * fz - side * cos * fx, 0);
					if (polygon.isEmpty()) yield null;
				}
				Point closest = closestToOrigin(polygon, y);
				yield sq(closest.x()) + sq(closest.z()) <= sq(radius) + EPSILON ? closest : null;
			}
			case LINE -> {
				double half = area.width() * .5 * scale;
				List<Point> polygon = rectangle(box, y);
				// Hacia delante entre 0 y el alcance, y a menos de media anchura a cada lado.
				polygon = clip(polygon, fx, fz, 0);
				if (!polygon.isEmpty()) polygon = clip(polygon, -fx, -fz, -radius);
				if (!polygon.isEmpty()) polygon = clip(polygon, fz, -fx, -half);
				if (!polygon.isEmpty()) polygon = clip(polygon, -fz, fx, -half);
				yield polygon.isEmpty() ? null : closestToOrigin(polygon, y);
			}
		};
	}

	private static List<Point> rectangle(Bounds box, double y) {
		return List.of(new Point(box.minX(), y, box.minZ()), new Point(box.maxX(), y, box.minZ()),
				new Point(box.maxX(), y, box.maxZ()), new Point(box.minX(), y, box.maxZ()));
	}

	/** Conserva la parte del polígono convexo con {@code nx·x + nz·z ≥ d}. */
	private static List<Point> clip(List<Point> polygon, double nx, double nz, double d) {
		List<Point> result = new ArrayList<>(polygon.size() + 1);
		Point previous = polygon.getLast();
		double previousDistance = previous.x() * nx + previous.z() * nz - d;
		for (Point p : polygon) {
			double distance = p.x() * nx + p.z() * nz - d;
			if ((distance >= -EPSILON) != (previousDistance >= -EPSILON)) {
				double t = previousDistance / (previousDistance - distance);
				result.add(new Point(previous.x() + t * (p.x() - previous.x()), p.y(), previous.z() + t * (p.z() - previous.z())));
			}
			if (distance >= -EPSILON) result.add(p);
			previous = p;
			previousDistance = distance;
		}
		return result;
	}

	private static Point closestToOrigin(List<Point> polygon, double y) {
		if (polygon.size() == 1) return polygon.getFirst();
		Point closest = polygon.getFirst();
		double best = Double.MAX_VALUE;
		for (int i = 0; i < polygon.size(); i++) {
			Point a = polygon.get(i), b = polygon.get((i + 1) % polygon.size());
			double dx = b.x() - a.x(), dz = b.z() - a.z(), size = dx * dx + dz * dz;
			double t = size < EPSILON ? 0 : Math.clamp(-(a.x() * dx + a.z() * dz) / size, 0, 1);
			Point p = new Point(a.x() + t * dx, y, a.z() + t * dz);
			double distance = sq(p.x()) + sq(p.z());
			if (distance < best) {
				best = distance;
				closest = p;
			}
		}
		return closest;
	}

	private static double sq(double x) {
		return x * x;
	}
}

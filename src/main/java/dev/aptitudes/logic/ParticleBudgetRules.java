package dev.aptitudes.logic;

/**
 * OPT-3: presupuesto de partículas de los efectos de batalla en el cliente, como un cubo de fichas. Se rellena cada tick con
 * {@code perSecond / 20} fichas hasta un segundo de margen; cada partícula gasta su coste (las de trozos de bloque, más). Cuando el
 * cubo baja de la mitad, {@link #countFactor()} reduce el número de partículas de cada efecto en lugar de cortarlos a medias; si se
 * vacía, las que no caben se descartan. Solo cuenta lo que dibujan los efectos del mod ({@code FxClient}); las partículas de vanilla
 * y las que manda el servidor no pasan por aquí. Puro (sin Minecraft); no es seguro entre hilos: se usa desde el hilo del cliente.
 */
public final class ParticleBudgetRules {
	/** Presupuesto por defecto, mínimo y máximo de la opción de cliente {@code fxParticleBudget} (partículas por segundo; 0 = sin límite). */
	public static final int DEFAULT_PER_SECOND = 2400;
	public static final int MIN_PER_SECOND = 200;
	public static final int MAX_PER_SECOND = 20000;
	/** Coste de una partícula normal y de un trozo de bloque ({@code ChunkParticle}, con modelo y física propios). */
	public static final int COST_PARTICLE = 1;
	public static final int COST_CHUNK = 3;
	/** Por debajo de esta fracción del cubo los efectos empiezan a adelgazar. */
	public static final double THIN_BELOW = 0.5;
	/** Lo mínimo a lo que se reduce el número de partículas de un efecto mientras queden fichas. */
	public static final double MIN_FACTOR = 0.25;

	private int perSecond;
	private double tokens;
	private long spentThisSecond, droppedThisSecond, lastSpent, lastDropped;
	private int ticks;

	public ParticleBudgetRules(int perSecond) {
		setPerSecond(perSecond);
		tokens = capacity();
	}

	/** Valor válido de la opción: 0 (sin límite) o dentro de [{@link #MIN_PER_SECOND}, {@link #MAX_PER_SECOND}]. */
	public static int validated(int perSecond) {
		if (perSecond <= 0) return 0;
		return Math.clamp(perSecond, MIN_PER_SECOND, MAX_PER_SECOND);
	}

	public void setPerSecond(int perSecond) {
		this.perSecond = validated(perSecond);
		if (!unlimited()) tokens = Math.min(tokens, capacity());
	}

	public boolean unlimited() {
		return perSecond == 0;
	}

	/** Margen del cubo: un segundo de presupuesto. */
	public double capacity() {
		return perSecond;
	}

	/** Un tick del cliente: rellena el cubo y, cada 20 ticks, cierra la estadística del último segundo. */
	public void tick() {
		if (!unlimited()) tokens = Math.min(capacity(), tokens + perSecond / 20.0);
		if (++ticks >= 20) {
			ticks = 0;
			lastSpent = spentThisSecond;
			lastDropped = droppedThisSecond;
			spentThisSecond = 0;
			droppedThisSecond = 0;
		}
	}

	/** ¿Cabe una partícula de este coste? Si cabe, la gasta. */
	public boolean tryTake(int cost) {
		if (cost <= 0) return true;
		if (!unlimited()) {
			if (tokens < cost) {
				droppedThisSecond++;
				return false;
			}
			tokens -= cost;
		}
		spentThisSecond += cost;
		return true;
	}

	/**
	 * Factor para el número de partículas de un efecto nuevo: 1 con el cubo por encima de {@link #THIN_BELOW}; baja en línea recta
	 * hasta {@link #MIN_FACTOR} con el cubo vacío.
	 */
	public double countFactor() {
		if (unlimited()) return 1.0;
		double fill = capacity() <= 0 ? 1.0 : tokens / capacity();
		if (fill >= THIN_BELOW) return 1.0;
		return MIN_FACTOR + (1.0 - MIN_FACTOR) * Math.max(0, fill) / THIN_BELOW;
	}

	public double tokens() {
		return tokens;
	}

	/** Fichas gastadas y partículas descartadas en el último segundo completo (para {@code /aptfx budget}). */
	public long lastSpent() {
		return lastSpent;
	}

	public long lastDropped() {
		return lastDropped;
	}
}

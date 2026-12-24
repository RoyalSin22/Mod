package dev.aptitudes.logic;

import dev.aptitudes.logic.PlantedSaplings.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** La prueba de Maestro del Druida cuenta árboles crecidos, no retoños plantados. */
class PlantedSaplingsTest {
	private static final UUID A = new UUID(0, 1);
	private static final UUID B = new UUID(0, 2);

	@Test
	void onlyANaturalTrunkIsAGrownTree() {
		assertEquals(Spot.SAPLING, PlantedSaplings.spot(true, false, false));
		assertEquals(Spot.TREE, PlantedSaplings.spot(false, true, false));
		assertEquals(Spot.GONE, PlantedSaplings.spot(false, true, true)); // tronco puesto a mano
		assertEquals(Spot.GONE, PlantedSaplings.spot(false, false, false)); // retoño arrancado
	}

	@Test
	void replantingTheSameSpotIsStillOneSapling() {
		PlantedSaplings saplings = new PlantedSaplings(10);
		saplings.plant(1L, A);
		saplings.plant(1L, B);
		assertEquals(List.of(1L), saplings.positions());
		assertEquals(B, saplings.owner(1L));
		saplings.remove(1L);
		assertNull(saplings.owner(1L));
	}

	@Test
	void theOldestIsForgottenWhenFull() {
		PlantedSaplings saplings = new PlantedSaplings(2);
		saplings.plant(1L, A);
		saplings.plant(2L, A);
		saplings.plant(1L, A); // vuelve a ser el más reciente
		saplings.plant(3L, A);
		assertEquals(List.of(1L, 3L), saplings.positions());
	}
}

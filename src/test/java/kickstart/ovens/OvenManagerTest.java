package kickstart.ovens;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import kickstart.order.OrderLineEntity;

import java.util.ArrayList;
import java.util.NoSuchElementException;

class OvenManagerTest {

	private OvenManager ovenManager;

	@BeforeEach
	void setUp() {
		ovenManager = new OvenManager();
	}

	@Test
	void testInitialOvenSetup() {
		assertEquals(4, ovenManager.getOvens("Suedvorstadt").size());
		assertEquals(4, ovenManager.getOvens("Altstadt").size());
		assertEquals(4, ovenManager.getOvens("Neustadt").size());
	}

	@Test
	void testAddOven() {
		ovenManager.addOven("Suedvorstadt");
		assertEquals(5, ovenManager.getOvens("Suedvorstadt").size());
	}

	@Test
	void testRemoveOven() {
		ovenManager.addOven("Suedvorstadt");
		ovenManager.removeOven("Suedvorstadt");
		assertEquals(4, ovenManager.getOvens("Suedvorstadt").size());
	}

	@Test
	void testRemoveOvenWhenNotRemovable() {
		Exception exception = assertThrows(IllegalArgumentException.class, () -> {
			ovenManager.removeOven("Unknown");
		});
		assertEquals("Location Unknown does not exist!", exception.getMessage());
	}

	@Test
	void testOccupyOvenByLocation() {
		OrderLineEntity orderLine = Mockito.mock(OrderLineEntity.class);
		ovenManager.occupyOven("Suedvorstadt", orderLine);

		ArrayList<Oven> ovens = ovenManager.getOvens("Suedvorstadt");
		assertEquals(Status.OCCUPIED, ovens.get(0).getStatus());
	}

	@Test
	void testOccupyOvenById() {
		OrderLineEntity orderLine = Mockito.mock(OrderLineEntity.class);
		ovenManager.occupyOven("Altstadt", 1, orderLine);

		ArrayList<Oven> ovens = ovenManager.getOvens("Altstadt");
		assertEquals(Status.OCCUPIED, ovens.get(0).getStatus());
	}

	@Test
	void testFreeOven() {
		OrderLineEntity orderLine = Mockito.mock(OrderLineEntity.class);
		ovenManager.occupyOven("Neustadt", 1, orderLine);
		OrderLineEntity freedOrderLine = ovenManager.freeOven("Neustadt", 1);

		ArrayList<Oven> ovens = ovenManager.getOvens("Neustadt");
		assertTrue(ovens.get(0).isEmpty());
		assertEquals(orderLine, freedOrderLine);
	}

	@Test
	void testIsOvenAvailable() {
		assertTrue(ovenManager.isOvenAvailable("Altstadt"));

		OrderLineEntity orderLine = Mockito.mock(OrderLineEntity.class);
		ovenManager.occupyOven("Altstadt", 1, orderLine);

		assertFalse(ovenManager.isOvenAvailable("Altstadt", 1));
	}

	@Test
	void testCheckOverload() {
		ovenManager.checkOverload("Suedvorstadt");
		assertEquals(0, ovenManager.getOverloadCount("Suedvorstadt"));

		OrderLineEntity orderLine = Mockito.mock(OrderLineEntity.class);
		ovenManager.occupyOven("Suedvorstadt", orderLine);
		ovenManager.checkOverload("Suedvorstadt");

		assertEquals(0, ovenManager.getOverloadCount("Suedvorstadt"));
	}

	@Test
	void testInvalidLocation() {
		Exception exception = assertThrows(IllegalArgumentException.class, () -> {
			ovenManager.getOvens("InvalidLocation");
		});
		assertEquals("Location InvalidLocation does not exist!", exception.getMessage());
	}
}

package kickstart.ovens;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import kickstart.order.OrderLineEntity;

class OvenTest {

	private Oven oven;

	@BeforeEach
	void setUp() {
		oven = new Oven(1);
	}

	@Test
	void testInitialStatus() {
		assertEquals(1, oven.getId());
		assertEquals(0, oven.getRemainingTime());
		assertEquals(Status.EMPTY, oven.getStatus());
		assertTrue(oven.isEmpty());
		assertEquals("", oven.getProductName());
	}

	@Test
	void testOccupyOvenSuccessfully() {
		OrderLineEntity orderLine = Mockito.mock(OrderLineEntity.class);
		Mockito.when(orderLine.getProductName()).thenReturn("Pizza Margherita");

		boolean occupied = oven.occupy(orderLine);

		assertTrue(occupied);
		assertEquals(Status.OCCUPIED, oven.getStatus());
		assertEquals(1, oven.getRemainingTime());
		assertEquals("Pizza Margherita", oven.getProductName());
	}

	@Test
	void testOccupyOvenWhenAlreadyOccupied() {
		OrderLineEntity orderLine1 = Mockito.mock(OrderLineEntity.class);
		OrderLineEntity orderLine2 = Mockito.mock(OrderLineEntity.class);

		oven.occupy(orderLine1);
		boolean occupied = oven.occupy(orderLine2);

		assertFalse(occupied);
		assertEquals(Status.OCCUPIED, oven.getStatus());
		assertEquals(orderLine1, oven.free());
	}

	@Test
	void testGetProductNameWhenEmpty() {
		assertEquals("", oven.getProductName());
	}
}

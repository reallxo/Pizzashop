package kickstart.order;

import kickstart.catalog.DisplayItem;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.quantity.Metric;

import static org.junit.jupiter.api.Assertions.*;

class OrderLineEntityTest {
	OrderLineEntity orderLineTest;
	DisplayItem productTest;


	@BeforeEach
	void setUp() {
		productTest = new DisplayItem("Pizza Peperoni", "PizzaPeperoni", Metric.UNIT, "path/to/image");
		orderLineTest = new OrderLineEntity(productTest.getId(), productTest.getName(), 2, 1);
	}

	@AfterEach
	void tearDown() {
		orderLineTest = null;
		productTest = null;
	}


	@Test
	void testGetters() {
		assertNotNull(orderLineTest.getiD());
		assertEquals(productTest.getId(), orderLineTest.getProductId());
		assertEquals(productTest.getName(), orderLineTest.getProductName());
		assertEquals(2, orderLineTest.getQuantity());
		assertEquals(1, orderLineTest.getNumberOrder());
	}

	@Test
	void testIncrementQuantity() {
		orderLineTest.incrementQuantity();
		assertEquals(3, orderLineTest.getQuantity());
	}

	@Test
	void testDecrementQuantity() {
		assertFalse(orderLineTest.decrementQuantity());
		assertEquals(1, orderLineTest.getQuantity());
		assertTrue(orderLineTest.decrementQuantity());
		assertEquals(0, orderLineTest.getQuantity());
		assertThrows(IllegalStateException.class, () -> orderLineTest.decrementQuantity());
	}
}
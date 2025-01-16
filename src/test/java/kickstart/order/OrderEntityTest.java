package kickstart.order;

import kickstart.catalog.DisplayItem;
import kickstart.customer.Customer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Metric;
import org.salespointframework.useraccount.UserAccount;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


class OrderEntityTest {
	OrderEntity orderTest;
	OrderLineEntity orderLineTest1;
	OrderLineEntity orderLineTest2;


	@BeforeEach
	void setUp() {
		UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("testAccount");
		orderTest = new OrderEntity(userId, Cash.CASH, 1, false, Customer.Location.ALTSTADT);

		DisplayItem product1 = new DisplayItem("Pizza Peperoni","PizzaPeperoni", Metric.UNIT, "path/to/image");
		DisplayItem product2 = new DisplayItem("Cola", "Cola", Metric.UNIT, "path/to/image");
		orderLineTest1 = new OrderLineEntity(product1.getId(), product1.getName(), 2, 1);
		orderLineTest2 = new OrderLineEntity(product2.getId(), product2.getName(), 2, 1);

		ArrayList<CartItem> cartItems = new ArrayList<>();
		Cart cart = new Cart();
		cart.addOrUpdateItem(product1, orderLineTest1.getQuantity());
		cart.addOrUpdateItem(product2, orderLineTest2.getQuantity());
		cart.addItemsTo(orderTest);
		for(CartItem item : cart) {
			cartItems.add(item);
		}
		orderTest.pay(cartItems);
	}

	@AfterEach
	void tearDown() {
		orderTest = null;
		orderLineTest1 = null;
		orderLineTest2 = null;
	}

	@Test
	void testConstructor() {
		UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("testAccount");
		assertThrows(IllegalArgumentException.class, () -> new OrderEntity(userId, Cash.CASH, -1, false, Customer.Location.ALTSTADT));
		assertThrows(NullPointerException.class, () -> new OrderEntity(userId, Cash.CASH, 1, false, null));
	}

	@Test
	void getGetters() {
		List<OrderLineEntity> testList = List.of(orderLineTest1, orderLineTest2);
		assertEquals(testList, orderTest.getIncomingOrderLines());
		assertEquals(OrderStatus.PAID, orderTest.getCurrentOrderStatus());
		assertEquals(Customer.Location.ALTSTADT, orderTest.getLocation());
		assertFalse(orderTest.isWillBePickedUp());
	}

	@Test
	void testAddToReadyOrderLines() {
		DisplayItem product = new DisplayItem("Pizza Speciale", "PizzaSpeciale", Metric.UNIT, "path/to/image");
		assertThrows(NullPointerException.class, () -> orderTest.addToReadyOrderLines(null));
		assertThrows(IllegalArgumentException.class, () -> orderTest.addToReadyOrderLines(new OrderLineEntity(product.getId(), product.getName(), 1, 2)));

		orderTest.addToReadyOrderLines(orderLineTest1);
		assertEquals(1, orderTest.getReadyOrderLines().size());
		assertEquals(1, orderTest.getReadyOrderLines().getFirst().getQuantity());

		orderTest.addToReadyOrderLines(orderLineTest1);
		assertEquals(2, orderTest.getReadyOrderLines().getFirst().getQuantity());

		OrderLineEntity orderLine = new OrderLineEntity(product.getId(), product.getName(), 1, 2);
		assertThrows(IllegalArgumentException.class, () -> orderTest.addToReadyOrderLines(orderLine));
	}

	@Test
	void testReduceQuantity() {
		assertThrows(NullPointerException.class, () -> orderTest.reduceQuantity(null));
		orderTest.reduceQuantity(orderLineTest1);
		assertEquals(1, orderLineTest1.getQuantity());
		assertEquals(OrderStatus.IN_PROCESS, orderTest.getCurrentOrderStatus());
		orderTest.reduceQuantity(orderLineTest1);
		assertEquals(1, orderTest.getIncomingOrderLines().size());
		assertThrows(IllegalArgumentException.class, () -> orderTest.reduceQuantity(orderLineTest1));
	}

	@Test
	void testCheckIfReady() {
		assertFalse(orderTest.checkIfReady());
		assertNotEquals(OrderStatus.READY, orderTest.getCurrentOrderStatus());
		orderTest.addToReadyOrderLines(orderLineTest1);
		orderTest.addToReadyOrderLines(orderLineTest1);
		orderTest.addToReadyOrderLines(orderLineTest2);
		orderTest.addToReadyOrderLines(orderLineTest2);
		assertFalse(orderTest.checkIfReady());
		orderTest.reduceQuantity(orderLineTest1);
		orderTest.reduceQuantity(orderLineTest1);
		orderTest.reduceQuantity(orderLineTest2);
		orderTest.reduceQuantity(orderLineTest2);
		assertTrue(orderTest.checkIfReady());
		assertEquals(OrderStatus.READY, orderTest.getCurrentOrderStatus());
	}

}
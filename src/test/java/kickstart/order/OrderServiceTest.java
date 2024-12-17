package kickstart.order;

import kickstart.catalog.DisplayItem;
import kickstart.customer.Customer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.order.Cart;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Metric;
import org.salespointframework.useraccount.UserAccount;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private OrderService orderService;
    private OrderEntity testOrder1;
	private OrderEntity testOrder2;
    private OrderLineEntity testOrderLine1;
	private OrderLineEntity testOrderLine2;
	private OrderLineEntity testOrderLine3;

    @BeforeEach
    void setUp() {
        orderService = new OrderService();
		DisplayItem displayItem1 = new DisplayItem("Pizza Peperoni", "PizzaPeperoni", Metric.UNIT, "path/to/image");
		DisplayItem displayItem2 = new DisplayItem("Cola","Cola", Metric.UNIT, "path/to/image");
    	DisplayItem displayItem3 = new DisplayItem("Fanta", "Fanta", Metric.UNIT, "path/to/image");
		Cart cart = new Cart();

		UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("testUser");

		cart.addOrUpdateItem(displayItem1, 1);
		cart.addOrUpdateItem(displayItem2, 2);
		testOrder1 = new OrderEntity(userId, Cash.CASH, 1, false, Customer.Location.ALTSTADT);
		cart.addItemsTo(testOrder1);
		cart.clear();
		orderService.addOrder(testOrder1);
		testOrder1.pay();

		cart.addOrUpdateItem(displayItem3, 1);
		testOrder2 = new OrderEntity(userId, Cash.CASH, 2, false, Customer.Location.ALTSTADT);
		cart.addItemsTo(testOrder2);
		cart.clear();
		testOrder2.pay();

		testOrderLine1 = testOrder1.getIncomingOrderLines().getFirst();
		testOrderLine2 = testOrder1.getIncomingOrderLines().getLast();
		testOrderLine3 = testOrder2.getIncomingOrderLines().getFirst();
	}

	@AfterEach
	void tearDown() {
		testOrder1 = null;
		testOrder2 = null;
		testOrderLine1 = null;
		testOrderLine2 = null;
		testOrderLine3 = null;
	}

    @Test
    void testAddOrder() {
		assertThrows(IllegalArgumentException.class, () -> orderService.addOrder(testOrder1));
    	orderService.addOrder(testOrder2);
		assertEquals(2, orderService.getOrders().size());
		assertEquals(testOrder2, orderService.getOrders().getLast());
	}

    @Test
    void testGetNextPizza() {
		assertEquals(testOrder1.getIncomingOrderLines().getFirst(), orderService.getNextPizza());
    	testOrder1.getIncomingOrderLines().remove(orderService.getNextPizza());
		assertNull(orderService.getNextPizza());
	}

	@Test
    void testFindOrderLine() {
		assertEquals(testOrderLine1, orderService.findOrderLine(testOrderLine1.getiD()));
    	assertNull(orderService.findOrderLine("randomIDThatDoesNotExist"));
	}

    @Test
    void testUpdateIncomingOrders() {
		assertThrows(NullPointerException.class, () -> orderService.updateIncomingOrders(null));
    	orderService.updateIncomingOrders(testOrderLine1);
		assertNull(orderService.findOrderLine(testOrderLine1.getiD()));
		orderService.updateIncomingOrders(testOrderLine2);
		assertEquals(1, orderService.findOrderLine(testOrderLine2.getiD()).getQuantity());
	}


    @Test
    void testAddToReadyOrderLines() {
		assertThrows(NullPointerException.class, () -> orderService.addToReadyOrderLines(null));
		orderService.addToReadyOrderLines(testOrderLine1);
		assertEquals(List.of(testOrderLine1), orderService.getOrders().getFirst().getReadyOrderLines());
	}

    @Test
    void testProcessOrderLine() {
		assertTrue(orderService.processOrderLine(testOrderLine1.getiD()));
    	orderService.processOrderLine(testOrderLine2.getiD());
		assertEquals(List.of(testOrderLine2), orderService.getOrders().getFirst().getReadyOrderLines());
		assertEquals(1, orderService.getOrders().getFirst().getIncomingOrderLines().getFirst().getQuantity());
		assertFalse(orderService.processOrderLine("randomIDThatDoesNotExist"));
	}
}

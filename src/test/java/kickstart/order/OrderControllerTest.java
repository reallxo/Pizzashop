package kickstart.order;

import kickstart.catalog.ProductCatalog;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import kickstart.customer.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderControllerTest {


    @Mock
    private CustomerManagement customerManagement;

    @Mock
    private Model model;

    @InjectMocks
    private OrderController orderController;

	@Spy
	private OrderService orderService;

    @BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);

		UserAccount.UserAccountIdentifier mockUserAccountId = mock(UserAccount.UserAccountIdentifier.class);
		when(mockUserAccountId.toString()).thenReturn("testId");

		UserAccount mockUserAccount = mock(UserAccount.class);
		when(mockUserAccount.getId()).thenReturn(mockUserAccountId);

		Session mockSession = mock(Session.class);
		when(mockSession.getLocation()).thenReturn(Customer.Location.ALTSTADT);

		when(customerManagement.getCurrentSession()).thenReturn(mockSession);
		orderService.completedOrders = new ArrayList<>();
	}


    @Test
    void testShowIncomingOrders_ValidLocation() {
        when(customerManagement.getCurrentSession().getLocation()).thenReturn(Customer.Location.ALTSTADT);

        String view = orderController.showIncomingOrders(model, mock(RedirectAttributes.class));

        assertEquals("incomingorders", view);
        verify(model).addAttribute(eq("orders"), any());
    }

	@Test
	void testCancelOrder_ValidOrder() {
		UserAccount.UserAccountIdentifier mockUserAccountId = mock(UserAccount.UserAccountIdentifier.class);
		when(mockUserAccountId.toString()).thenReturn("testId");

		UserAccount mockUserAccount = mock(UserAccount.class);
		when(mockUserAccount.getId()).thenReturn(mockUserAccountId);

		OrderEntity mockOrder = mock(OrderEntity.class);
		when(orderService.findOrder("testId")).thenReturn(mockOrder);
		when(mockOrder.getCurrentOrderStatus()).thenReturn(OrderStatus.PAID);

		String view = orderController.cancelOrder(mockUserAccount, model);

		assertEquals("redirect:/canceled", view);
		verify(mockOrder).setCanceled();
		assertTrue(orderService.completedOrders.contains(mockOrder), "Order should be completed.");
	}

    @Test
	void testReadyOrders_ValidLocation() {
		List<OrderEntity> mockPickupOrders = List.of(mock(OrderEntity.class));
		List<OrderEntity> mockDeliveryOrders = List.of(mock(OrderEntity.class));
		when(orderService.filterPickup(Customer.Location.ALTSTADT)).thenReturn(mockPickupOrders);
		when(orderService.filterDelivery(Customer.Location.ALTSTADT)).thenReturn(mockDeliveryOrders);

		String view = orderController.readyOrders(model, mock(RedirectAttributes.class));

		assertEquals("readyorders", view);
		verify(model).addAttribute("pickUpOrders", mockPickupOrders);
		verify(model).addAttribute("deliveryOrders", mockDeliveryOrders);
	}

}

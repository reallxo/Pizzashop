package kickstart.order;

import jakarta.servlet.http.HttpServletRequest;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.*;

@Controller
public class OrderController {

	private final CustomerManagement customerManagement;
	private final OrderService orderService;

	public OrderController(OrderManagement<Order> orderManagement, CustomerManagement customerManagement, OrderService orderService) {
		this.customerManagement = customerManagement;
		this.orderService = orderService;
	}

	/**
	 * Retrieves a list of incoming orders from the {@link OrderService}
	 * And displays all currently incoming orders for users with the 'BOSS' role
	 */
	@GetMapping("/incoming_orders")
	@PreAuthorize("hasRole('BOSS')")
	public String showIncomingOrders(Model model) {
		List<OrderEntity> orders = orderService.getDisplayOrders();
		model.addAttribute("orders", orders);
		return "incomingorders";
	}

	/**
	 * Displays the canceled order page for the logged-in user
	 * Retrieves the user's completed order and its status, then adds the status to the model
	 *
	 * @param userAccount The logged-in user's account information
	 */
	@GetMapping("/canceled")
	public String canceled(Model model, @LoggedIn UserAccount userAccount){
		String id = userAccount.getId().toString();
			OrderEntity order = orderService.findCompletedOrder(id);
			OrderStatus orderStatus = order.getCurrentOrderStatus();
			model.addAttribute("orderStatus", orderStatus);
		return "canceled";
	}

	/**
	 * Cancels an order if it has not yet been processed
	 * If the order status is {@link OrderStatus#PAID}, the order is moved to the list of completed orders,
	 * removed from the active orders, and marked as canceled
	 *
	 * @param userAccount The logged-in user's account information
	 */
	@PostMapping("cancel")
	public String cancelOrder(@LoggedIn UserAccount userAccount, Model model){
		String id = userAccount.getId().toString();
		OrderEntity order = orderService.findOrder(id);
		if (order.getCurrentOrderStatus().equals(OrderStatus.PAID)) {
			orderService.completedOrders.add(order);
			orderService.orders.remove(order);
			order.setCanceled();
			return  ("redirect:/canceled");
		}
		return  ("redirect:/checkout");
	}

	/**
	 * Processes an order line based on the provided item
	 *
	 * @param item    The product ID to be processed
	 * @param request request The {@link HttpServletRequest} object used to set request attributes
	 */
	@PostMapping("/process")
	public String processOrderLine(@RequestParam String item, HttpServletRequest request) {
		if(orderService.processOrderLine(item)) {
			request.setAttribute("pizzaId", item);
			return "forward:/ovens/process";
		}
		return "redirect:/incoming_orders";
	}

	/**
	 * Calls the {@link OrderService#moveAndFinalize(int, String)} method
	 * with the provided order number and order type
	 *
	 * @param orderNumber The number of the order to be finalized
	 * @param orderType   The type of the order (e.g., "delivery" or "pickup")
	 */
	@PostMapping("/finalize_order")
	public String finalizeOrder(Model model, @RequestParam("id") int orderNumber, @RequestParam("orderType") String orderType){
		orderService.moveAndFinalize(orderNumber, orderType);
		return "redirect:/ready_orders";
	}

	/**
	 *  Displays ready orders, separated into pickup and delivery categories
	 * 	Retrieves the list of orders that are ready for pickup and delivery using
	 * 	the {@link OrderService}
	 */
	@GetMapping("/ready_orders")
	public String readyOrders(Model model) {

		List<OrderEntity> deliveryOrders = orderService.filterDelivery();
		List<OrderEntity> pickUpOrders = orderService.filterPickup();

		model.addAttribute("pickUpOrders", pickUpOrders);
		model.addAttribute("deliveryOrders", deliveryOrders);
		return "readyorders";
	}

	/**
	 * Displays the order history for users with the 'BOSS' role
	 * This method processes completed orders, matches each order's user account identifier
	 * with the corresponding customer, and creates a map of customers and their orders
	 */
	@GetMapping("/orderhistory")
	@PreAuthorize("hasRole('BOSS')")
	String orders(Model model) {
		Map<Customer, Order> customers = new HashMap<>();
		orderService.completedOrders.forEach(order -> {
			var x = order.getUserAccountIdentifier();
			customerManagement.findAll().forEach(customer -> {
				var y = customer.getUserAccount().getId();
				if (x.equals(y)) {
					customers.put(customer, order);
				}
			});
		});
		model.addAttribute("orderhistory", customers);
		return "orderhistory";
	}

}
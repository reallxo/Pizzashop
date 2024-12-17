package kickstart.order;

import jakarta.servlet.http.HttpServletRequest;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.*;

@Controller
public class OrderController {

	private final OrderManagement<Order> orderManagement;
	private final CustomerManagement customerManagement;
	private final OrderService orderService;

	public OrderController(OrderManagement<Order> orderManagement, CustomerManagement customerManagement, OrderService orderService) {
		this.orderManagement = orderManagement;
		this.customerManagement = customerManagement;
		this.orderService = orderService;
	}

	@GetMapping("/incoming_orders")
	@PreAuthorize("hasAnyRole('BOSS', 'STAFF')")
	public String showIncomingOrders(Model model) {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if(location == null) {
			return "welcome";
		}
		List<OrderEntity> orders = orderService.getDisplayIncomingOrders(location);
		model.addAttribute("orders", orders);
		return "incomingorders";
	}

	@PostMapping("/process")
	public String processOrderLine(@RequestParam String item, HttpServletRequest request) {
		if(orderService.processOrderLine(item)) {
			request.setAttribute("pizzaId", item);
			return "forward:/ovens/process";
		}
		return "redirect:/incoming_orders";
	}
	@PostMapping("/finalize_order")
	public String finalizeOrder(@RequestParam("id") int orderNumber ){

		orderService.moveAndFinalize(orderNumber);
		return "redirect:/ready_orders";
	}

	@GetMapping("/ready_orders")
	@PreAuthorize("hasAnyRole('BOSS', 'STAFF')")
	public String readyOrders(Model model) {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if(location == null) {
			return "welcome";
		}
		List<OrderEntity> deliveryOrders = orderService.filterDelivery(location);
		List<OrderEntity> pickUpOrders = orderService.filterPickup(location);

		model.addAttribute("pickUpOrders", pickUpOrders);
		model.addAttribute("deliveryOrders", deliveryOrders);
		return "readyorders";
	}

	@GetMapping("/orderhistory")
	@PreAuthorize("hasRole('BOSS')")
	String orders(Model model) {
		List<OrderInformation> ordersWithoutOpenSets = new ArrayList<>();
		List<OrderInformation> ordersWithOpenSets = new ArrayList<>();

		orderService.completedOrders.forEach(order -> {
			customerManagement.findAll().forEach(customer -> {
				if (order.getUserAccountIdentifier().equals(customer.getUserAccount().getId())) {
					if (order.getBorrowedSet() == null) {
						ordersWithoutOpenSets.add(new OrderInformation(customer, order));
					} else {
						ordersWithOpenSets.add(new OrderInformation(customer, order));
					}
				}
			});
		});

		model.addAttribute("ordersWithoutOpenSets", ordersWithoutOpenSets);
		model.addAttribute("ordersWithOpenSets", ordersWithOpenSets);
		return "orderhistory";
	}

	// Staging
	@PostMapping("/returnborrowedset")
	public String returnBorrowedSet(@RequestParam("order") OrderEntity order) {
		orderService.completedOrders.forEach(foundOrder -> {
			if (foundOrder.equals(order)) {
				foundOrder.setBorrowedSet(null);
			}
		});

		return "redirect:orderhistory";
	}

	// Staging
	private class OrderInformation {
		public Customer customerAccount;
		public Order order;

		public OrderInformation(Customer customerAccount, Order order) {
			this.customerAccount = customerAccount;
			this.order = order;
		}

	}


}
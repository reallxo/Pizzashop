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
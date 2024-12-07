package kickstart.order;

import jakarta.servlet.http.HttpServletRequest;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import kickstart.ovens.OrderLineEntity;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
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
	@PreAuthorize("hasRole('BOSS')")
	public String showIncomingOrders(Model model) {
		ArrayList<ArrayList<OrderLineEntity>> orderLines = orderService.getIncomingOrderLines();
		model.addAttribute("orderLines", orderLines);
		return "incomingorders";
	}

	@PostMapping("/process")
	public String processOrderLine(@RequestParam String item, HttpServletRequest request) {
		if(orderService.processOrderLine(item)) {
			request.setAttribute("pizzaId", item);
			return "forward:/ovens/process";
		}
		System.out.println(item);
		return "redirect:/incoming_orders";
	}

	@GetMapping("/ready_orders")
	public String readyOrders(Model model) {
		ArrayList<HashMap<OrderLineEntity, Integer>> readyOrders = orderService.getReadyOrderLines();
		ArrayList<ArrayList<OrderLineEntity>> incomingOrders = orderService.getIncomingOrderLines();

		model.addAttribute("readyOrders", readyOrders);
		return "readyorders";
	}

	@GetMapping("/orderhistory")
	@PreAuthorize("hasRole('BOSS')")
	String orders(Model model) {
		Map<Customer, Order> customers = new HashMap<>();
		var paidOrders = orderManagement.findBy(OrderStatus.PAID);
		paidOrders.forEach(order -> {
			var x = order.getUserAccountIdentifier();
			customerManagement.findAll().forEach(customer -> {
				var y = customer.getUserAccount().getId();
				if (x.equals(y)) {
					// System.out.println(customer.getUserAccount().getUsername());
					customers.put(customer, order);
				}
			});
		});
		model.addAttribute("test", customers);
		return "orderhistory";
	}

}
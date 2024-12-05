package kickstart.order;

import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import kickstart.ovens.OrderLineEntity;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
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
	private final Catalog catalog;
	private final CustomerManagement customerManagement;
	private final OrderService orderService;

	public OrderController(OrderManagement<Order> orderManagement, Catalog catalog, CustomerManagement customerManagement, OrderService orderService) {
		this.orderManagement = orderManagement;
		this.catalog = catalog;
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
	public String processOrderLine(@RequestParam String item) {
		orderService.processOrderLine(item);
		System.out.println(item);
		return "redirect:/incoming_orders";
	}

	@GetMapping("/ready_orders")
	public String processedOrders(Model model) {
		ArrayList<HashMap<OrderLineEntity, Integer>> processedOrders = orderService.getReadyOrderLines();
		System.out.println(processedOrders);
		model.addAttribute("processedOrders", processedOrders);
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
				var iD = order.getOrderLines().stream().findFirst().get().getProductIdentifier();
				Product product = (Product) catalog.findById(iD).get();
				// System.out.println(product);
			});
		});
		model.addAttribute("test", customers);
		return "orderhistory";
	}

}
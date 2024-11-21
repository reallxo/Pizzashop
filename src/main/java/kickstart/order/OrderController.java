package kickstart.order;

import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;

@Controller
public class OrderController {

	private final OrderManagement<Order> orderManagement;
	private final Catalog catalog;
	private final CustomerManagement customerManagement;

	public OrderController(OrderManagement<Order> orderManagement, Catalog catalog,
			CustomerManagement customerManagement) {
		this.orderManagement = orderManagement;
		this.catalog = catalog;
		this.customerManagement = customerManagement;
	}

	@GetMapping("/incoming_orders")
	@PreAuthorize("hasRole('BOSS')")
	public String showIncomingOrders(Model model) {
		Queue<List<OrderLine>> orders = new ArrayDeque<>();
		var paidOrders = orderManagement.findBy(OrderStatus.PAID);
		paidOrders.forEach(order -> {
			ArrayList<OrderLine> productList = new ArrayList<>();
			order.getOrderLines().forEach(orderLine -> {
				productList.add(orderLine);
			});
			orders.add(productList);
			model.addAttribute("orders", orders);
		});
		return "incomingorders";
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

		// model.addAttribute("ordersCompleted",
		// orderManagement.findBy(OrderStatus.PAID));
		model.addAttribute("test", customers);
		return "orderhistory";
	}
}

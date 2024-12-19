package kickstart.ovens;


import jakarta.servlet.http.HttpServletRequest;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import kickstart.order.OrderLineEntity;
import kickstart.order.OrderService;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


//To-Do: nur Mitarbeiter / BOSS darf die seite sehen

@Controller
public class OvenController {
	private final OvenManager ovenManager;
	private final OrderManagement<Order> orderManagement;
	private final Catalog catalog;
	private final OrderService orderService;
	private final CustomerManagement customerManagement;


	@Autowired
	public OvenController(OvenManager ovenManager, OrderManagement<Order> orderManagement, Catalog catalog, OrderService orderService, CustomerManagement customerManagement) {
		this.ovenManager = ovenManager;
		this.orderManagement = orderManagement;
		this.catalog = catalog;
		this.orderService = orderService;
		this.customerManagement = customerManagement;
	}

	@GetMapping("/ovens")
	@PreAuthorize("hasAnyRole('BOSS', 'STAFF')")
	public String ovens(Model model) {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if(location == null) {
			return "redirect:/";
		}
		model.addAttribute("ovens", ovenManager.getOvens(location.toString()));
		return "ovens";
	}

	@PostMapping("/ovens/occupy")
	public String occupyOven(@RequestParam("id") int id) {
		OrderLineEntity orderLine = orderService.getNextPizza();
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if(location == null) {
			return "redirect:/";
		}
		if(ovenManager.isOvenAvailable(location.toString(), id) && orderLine != null){
			ovenManager.occupyOven(location.toString(), id, orderLine);
			orderService.updateIncomingOrders(orderLine);
			ovenManager.isOvenAvailable(location.toString());
		}
		return "redirect:/ovens";
	}

	@PostMapping("/ovens/process")
	public String bakeNextPizza(HttpServletRequest request) {
		String pizzaId = (String) request.getAttribute("pizzaId");
		OrderLineEntity orderLine = orderService.findOrderLine(pizzaId);
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if(location == null) {
			return "redirect:/";
		}
		if(ovenManager.isOvenAvailable(location.toString()) && orderLine != null){
			ovenManager.occupyOven(location.toString(), orderLine);
			orderService.updateIncomingOrders(orderLine);
			ovenManager.checkOverload(location.toString());
		}
		return "redirect:/incoming_orders";
	}

	@PostMapping("/ovens/free")
	public String freeOven(@RequestParam("id") int id) {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if(location == null) {
			return "redirect:/";
		}
		OrderLineEntity orderLine = ovenManager.freeOven(location.toString(), id);
		orderService.addToReadyOrderLines(orderLine);
		return "redirect:/ovens";
	}

	// auto update timers
	@Scheduled(fixedRate = 1000)
	public void updateOvensTime() {
		ovenManager.updateOvenTimers();
	}
}

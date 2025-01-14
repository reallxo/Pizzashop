package kickstart.ovens;

import jakarta.servlet.http.HttpServletRequest;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import kickstart.order.OrderLineEntity;
import kickstart.order.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//To-Do: nur Mitarbeiter / BOSS darf die seite sehen

@Controller
public class OvenController {
	private final OvenManager ovenManager;
	private final OrderService orderService;
	private final CustomerManagement customerManagement;

	@Autowired
	public OvenController(OvenManager ovenManager, OrderService orderService, CustomerManagement customerManagement) {
		this.ovenManager = ovenManager;
		this.orderService = orderService;
		this.customerManagement = customerManagement;
	}

	@GetMapping("/ovens")
	@PreAuthorize("hasAnyRole('BOSS', 'STAFF')")
	public String ovens(Model model, RedirectAttributes redirectAttrs) {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:ovens");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:/";
		}
		model.addAttribute("ovens", ovenManager.getOvens(location.toString()));
		return "ovens";
	}

	@PostMapping("/ovens/occupy")
	public String occupyOven(@RequestParam("id") int id, RedirectAttributes redirectAttrs) {
		OrderLineEntity orderLine = orderService.getNextPizza();
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:ovens");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:/";
		}
		if (ovenManager.isOvenAvailable(location.toString(), id) && orderLine != null) {
			ovenManager.occupyOven(location.toString(), id, orderLine);
			orderService.updateIncomingOrders(orderLine);
			ovenManager.isOvenAvailable(location.toString());
		}
		return "redirect:/ovens";
	}

	@PostMapping("/ovens/process")
	public String bakeNextPizza(HttpServletRequest request, RedirectAttributes redirectAttrs) {
		String pizzaId = (String) request.getAttribute("pizzaId");
		OrderLineEntity orderLine = orderService.findOrderLine(pizzaId);
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:ovens");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:/";
		}
		if (ovenManager.isOvenAvailable(location.toString()) && orderLine != null) {
			ovenManager.occupyOven(location.toString(), orderLine);
			orderService.updateIncomingOrders(orderLine);
			ovenManager.checkOverload(location.toString());
		}
		return "redirect:/incoming_orders";
	}

	@PostMapping("/ovens/free")
	public String freeOven(@RequestParam("id") int id, RedirectAttributes redirectAttrs) {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:ovens");
			redirectAttrs.addAttribute("selectLocation", true);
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

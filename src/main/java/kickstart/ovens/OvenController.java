package kickstart.ovens;


import kickstart.order.OrderService;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Queue;


//To-Do: nur Mitarbeiter / BOSS darf die seite sehen

@Controller
public class OvenController {
	private final OvenManager ovenManager;
	private final OrderManagement<Order> orderManagement;
	private final Catalog catalog;
	private final OrderService orderService;

	@Autowired
	public OvenController(OvenManager ovenManager, OrderManagement<Order> orderManagement, Catalog catalog, OrderService orderService) {
		this.ovenManager = ovenManager;
		this.orderManagement = orderManagement;
		this.catalog = catalog;
		this.orderService = orderService;
	}

	@GetMapping("/ovens")
	public String ovens(Model model) {
		model.addAttribute("ovens", ovenManager.getOvens().values());
		return "ovens";
	}

	@PostMapping("/ovens/occupy")
	public String occupyOven(@RequestParam("id") int id) {
		if(ovenManager.occupyOven(id) && orderService.isNextPizza()){
			orderService.bakeNextPizza();
		}
		return "redirect:/ovens";
	}

	@PostMapping("/ovens/free")
	public String freeOven(@RequestParam("id") int id) {
		ovenManager.freeOven(id);
		return "redirect:/ovens";
	}

	// auto update timers
	@Scheduled(fixedRate = 1000)
	public void updateOvensTime() {
		ovenManager.updateOvenTimers();
	}
}

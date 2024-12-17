package kickstart.management;

import kickstart.customer.Customer;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;
import java.util.UUID;

import kickstart.order.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import kickstart.customer.CustomerManagement;
import kickstart.customer.Customer.CustomerIdentifier;
import org.springframework.ui.Model;
import kickstart.ovens.OvenManager;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ManagementController {
	private CustomerManagement customerManagement;
	private OvenManager ovenManager;
	private OrderService orderService;


	@Autowired
	public ManagementController(CustomerManagement customerManagement, OvenManager ovenManager, OrderService orderService) {
		this.customerManagement = customerManagement;
		this.ovenManager = ovenManager;
		this.orderService = orderService;
	}

	@PreAuthorize("hasAnyRole('BOSS', 'STAFF')")
	@GetMapping("/management")
	public String management(Model model) {
		// Aktuelle Kalenderwoche berechnen
		LocalDate today = LocalDate.now();
		int currentWeek = today.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());

		// Umsatz der letzten Woche berechnen
		model.addAttribute("customers", customerManagement.findAll());
		model.addAttribute("ovens", ovenManager.getOvens());
		model.addAttribute("currentWeek", currentWeek);
		model.addAttribute("revenueLastWeek", orderService.getRevenueLastWeek());
		model.addAttribute("revenueThisWeek", orderService.getRevenueThisWeek());
		return "management";
	}

	@PostMapping("/management/promote")
	String promote(Model model, @RequestParam("id") String id) {

		CustomerIdentifier _id = customerManagement.findAll().filter(customer -> customer.getId().toString().equals(id))
				.iterator().next().getId();

		customerManagement.promoteToStaff(_id);

		return "redirect:/management";
	}

	@PostMapping("/management/demote")
	String demote(Model model, @RequestParam("id") String id) {

		CustomerIdentifier _id = customerManagement.findAll().filter(customer -> customer.getId().toString().equals(id))
				.iterator().next().getId();

		customerManagement.demoteToCustomer(_id);

		return "redirect:/management";
	}

	@PostMapping("/management/deleteUser")
	String deleteAccount(Model model, @RequestParam("id") String id) {
		CustomerIdentifier _id = customerManagement.findAll().filter(customer -> customer.getId().toString().equals(id))
			.iterator().next().getId();
		customerManagement.deleteUser(_id);
		return "redirect:/management";
	}

	@PostMapping("/management/addOven")
	public String addOven() {
		ovenManager.addOven();
		return "redirect:/management";
	}

	@PostMapping("/management/removeOven")
	public String removeOven() {
		ovenManager.removeOven();
		return "redirect:/management";
	}

}

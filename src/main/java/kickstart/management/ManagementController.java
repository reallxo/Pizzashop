package kickstart.management;

import kickstart.customer.Customer;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

import kickstart.order.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import kickstart.customer.CustomerManagement;
import kickstart.customer.Customer.CustomerIdentifier;
import org.springframework.ui.Model;
import kickstart.ovens.OvenManager;

@Controller
public class ManagementController {
	private CustomerManagement customerManagement;
	private OvenManager ovenManager;
	private OrderService orderService;

	@Autowired
	public ManagementController(CustomerManagement customerManagement, OvenManager ovenManager,
			OrderService orderService) {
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

		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			return "redirect:/";
		}
		// Umsatz der letzten Woche berechnen
		model.addAttribute("customers", customerManagement.findAll());
		model.addAttribute("ovens", ovenManager.getOvens(location.toString()));
		model.addAttribute("currentWeek", currentWeek);
		model.addAttribute("revenueLastWeek", orderService.getRevenueLastWeek(location));
		model.addAttribute("revenueThisWeek", orderService.getRevenueThisWeek(location));
		model.addAttribute("overloadCount", ovenManager.getOverloadCount(location.toString()));
		return "management";
	}

	@PreAuthorize("hasAnyRole('BOSS', 'STAFF')")
	@GetMapping("/management/sorted")
	public String sortOverview(@RequestParam(defaultValue = "name") String sortBy, Model model) {

		// Aktuelle Kalenderwoche berechnen
		LocalDate today = LocalDate.now();
		int currentWeek = today.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());

		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			return "redirect:/";
		}

		List<Customer> customers = customerManagement.getAllCustomersSortedBy(sortBy);
		model.addAttribute("customers", customers);
		model.addAttribute("sortBy", sortBy);

		model.addAttribute("ovens", ovenManager.getOvens(location.toString()));
		model.addAttribute("currentWeek", currentWeek);
		model.addAttribute("revenueLastWeek", orderService.getRevenueLastWeek(location));
		model.addAttribute("revenueThisWeek", orderService.getRevenueThisWeek(location));
		model.addAttribute("overloadCount", ovenManager.getOverloadCount(location.toString()));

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
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			return "redirect:/";
		}
		ovenManager.addOven(location.toString());
		return "redirect:/management";
	}

	@PostMapping("/management/removeOven")
	public String removeOven() {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			return "redirect:/";
		}
		ovenManager.removeOven(location.toString());
		return "redirect:/management";
	}

}

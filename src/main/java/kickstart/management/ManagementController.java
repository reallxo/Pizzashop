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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
	public String management(@RequestParam(defaultValue = "name") String sortBy,
			@RequestParam(defaultValue = "none") String filterType, Model model, RedirectAttributes redirectAttrs) {
		// Aktuelle Kalenderwoche berechnen
		LocalDate today = LocalDate.now();
		int currentWeek = today.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());

		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:management");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:/";
		}

		List<Customer> customers_sorted = customerManagement.getAllCustomersSortedBy(sortBy);
		List<Customer> customers_filtered_sorted = customerManagement.filterCustomers(filterType, customers_sorted);

		System.out.println("filtertyp im controller: " + filterType);

		model.addAttribute("customers", customers_filtered_sorted);
		model.addAttribute("sortBy", sortBy);
		model.addAttribute("filterType", filterType);

		model.addAttribute("ovens", ovenManager.getOvens(location.toString()));
		model.addAttribute("currentWeek", currentWeek);
		model.addAttribute("revenueLastWeek", orderService.getRevenueLastWeek(location));
		model.addAttribute("revenueThisWeek", orderService.getRevenueThisWeek(location));
		model.addAttribute("overloadCount", ovenManager.getOverloadCount(location.toString()));
		return "redirect:/management?sortBy=" + sortBy + "&filterType=" + filterType;
	}

	@PostMapping("/management/promote")
	String promote(Model model, @RequestParam("id") String id, @RequestParam(defaultValue = "name") String sortBy,
			@RequestParam(defaultValue = "none") String filterType) {

		CustomerIdentifier _id = customerManagement.findAll().filter(customer -> customer.getId().toString().equals(id))
				.iterator().next().getId();

		customerManagement.promoteToStaff(_id);

		return "redirect:/management?sortBy=" + sortBy + "&filterType=" + filterType;

	}

	@PostMapping("/management/demote")
	String demote(Model model, @RequestParam("id") String id, @RequestParam(defaultValue = "name") String sortBy,
			@RequestParam(defaultValue = "none") String filterType) {

		CustomerIdentifier _id = customerManagement.findAll().filter(customer -> customer.getId().toString().equals(id))
				.iterator().next().getId();

		customerManagement.demoteToCustomer(_id);

		return "redirect:/management?sortBy=" + sortBy + "&filterType=" + filterType;

	}

	@PostMapping("/management/deleteUser")
	String deleteAccount(Model model, @RequestParam("id") String id,
			@RequestParam(defaultValue = "name") String sortBy,
			@RequestParam(defaultValue = "none") String filterType) {
		CustomerIdentifier _id = customerManagement.findAll().filter(customer -> customer.getId().toString().equals(id))
				.iterator().next().getId();
		customerManagement.deleteUser(_id);
		return "redirect:/management?sortBy=" + sortBy + "&filterType=" + filterType;

	}

	@PostMapping("/management/addOven")
	public String addOven(@RequestParam(defaultValue = "name") String sortBy,
			@RequestParam(defaultValue = "none") String filterType, RedirectAttributes redirectAttrs) {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:management");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:";
		}
		ovenManager.addOven(location.toString());
		return "redirect:/management?sortBy=" + sortBy + "&filterType=" + filterType;
	}

	@PostMapping("/management/removeOven")
	public String removeOven(@RequestParam(defaultValue = "name") String sortBy,
			@RequestParam(defaultValue = "none") String filterType, RedirectAttributes redirectAttrs) {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:management");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:/";
		}
		ovenManager.removeOven(location.toString());
		return "redirect:/management?sortBy=" + sortBy + "&filterType=" + filterType;

	}

}

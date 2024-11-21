package kickstart.customer;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
class CustomerController {

	private final CustomerManagement customerManagement;

	CustomerController(CustomerManagement customerManagement) {
		Assert.notNull(customerManagement, "CustomerManagement must not be null!");
		this.customerManagement = customerManagement;
	}

	@GetMapping("/register")
	String register(Model model, RegistrationForm form) {
		return "register";
	}

	@PostMapping("/register")
	String registerNew(@Valid RegistrationForm form, Errors result) {

		if (result.hasErrors()) {
			return "register";
		}

		// check if username is alrdy existing
		if (customerManagement.usernameExists(form.getName())) {
			result.rejectValue("name", null, "Name not available");
			return "register";
		}

		// check if password matches confirm password
		if (!form.getPassword().equals(form.getConfirm_password())) {
			result.rejectValue("confirm_password", "registration.password.mismatch", "Passwords aren't mat");
			return "register";
		}

		customerManagement.createCustomer(form);
		return "redirect:/";
	}

	@GetMapping("/account")
	@PreAuthorize("hasRole('BOSS') || hasRole('CUSTOMER')")
	String toAccount(Model model) {

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String name = auth.getName();
		// find the user matching the name for address & phone
		String address = customerManagement.findAll()
				.filter(customer -> customer.getUserAccount().getUsername().equals(name)).iterator().next()
				.getAddress();
		String phone = customerManagement.findAll()
				.filter(customer -> customer.getUserAccount().getUsername().equals(name)).iterator().next()
				.getPhone();

		model.addAttribute("customer_name", name);
		model.addAttribute("customer_address", address);
		model.addAttribute("customer_phone", phone);

		return "account";
	}

	/*
	 * @GetMapping("/customers")
	 * 
	 * @PreAuthorize("hasRole('BOSS')")
	 * String customers(Model model) {
	 * model.addAttribute("customerList", customerManagement.findAll());
	 * return "customers";
	 * }
	 */
}

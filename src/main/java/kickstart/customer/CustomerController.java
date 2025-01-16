package kickstart.customer;

import jakarta.validation.Valid;
import kickstart.order.OrderEntity;
import kickstart.order.OrderEntity.SetWithTimestamp;
import kickstart.customer.Customer.CustomerIdentifier;
import kickstart.order.OrderService;

import java.util.ArrayList;
import java.util.List;

import kickstart.order.OrderStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Responsible for user interaction with the web application.
 * 
 * <h4>Key Responsibilities:</h4>
 * <ul>
 * <li>Processing customer registration requests & role checks.</li>
 * <li>Validating and sanitizing input data.</li>
 * <li>Returning error messages responses to the user.</li>
 * </ul>
 */
@Controller
public class CustomerController {

	private final CustomerManagement customerManagement;
	private final OrderService orderService;

	/**
	 * Creates a new instance of {@link CustomerController} with the specified
	 * {@link CustomerManagement}
	 * 
	 * @param customerManagement must not be null.
	 */
	CustomerController(CustomerManagement customerManagement, OrderService orderService) {
		Assert.notNull(customerManagement, "CustomerManagement must not be null!");
		Assert.notNull(orderService, "OrderService must not be null!");

		this.customerManagement = customerManagement;
		this.orderService = orderService;
	}

	@GetMapping("/register")
	public String register(Model model, RegistrationForm form) {
		return "register";
	}

	/**
	 * Validates the matching password of the {@link RegistrationForm} and if its
	 * mail address doesn't already exists.
	 * 
	 * If both tests pass, the {@link CustomerManagement} registers the new
	 * Customer.
	 */
	@PostMapping("/register")
	public String registerNew(@Valid RegistrationForm form, Errors result) {

		if (result.hasErrors()) {
			return "register";
		}

		// check if mail is alrdy existing
		if (customerManagement.userExists(form.getMail())) {
			result.rejectValue("mail", "registration.mail.used", "Mail not available");
			return "register";
		}

		// check if password matches confirm password
		if (!form.getPassword().equals(form.getConfirm_password())) {
			result.rejectValue("confirm_password", "registration.password.mismatch", "Passwords aren't matching");
			return "register";
		}

		customerManagement.createCustomer(form);
		return "redirect:/";
	}

	/**
	 * Redirects user to "My Account" view that displays personal information (first
	 * name, last name, mail, address, phone, open borrowed sets of cutlery) of the
	 * user.
	 */
	@GetMapping("/account")
	@PreAuthorize("hasAnyRole('BOSS', 'STAFF', 'CUSTOMER')")
	public String toAccount(Model model) {
		Customer customer = customerManagement.getCurrentSession().getCustomer();

		// Account wurde gelöscht
		if (customer == null) {
			return "redirect:logout";
		}

		List<SetWithTimestamp> setWithTimestamps = new ArrayList<>();
		orderService.getCompletedOrders().forEach(order -> {
			if (order.getUserAccountIdentifier().equals(customer.getUserAccount().getId())) {
				if (order.getBorrowedSet() != null) {
					setWithTimestamps.add(order.getBorrowedSet());
				}
			}
		});
		boolean order = false;

		var x = customer.getUserAccount().getId().toString();
		OrderEntity lastMatchingOrder = null;

		for (OrderEntity curOrder : orderService.getOrders()) {
			String userId;
			try {
				userId = curOrder.getUserAccountIdentifier().toString();
			} catch (NullPointerException e) {
				continue;
			}
			if (userId.equals(x)) {
				lastMatchingOrder = curOrder;
			}
		}

		if (lastMatchingOrder == null) {

			for (OrderEntity curOrder : orderService.getCompletedOrders()) {
				String userId;
				try {
					userId = curOrder.getUserAccountIdentifier().toString();
				} catch (NullPointerException e) {
					continue;
				}
				if (userId.equals(x)) {
					lastMatchingOrder = curOrder;
				}
			}
		}

		order = lastMatchingOrder != null && !lastMatchingOrder.getCurrentOrderStatus().equals(OrderStatus.CANCELLED);


		model.addAttribute("order", order);
		model.addAttribute("customer_firstname", customer.getUserAccount().getFirstname());
		model.addAttribute("customer_lastname", customer.getUserAccount().getLastname());
		model.addAttribute("customer_mail", customer.getUserAccount().getUsername());
		model.addAttribute("customer_address", customer.getAddress());
		model.addAttribute("customer_phone", customer.getPhone());
		model.addAttribute("customer_useraccount", customer.getUserAccount());

		// nicht löschen pls
		model.addAttribute("setWithTimestamps", setWithTimestamps);

		return "account";
	}

	/**
	 * Deletes the user's account and redirects the user to /logout
	 */
	@GetMapping("/delete_account")
	@PreAuthorize("hasAnyRole('STAFF', 'CUSTOMER')")
	public String deleteAccount(Model model) {
		CustomerIdentifier customerID = customerManagement.getCurrentSession().getCustomer().getId();
		customerManagement.deleteUser(customerID);
		return "redirect:/logout";
	}
}

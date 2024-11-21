package kickstart.customer;

import java.util.List;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.UserAccountManagement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import kickstart.customer.Customer.CustomerIdentifier;

@Component
@Order(10)
class CustomerDataInitializer implements DataInitializer {

	private static final Logger LOG = LoggerFactory.getLogger(CustomerDataInitializer.class);

	private final UserAccountManagement userAccountManagement;
	private final CustomerManagement customerManagement;

	CustomerDataInitializer(UserAccountManagement userAccountManagement, CustomerManagement customerManagement) {

		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(customerManagement, "CustomerRepository must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.customerManagement = customerManagement;
	}

	@Override
	public void initialize() {

		// if (userAccountManagement.findByUsername("boss").isPresent()) {
		// return;
		// }

		LOG.info("Creating default users and customers.");

		// userAccountManagement.create("boss", UnencryptedPassword.of("123"),
		// Role.of("BOSS"));

		var password = "123";

		List.of(
				new RegistrationForm("max", "01729190123", "Max-Mustermann-Straße 84", password, password),
				new RegistrationForm("tim", "01927452991", "Tim-Test-Straße 23", password, password))
				// new RegistrationForm("boss", "0172-BOSS", "Bossmann-Straße 69", password,
				// password))
				.forEach(customerManagement::createCustomer);

		// userAccountManagement.findByUsername("boss").ifPresent(customer -> {
		// customer.add(customerManagement.BOSS_ROLE);
		// });

		// Boss erstellen
		customerManagement
				.createBoss(new RegistrationForm("boss", "0172-BOSS", "Bossmann-Straße 69", password, password));

		customerManagement
				.createStaff(new RegistrationForm("staff", "0172-STAFF", "Staff-Straße 69", password, password));

		// promote test
		CustomerIdentifier id;
		id = customerManagement.findAll()
				.filter(customer -> customer.getUserAccount().getUsername().equals("max"))
				.iterator().next().getId();
		customerManagement.promoteToStaff(id);

		if (customerManagement.findAll()
				.filter(customer -> customer.getUserAccount().getUsername().equals("max"))
				.iterator().next().getUserAccount().hasRole(customerManagement.STAFF_ROLE)) {
		}

		// customerManagement.promoteToStaff(id);

		// System.out.println(
		// customerManagement.findAll().filter(customer ->
		// customer.getUserAccount().getUsername().equals("boss"))
		// .iterator().next().getUserAccount().getRoles());
	}
}
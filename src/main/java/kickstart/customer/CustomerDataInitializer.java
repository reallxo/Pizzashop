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

	private final CustomerManagement customerManagement;

	CustomerDataInitializer(UserAccountManagement userAccountManagement, CustomerManagement customerManagement) {

		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(customerManagement, "CustomerRepository must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.customerManagement = customerManagement;
	}

	@Override
	public void initialize() {

		LOG.info("Creating default users and customers.");

		var password = "123";

		List.of(
				new RegistrationForm("max", "01729190123", "Max-Mustermann-Straße 84", password, password),
				new RegistrationForm("tim", "01927452991", "Tim-Test-Straße 23", password, password))
				.forEach(customerManagement::createCustomer);

		// Boss erstellen
		customerManagement
				.createBoss(new RegistrationForm("boss", "0172-BOSS", "Bossmann-Straße 69", password, password));
		// Staff erstellen
		customerManagement
				.createStaff(new RegistrationForm("staff", "0172-STAFF", "Staff-Straße 69", password, password));

		// delete test
		CustomerIdentifier id;
		id = customerManagement.findAll()
				.filter(customer -> customer.getUserAccount().getUsername().equals("tim"))
				.iterator().next().getId();
		customerManagement.deleteUser(id);
	}
}
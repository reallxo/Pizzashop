package kickstart.customer;

import java.util.List;

import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

/**
 * Responsible for providing test data for the web application by initializing a
 * few accounts.
 */
@Component
@Order(10)
class CustomerDataInitializer implements DataInitializer {

	private static final Logger LOG = LoggerFactory.getLogger(CustomerDataInitializer.class);

	private final CustomerManagement customerManagement;

	/**
	 * instantiates the {@link CustomerDataInitializer}
	 * 
	 * @param customerManagement must not be null.
	 */
	CustomerDataInitializer(CustomerManagement customerManagement) {
		Assert.notNull(customerManagement, "CustomerRepository must not be null!");

		this.customerManagement = customerManagement;
	}

	@Override
	public void initialize() {

		LOG.info("Creating default users and customers.");

		var password = "123";

		List.of(
				new RegistrationForm("Max", "Mustermann", "max@gmail.com", "01729190123", "Max-Mustermann-Straße 84",
						password,
						password),
				new RegistrationForm("Tim", "Testo", "tim@gmail.com", "01927452991", "Tim-Test-Straße 23", password,
						password))
				.forEach(customerManagement::createCustomer);

		// Boss erstellen
		customerManagement
				.createBoss(
						new RegistrationForm("Rainer", "Winkler", "boss@gmail.com", "0172-BOSS", "Bossmann-Straße 169",
								password, password));
		// Staff erstellen
		customerManagement
				.createStaff(
						new RegistrationForm("Mario", "Sack", "staff@gmail.com", "0172-STAFF", "Staff-Straße 169",
								password, password));
	}
}
package kickstart.customer;

import kickstart.customer.Customer.CustomerIdentifier;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

/**
 * Repository interface for managing {@link Customer} entities.
 * The {@link CustomerRepository} provides CRUD operations and additional query
 * methods for interacting with the {@link Customer} data in the database.
 */
public interface CustomerRepository extends CrudRepository<Customer, CustomerIdentifier> {

	/**
	 * Retrieves all {@link Customer} entities as a
	 * {@link org.springframework.data.util.Streamable}.
	 */
	@Override
	Streamable<Customer> findAll();
}

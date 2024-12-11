package kickstart.customer;

// Salespoint
import com.mysema.commons.lang.Assert;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.jmolecules.ddd.types.Identifier;

// Jakarta
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

import java.io.Serializable;
import java.util.UUID;

/**
 * This class describes a customer within the web application.
 * This class encapsulates the essential information about a customer, including
 * personal details such as first name, last name, email, address & phone.
 */
@Entity
public class Customer extends AbstractAggregateRoot<Customer.CustomerIdentifier> {

	@EmbeddedId
	private CustomerIdentifier id = new CustomerIdentifier();

	@OneToOne
	private UserAccount userAccount;

	// Customer Attributes to register
	private String address, phone;

	// Chosen location, is null by default
	private Location location = null;

	@SuppressWarnings("unused")
	Customer() {
	}

	/**
	 * Used to create an instance of {@link Customer}
	 * 
	 * @param userAccount must not be null.
	 * @param address     must not be null.
	 * @param phone       must not be null.
	 */
	public Customer(UserAccount userAccount, String address, String phone) {
		Assert.notNull(userAccount, "userAccount must not be null");
		Assert.notNull(address, "address must not be null");
		Assert.notNull(phone, "phone must not be null");

		this.userAccount = userAccount;
		this.address = address;
		this.phone = phone;
	}

	/**
	 * Returns the ID of this {@link Customer}.
	 */
	@Override
	public CustomerIdentifier getId() {
		return id;
	}

	/**
	 * Sets the ID of this {@link Customer}.
	 * 
	 * @param id must not be null.
	 */
	public void setId(CustomerIdentifier id) {
		Assert.notNull(id, "ID must not be null!");
		this.id = id;
	}

	/**
	 * Returns the address of this {@link Customer}.
	 */
	public String getAddress() {
		return address;
	}

	/**
	 * Sets the address of this {@link Customer}.
	 * 
	 * @param address must not be null.
	 */
	public void setAddress(String address) {
		Assert.notNull(address, "Address must not be null!");
		this.address = address;
	}

	/**
	 * Returns the phone of this {@link Customer}.
	 */
	public String getPhone() {
		return phone;
	}

	/**
	 * Sets the phone of this {@link Customer}.
	 * 
	 * @param phone must not be null.
	 */
	public void setPhone(String phone) {
		Assert.notNull(phone, "Phone must not be null!");
		this.phone = phone;
	}

	/**
	 *
	 * return String of highest role
	 */
	public String getHighestRole() {
		if (isBoss()) {
			return "BOSS";
		}
		if (isStaff() && !isBoss()) {
			return "STAFF";
		} else {
			return "CUSTOMER";
		}
	}

	/**
	 *
	 * returns TRUE if user is STAFF
	 */
	public boolean isStaff() {
		return getUserAccount().hasRole(Role.of("STAFF"));
	}

	/**
	 *
	 * returns TRUE if user is BOSS
	 */
	public boolean isBoss() {
		return getUserAccount().hasRole(Role.of("BOSS"));
	}

	/**
	 * Returns the userAccount of this {@link Customer}.
	 */

	public boolean isOnlyCustomer() {
		return getUserAccount().hasRole(Role.of("CUSTOMER")) && getUserAccount().getRoles().stream().count() == 1;
	}

	public UserAccount getUserAccount() {
		return userAccount;
	}

	/**
	 * Returns the chosen location of this {@link Customer}.
	 * Might be null!
	 */
	public Location getLocation() {
		return location;
	}

	/**
	 * Sets the chosen location of this {@link Customer}.
	 * Can be null, if no location has been selected by
	 * the user.
	 * 
	 * @param location
	 */
	public void setLocation(Location location) {
		this.location = location;
	}

	/**
	 * An enum representing the chosen {@link Location} (Filiale)
	 * of a {@link Customer}.
	 */
	public enum Location {
		NEUTSTADT,
		ALTSTADT,
		SUEDVORSTADT;

		/**
		 * Get this {@link Location} as an {@link String}.
		 */
		@Override
		public String toString() {
			switch (this) {
				case NEUTSTADT:
					return "Neustadt";
				case ALTSTADT:
					return "Altstadt";
				case SUEDVORSTADT:
					return "Suedvorstadt";
			}
			return null; // This should never happen
		}

		/**
		 * Generate an {@link Location}-Object from an
		 * {@link String}.
		 * 
		 * @param name must not be null or otherwise
		 *             invalid!
		 */
		public static Location of(String name) {
			if (!name.equals("Neustadt") & !name.equals("Altstadt") & !name.equals("Suedvorstadt")) {
				throw new IllegalArgumentException("Name must either be Neustadt, Altstadt or Suedvorstadt");
			}

			switch (name) {
				case "Neustadt":
					return NEUTSTADT;
				case "Altstadt":
					return ALTSTADT;
				case "Suedvorstadt":
					return SUEDVORSTADT;
			}
			return null; // This should never happen
		}
	}

	/**
	 * A unique identifier for a {@link Customer}.
	 */
	@Embeddable
	public static final class CustomerIdentifier implements Identifier, Serializable {

		private static final long serialVersionUID = 1L;
		private final UUID id;

		CustomerIdentifier() {
			this(UUID.randomUUID());
		}

		CustomerIdentifier(UUID id) {
			this.id = id;
		}

		@Override
		public int hashCode() {
			final int prime = 37;
			int result = 1;
			result = prime * result + (id == null ? 0 : id.hashCode());
			return result;
		}

		@Override
		public boolean equals(Object obj) {

			if (obj == this)
				return true;

			if (!(obj instanceof CustomerIdentifier that))
				return false;

			return this.id.equals(that.id);
		}

	}
}

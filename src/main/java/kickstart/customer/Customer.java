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

	private int roleRank;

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

		switch (getHighestRole()) {
			case "BOSS":
				roleRank = 3;
				break;
			case "STAFF":
				roleRank = 2;
				break;
			case "CUSTOMER":
				roleRank = 1;
			default:
				roleRank = 1;
				break;
		}

	}

	/**
	 * Returns the ID of this {@link Customer}.
	 */
	@Override
	public CustomerIdentifier getId() {
		return id;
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

	public int getRoleRank() {
		return roleRank;
	}

	public void setRoleRank(int num) {
		this.roleRank = num;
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
		if (userAccount.hasRole(Role.of("BOSS")))
			return "BOSS";
		if (userAccount.hasRole(Role.of("STAFF")))
			return "STAFF";
		return "CUSTOMER";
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
			if (this == NEUTSTADT) {
				return "Neustadt";
			} else if (this == ALTSTADT) {
				return "Altstadt";
			} else {
				return "Suedvorstadt";
			}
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
				throw new IllegalArgumentException("Name must either be Neustadt, Altstadt or Suedvorstadt!");
			}

			if (name.equals("Neustadt")) {
				return NEUTSTADT;
			} else if (name.equals("Altstadt")) {
				return ALTSTADT;
			} else {
				return SUEDVORSTADT;
			}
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

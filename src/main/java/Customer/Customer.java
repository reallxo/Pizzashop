package Customer;

// Salespoint
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.UserAccount;
import org.jmolecules.ddd.types.Identifier;

// Jakarta
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

import java.io.Serializable;
import java.util.UUID;

import Customer.Customer.CustomerIdentifier;

@Entity
public class Customer extends AbstractAggregateRoot<CustomerIdentifier> {

	private @EmbeddedId CustomerIdentifier id = new CustomerIdentifier();

	private String address, phone;

	@OneToOne
	private UserAccount userAccount;

	// To-Do: Fix Constructor
	@SuppressWarnings("unused")
	private Customer() {}

	public Customer(UserAccount userAccount, String address, String phone) {
		this.userAccount = userAccount;
		this.address = address;
		this.phone = phone;
	}

	@Override
	public CustomerIdentifier getId(){
		return id;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public UserAccount getUserAccount() {
		return userAccount;
	}

	@Embeddable
	public static final class CustomerIdentifier implements Identifier, Serializable {

		private static final long serialVersionUID = 7740660930809051850L;
		private final UUID identifier;

		// To-Do: Fix Constructor
		private CustomerIdentifier() {
			this(UUID.randomUUID());
		}

		CustomerIdentifier(UUID identifier) {
			this.identifier = identifier;
		}

		@Override
		public int hashCode() {

			final int prime = 31;
			int result = 1;

			result = prime * result + (identifier == null ? 0 : identifier.hashCode());

			return result;
		}

		@Override
		public boolean equals(Object obj) {

			if (obj == this) {
				return true;
			}

			if (!(obj instanceof CustomerIdentifier that)) {
				return false;
			}

			return this.identifier.equals(that.identifier);
		}
	}
}

package kickstart.Customer;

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

@Entity
public class Customer extends AbstractAggregateRoot<Customer.CustomerIdentifier> {
	
	@EmbeddedId
	private  CustomerIdentifier id = new CustomerIdentifier();

	@OneToOne
	private UserAccount userAccount;

	// Customer Attributes to register
	private String address, phone;

	// To-Do: Fix Constructor
	// REVISIT -> @SuppressWarnings("unused")
	protected Customer() {}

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
		private final UUID id;

		// To-Do: Fix Constructor
		// REVISIT -> WAS PRIVATE BEFORE
		protected CustomerIdentifier() {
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

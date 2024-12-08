package kickstart.customer;

import com.mysema.commons.lang.Assert;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.validation.Errors;

/**
 * Represents the form data submitted by a user during registration.
 * The {@link RegistrationForm} class encapsulates the user-provided information needed to create a new account in the application.
 * It includes fields such as first name, last name, phone, address, password & email address.
 */
public class RegistrationForm {

    @NotBlank
    @Pattern(regexp = "^[^\\s].*$", message = "{registration.name.invalid}")
    private final String name;

	@NotBlank
	@Pattern(regexp = "^[^\\s].*$", message = "{registration.name.invalid}")
	private final String lastName;

    @NotBlank
    @Size(min = 6, message = "{registration.password.size}")
    @Pattern(regexp = ".*[A-Z].*", message = "{registration.password.uppercase}")
    @Pattern(regexp = ".*[a-z].*", message = "{registration.password.lowercase}")
    @Pattern(regexp = ".*\\d.*", message = "{registration.password.digit}")
    private final String password;

    private final @NotEmpty String confirm_password;

    @NotBlank
    @Pattern(regexp = "^[0-9]{10,15}$", message = "{registration.phone.invalid}")
    private final String phone;

    @NotBlank
    private final String address;

	/**
	 * Used to create an instance of {@link RegistrationForm}
	 * @param name must not be null.
	 * @param lastName must not be null.
	 * @param phone must not be null.
	 * @param address must not be null.
	 * @param password must not be null.
	 * @param confirm_password must not be null.
	 */
    public RegistrationForm(String name, String lastName, String phone, String address, String password, String confirm_password) {
		Assert.notNull(name, "name must not be null");
		Assert.notNull(lastName, "lastName must not be null");
		Assert.notNull(phone, "phone must not be null");
		Assert.notNull(address, "address must not be null");
		Assert.notNull(password, "password must not be null");
		Assert.notNull(confirm_password, "confirm_password must not be null");

        this.name = name;
		this.lastName = lastName;
        this.phone = phone;
        this.address = address;
        this.password = password;
        this.confirm_password = confirm_password;
    }

	/**
	 * Returns the first name of this {@link RegistrationForm}.
	 */
    public String getName() {
        return name;
    }

	/**
	 * Returns the last name of this {@link RegistrationForm}.
	 */
	public String getLastName() {
		return lastName;
	}

	/**
	 * Returns the password of this {@link RegistrationForm}.
	 */
    public String getPassword() {
        return password;
    }

	/**
	 * Returns the confirm password of this {@link RegistrationForm}.
	 */
    public String getConfirm_password() {
        return confirm_password;
    }

	/**
	 * Returns the phone of this {@link RegistrationForm}.
	 */
    public String getPhone() {
        return phone;
    }

	/**
	 * Returns the address of this {@link RegistrationForm}.
	 */
    public String getAddress() {
        return address;
    }

}

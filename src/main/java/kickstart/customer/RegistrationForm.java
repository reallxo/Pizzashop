package kickstart.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.validation.Errors;

/*  FOR VALIDATION IN FUTURE
    import jakarta.validation.constraints.Size;
    import jakarta.validation.constraints.Pattern;
    import jakarta.validation.Valid;
 */

public class RegistrationForm {

    @NotBlank
    @Pattern(regexp = "^[^\\s].*$", message = "{registration.name.invalid}")
    private final String name;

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

    public RegistrationForm(String name, String phone, String address, String password, String confirm_password) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.password = password;
        this.confirm_password = confirm_password;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getConfirm_password() {
        return confirm_password;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public void validate(Errors errors) {

    }

}

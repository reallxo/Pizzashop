package kickstart.Customer;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.Errors;

/*  FOR VALIDATION IN FUTURE
    import jakarta.validation.constraints.Size;
    import jakarta.validation.constraints.Pattern;
    import jakarta.validation.Valid;
 */

public class RegistrationForm {

    private final @NotEmpty String name, phone, address, password, confirm_password;

    public RegistrationForm(String name, String phone, String address, String password, String confirm_password){
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.password = password;
        this.confirm_password = confirm_password;
    }

    public String getName(){
        return name;
    }

    public String getPassword(){
        return password;
    }
    public String getConfirm_password(){
        return confirm_password;
    }

    public String getPhone(){
        return phone;
    }

    public String getAddress(){
        return address;
    }

    public void validate(Errors errors){

    }
    
}

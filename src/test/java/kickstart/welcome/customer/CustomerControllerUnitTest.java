package kickstart.welcome.customer;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;

import kickstart.customer.Customer;
import kickstart.customer.CustomerController;
import kickstart.customer.CustomerManagement;
import kickstart.customer.RegistrationForm;

import org.springframework.data.util.Streamable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

class CustomerControllerUnitTest {

    @Mock
    private CustomerManagement customerManagement;

    @Mock
    private Model model;

    @Mock
    private Errors errors;

    @InjectMocks
    private CustomerController customerController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterNew_ValidInput() {
        RegistrationForm form = new RegistrationForm("test", "testy", "test@example.com", "012345678910",
                "test-street-123", "123",
                "123");

        when(errors.hasErrors()).thenReturn(false);
        when(customerManagement.userExists(form.getMail())).thenReturn(false);

        String view = customerController.registerNew(form, errors);

        assertEquals("redirect:/", view);
        verify(customerManagement).createCustomer(form);
    }

    @Test
    void testRegisterNew_EmailExists() {
        RegistrationForm form = new RegistrationForm("test", "testy", "test@example.com", "012345678910",
                "test-street-123", "123",
                "123");

        when(errors.hasErrors()).thenReturn(false);
        when(customerManagement.userExists(form.getMail())).thenReturn(true);

        String view = customerController.registerNew(form, errors);

        assertEquals("register", view);
        verify(errors).rejectValue("mail", "registration.mail.used", "Mail not available");
    }

    @Test
    void testRegisterNew_PasswordMismatch() {
        RegistrationForm form = new RegistrationForm("test", "testy", "test@example.com", "012345678910",
                "test-street-123", "123",
                "1234");

        when(errors.hasErrors()).thenReturn(false);

        String view = customerController.registerNew(form, errors);

        assertEquals("register", view);
        verify(errors).rejectValue("confirm_password", "registration.password.mismatch", "Passwords aren't matching");
    }

    @Test
    void testToAccount() {
        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        when(authentication.getName()).thenReturn("test@example.com");

        Customer mockCustomer = mock(Customer.class);
        UserAccount mockUserAccount = mock(UserAccount.class);
        when(mockUserAccount.getUsername()).thenReturn("test@example.com");
        when(mockUserAccount.getFirstname()).thenReturn("Test");
        when(mockUserAccount.getLastname()).thenReturn("Testy");
        when(mockCustomer.getUserAccount()).thenReturn(mockUserAccount);
        when(mockCustomer.getAddress()).thenReturn("Address");
        when(mockCustomer.getPhone()).thenReturn("1234567890");

        when(customerManagement.findAll()).thenReturn(Streamable.of(mockCustomer));

        String view = customerController.toAccount(model);

        assertEquals("account", view);
        verify(model).addAttribute("customer_firstname", "Test");
        verify(model).addAttribute("customer_lastname", "Testy");
        verify(model).addAttribute("customer_mail", "test@example.com");
        verify(model).addAttribute("customer_address", "Address");
        verify(model).addAttribute("customer_phone", "1234567890");
    }
}

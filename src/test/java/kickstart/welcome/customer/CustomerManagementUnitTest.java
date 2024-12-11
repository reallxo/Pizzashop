package kickstart.welcome.customer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;

import kickstart.customer.Customer;
import kickstart.customer.Customer.CustomerIdentifier;
import kickstart.customer.CustomerManagement;
import kickstart.customer.CustomerRepository;
import kickstart.customer.RegistrationForm;

import java.util.Optional;

class CustomerManagementUnitTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private UserAccountManagement userAccountManagement;

    @Mock
    private CustomerIdentifier customerIdentifier;

    @InjectMocks
    private CustomerManagement customerManagement;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateCustomer() {
        RegistrationForm form = new RegistrationForm("test", "testy", "test@example.com", "012345678910",
                "test-street-123", "123",
                "123");
        UserAccount mockAccount = mock(UserAccount.class);

        when(userAccountManagement.create(eq("test@example.com"), any(UnencryptedPassword.class),
                eq(CustomerManagement.CUSTOMER_ROLE)))
                .thenReturn(mockAccount);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Customer customer = customerManagement.createCustomer(form);

        assertNotNull(customer);
        verify(userAccountManagement).save(mockAccount);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void testCreateBoss() {
        RegistrationForm form = new RegistrationForm("Boss", "Man", "boss@example.com", "012345678910",
                "boss-street-123", "123",
                "123");
        UserAccount mockAccount = mock(UserAccount.class);

        when(userAccountManagement.create(eq("boss@example.com"), any(UnencryptedPassword.class),
                eq(CustomerManagement.CUSTOMER_ROLE), eq(CustomerManagement.BOSS_ROLE)))
                .thenReturn(mockAccount);

        customerManagement.createBoss(form);

        verify(userAccountManagement).save(mockAccount);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void testUserExists() {
        when(userAccountManagement.findByUsername("existing@example.com"))
                .thenReturn(Optional.of(mock(UserAccount.class)));
        when(userAccountManagement.findByUsername("new@example.com")).thenReturn(Optional.empty());

        assertTrue(customerManagement.userExists("existing@example.com"));
        assertFalse(customerManagement.userExists("new@example.com"));
    }

    @Test
    void testPromoteToStaff() {
        CustomerIdentifier id = customerIdentifier;
        UserAccount mockAccount = mock(UserAccount.class);
        Customer mockCustomer = new Customer(mockAccount, "Address", "Phone");

        when(customerRepository.findById(id)).thenReturn(Optional.of(mockCustomer));
        when(mockAccount.hasRole(CustomerManagement.STAFF_ROLE)).thenReturn(false);

        customerManagement.promoteToStaff(id);

        verify(mockAccount).add(CustomerManagement.STAFF_ROLE);
        verify(userAccountManagement).save(mockAccount);
    }

    @Test
    void testDemoteToCustomer() {
        CustomerIdentifier id = customerIdentifier;
        UserAccount mockAccount = mock(UserAccount.class);
        Customer mockCustomer = new Customer(mockAccount, "Address", "Phone");

        when(customerRepository.findById(id)).thenReturn(Optional.of(mockCustomer));
        when(mockAccount.hasRole(CustomerManagement.STAFF_ROLE)).thenReturn(true);

        customerManagement.demoteToCustomer(id);

        verify(mockAccount).remove(CustomerManagement.STAFF_ROLE);
        verify(userAccountManagement).save(mockAccount);
    }

    @Test
    void testDeleteUser() {
        CustomerIdentifier id = customerIdentifier;
        UserAccount mockAccount = mock(UserAccount.class);
        Customer mockCustomer = new Customer(mockAccount, "Address", "Phone");

        when(customerRepository.findById(id)).thenReturn(Optional.of(mockCustomer));

        customerManagement.deleteUser(id);

        verify(customerRepository).deleteById(id);
        verify(userAccountManagement).disable(mockAccount.getId());
        verify(userAccountManagement).delete(mockAccount);
    }

    @Test
    void testFindAll() {
        when(customerRepository.findAll()).thenReturn(Streamable.empty());

        Streamable<Customer> customers = customerManagement.findAll();

        assertNotNull(customers);
        verify(customerRepository).findAll();
    }
}

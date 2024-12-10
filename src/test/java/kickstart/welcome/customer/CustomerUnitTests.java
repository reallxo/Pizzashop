package kickstart.welcome.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;

import kickstart.customer.Customer;

/**
 * Unit tests for the {@link Customer} class.
 */
public class CustomerUnitTests {

    private Customer customer;
    private UserAccount testUserAccount;
    private String testFirstName;
    private String testLastName;
    private String testEmail;
    private String testAddress;
    private String testPhone;

    @BeforeEach
    void setup() {
        // Customer properties
        testUserAccount = mock(UserAccount.class);
        testFirstName = "testFirstName";
        testLastName = "testLastName";
        testEmail = "testmail@gmail.com";
        testAddress = "test-address-123";
        testPhone = "012345678910";

        when(testUserAccount.getFirstname()).thenReturn(testFirstName);
        when(testUserAccount.getLastname()).thenReturn(testLastName);
        when(testUserAccount.getUsername()).thenReturn(testEmail);

        customer = new Customer(testUserAccount, testAddress, testPhone);
    }

    // Customer has no visible no-args constructor so there's no test for that.
    @Test
    void TestUserCreation() {
        assertNotNull(customer.getId(), "CustomerIdentifier should not be null");
        assertEquals(testAddress, customer.getAddress(), "Address should match");
        assertEquals(testPhone, customer.getPhone(), "Phone should match");
        assertEquals(testUserAccount, customer.getUserAccount());
        assertEquals(testFirstName, customer.getUserAccount().getFirstname());
        assertEquals(testLastName, customer.getUserAccount().getLastname());
        assertEquals(testEmail, customer.getUserAccount().getUsername());
    }

    @Test
    void TestUserSetPhone() {
        // Phone change
        assertEquals(testPhone, customer.getPhone());
        customer.setPhone("987654321");
        assertEquals("987654321", customer.getPhone());
    }

    @Test
    void TestUserSetAddress() {
        // Address change
        assertEquals(testAddress, customer.getAddress());
        customer.setAddress("newAddress");
        assertEquals("newAddress", customer.getAddress());
    }

    /*
     * @Test
     * void TestUserHighestRole() {
     * // give user staff role & check if it's returned when looking for highest
     * role
     * customer.getUserAccount().add(Role.of("BOSS"));
     * assertEquals("STAFF", customer.getHighestRole());
     * // now give him boss role & check if it's returned when looking for highest
     * role
     * customer.getUserAccount().add(Role.of("BOSS"));
     * assertEquals("CUSTOMER", customer.getHighestRole());
     * System.out.println(customer.getHighestRole());
     * }
     */

}
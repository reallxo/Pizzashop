package kickstart.welcome.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.assertj.core.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.internal.matchers.Null;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.context.request.RequestAttributes;

import kickstart.catalog.DisplayItem;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import kickstart.customer.Session;

import org.springframework.data.util.Streamable;

public class SessionUnitTests {

    @Mock
    private RequestAttributes requestContext;
    @Mock
    private SecurityContext securityContext;

    @Mock
    private CustomerManagement customerManagement;
    @Mock
    private Customer testCustomer;

    private Session testSession;

    @BeforeEach
    void setup() {
        requestContext = mock(RequestAttributes.class);
        securityContext = mock(SecurityContext.class, RETURNS_DEEP_STUBS);

        customerManagement = mock(CustomerManagement.class);
        testCustomer = mock(Customer.class, RETURNS_DEEP_STUBS);

        when(requestContext.getSessionId()).thenReturn("TestSessionID");
        when(securityContext.getAuthentication().getName()).thenReturn("TestEmail");

        when(customerManagement.findAll()).thenReturn(Streamable.of(testCustomer));
    }

    @Test
    void SessionConstructor() {
        // First test if the constructor throws for invalid arguments
        assertThrows(IllegalArgumentException.class, () -> {
            testSession = new Session(null, requestContext, securityContext);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            testSession = new Session(customerManagement, null, securityContext);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            testSession = new Session(customerManagement, requestContext, null);
        });

        // Then try legit arguments
        // First try a user with no customer account
        when(testCustomer.getUserAccount().getUsername()).thenReturn("NoAccount");
        testSession = new Session(customerManagement, requestContext, securityContext);

        assertNull(testSession.getCustomer());
        assertNull(testSession.getLocation());
        assertEquals("TestSessionID", testSession.getSessionId());

        // Then try a user with a customer account but no location
        when(testCustomer.getUserAccount().getUsername()).thenReturn("TestEmail");
        when(testCustomer.getLocation()).thenReturn(null);
        testSession = new Session(customerManagement, requestContext, securityContext);

        assertEquals(testCustomer, testSession.getCustomer());
        assertNull(testSession.getLocation());
        assertEquals("TestSessionID", testSession.getSessionId());

        // Then try a user with customer account and location
        when(testCustomer.getUserAccount().getUsername()).thenReturn("TestEmail");
        when(testCustomer.getLocation()).thenReturn("TestLocation");
        testSession = new Session(customerManagement, requestContext, securityContext);

        assertEquals(testCustomer, testSession.getCustomer());
        assertEquals("TestLocation", testSession.getLocation());
        assertEquals("TestSessionID", testSession.getSessionId());
    }

    @Test
    void trySave() {
        // First try to save if the customer ref is null
        when(testCustomer.getUserAccount().getUsername()).thenReturn("NoAccount");
        when(testCustomer.getLocation()).thenReturn("TestLocation");
        testSession = new Session(customerManagement, requestContext, securityContext);

        assertFalse(testSession.trySave());

        // Then try to save if the customer ref is existend
        when(testCustomer.getUserAccount().getUsername()).thenReturn("TestEmail");
        when(testCustomer.getLocation()).thenReturn("TestLocation");
        testSession = new Session(customerManagement, requestContext, securityContext);

        assertTrue(testSession.trySave());
    }

    @Test
    void getSessionID() {
        when(testCustomer.getUserAccount().getUsername()).thenReturn("TestEmail");
        when(testCustomer.getLocation()).thenReturn("TestLocation");
        testSession = new Session(customerManagement, requestContext, securityContext);

        assertEquals("TestSessionID", testSession.getSessionId());
    }

    @Test
    void getCustomer() {
        // First try if customer ref is null
        when(testCustomer.getUserAccount().getUsername()).thenReturn("NoAccount");
        when(testCustomer.getLocation()).thenReturn("TestLocation");
        testSession = new Session(customerManagement, requestContext, securityContext);

        assertNull(testSession.getCustomer());

        // Otherwise
        when(testCustomer.getUserAccount().getUsername()).thenReturn("TestEmail");
        when(testCustomer.getLocation()).thenReturn("TestLocation");
        testSession = new Session(customerManagement, requestContext, securityContext);

        assertEquals(testCustomer, testSession.getCustomer());
    }

    @Test
    void setLocation() {
        when(testCustomer.getUserAccount().getUsername()).thenReturn("TestEmail");
        when(testCustomer.getLocation()).thenReturn(null);
        testSession = new Session(customerManagement, requestContext, securityContext);

        // First test if location is null
        assertThrows(IllegalArgumentException.class, () -> {
            testSession.setLocation(null);
        });

        // Then if location is empty
        assertThrows(IllegalArgumentException.class, () -> {
            testSession.setLocation("");
        });

        // Then legit value
        testSession.setLocation("SomeLocation");
        assertEquals("SomeLocation", testSession.getLocation());
    }

    @Test
    void getLocation() {
        when(testCustomer.getUserAccount().getUsername()).thenReturn("TestEmail");
        when(testCustomer.getLocation()).thenReturn("TestLocation");
        testSession = new Session(customerManagement, requestContext, securityContext);

        assertEquals("TestLocation", testSession.getLocation());
    }

    @Test
    void set_getCustomPizza() {
        when(testCustomer.getUserAccount().getUsername()).thenReturn("TestEmail");
        when(testCustomer.getLocation()).thenReturn("TestLocation");
        testSession = new Session(customerManagement, requestContext, securityContext);
        DisplayItem testCustomPizza = new DisplayItem();

        // First test if customPizza is null
        assertThrows(IllegalArgumentException.class, () -> {
            testSession.setCustomPizza(null);
        });

        // Then legit value
        testSession.setCustomPizza(testCustomPizza);
        assertEquals(testCustomPizza, testSession.getCustomPizza());
    }

}

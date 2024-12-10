package kickstart.welcome.customer;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.util.Streamable;

import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import kickstart.customer.Session;

public class SessionUnitTests {

    private CustomerManagement customerManagement;
    private Customer testCustomer;
    private Session session;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setup() {
        customerManagement = mock(CustomerManagement.class);
        testCustomer = mock(Customer.class);

        Stream<Customer> customerList = (Stream<Customer>) Stream.builder().add(testCustomer).build();
        when(customerManagement.findAll()).thenReturn(customerList);
    }

    @Test
    void SessionConstructor() {
        // First test if null customerManagement throws an exception
        assertThrows(IllegalArgumentException.class, () -> {
            session = new Session(null);
        });

        //
        session = new Session(customerManagement);
    }

}

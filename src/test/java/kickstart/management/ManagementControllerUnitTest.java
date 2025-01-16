package kickstart.management;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import kickstart.customer.Customer.CustomerIdentifier;
import kickstart.order.OrderService;
import kickstart.ovens.OvenManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.util.Streamable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ManagementControllerUnitTest {

    @Mock
    private CustomerManagement customerManagement;

    @Mock
    private OvenManager ovenManager;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private ManagementController managementController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(managementController).build();
    }

    @Test
    void testPromoteCustomer() throws Exception {
        Customer mockCustomer = mock(Customer.class);
        CustomerIdentifier customerIdentifier = mock(CustomerIdentifier.class);
        when(mockCustomer.getId()).thenReturn(customerIdentifier);

        when(customerManagement.findAll()).thenReturn(Streamable.of(mockCustomer));
        doNothing().when(customerManagement).promoteToStaff(customerIdentifier);

        mockMvc.perform(post("/management/promote")
                .param("id", customerIdentifier.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management?sortBy=name&filterType=none"));

        verify(customerManagement).promoteToStaff(customerIdentifier);
    }

    @Test
    void testDemoteCustomer() throws Exception {
        CustomerIdentifier customerIdentifier = mock(CustomerIdentifier.class);
        Customer mockCustomer = mock(Customer.class);
        when(mockCustomer.getId()).thenReturn(customerIdentifier);

        when(customerManagement.findAll()).thenReturn(Streamable.of(mockCustomer));
        doNothing().when(customerManagement).demoteToCustomer(customerIdentifier);

        mockMvc.perform(post("/management/demote")
                .param("id", customerIdentifier.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management?sortBy=name&filterType=none"));

        verify(customerManagement).demoteToCustomer(customerIdentifier);
    }

    @Test
    void testDeleteCustomer() throws Exception {
        Customer mockCustomer = mock(Customer.class);
        CustomerIdentifier customerIdentifier = mock(CustomerIdentifier.class);

        when(mockCustomer.getId()).thenReturn(customerIdentifier);

        when(customerManagement.findAll()).thenReturn(Streamable.of(mockCustomer));
        doNothing().when(customerManagement).deleteUser(customerIdentifier);

        mockMvc.perform(post("/management/deleteUser")
                .param("id", customerIdentifier.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management?sortBy=name&filterType=none"));

        verify(customerManagement).deleteUser(customerIdentifier);
    }

}

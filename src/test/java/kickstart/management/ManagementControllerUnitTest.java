package kickstart.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import kickstart.customer.Session;
import kickstart.customer.Customer.CustomerIdentifier;
import kickstart.order.OrderService;
import kickstart.ovens.OvenManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;

class ManagementControllerUnitTest {

    @Mock
    private CustomerManagement customerManagement;

    @Mock
    private OvenManager ovenManager;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private ManagementController managementController;

    @Mock
    private Model model;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(managementController).build();
    }

    @Test
    void testManagementPage() {
        Session mockSession = mock(Session.class);
        UserAccount mockUserAccount = mock(UserAccount.class);

        when(customerManagement.getCurrentSession()).thenReturn(mockSession);
        when(mockSession.getLocation()).thenReturn(Customer.Location.NEUTSTADT);

        List<Customer> mockCustomers = List.of(new Customer(mockUserAccount, "test-address", "123456789010")); // Beispielkunden
        when(customerManagement.getAllCustomersSortedBy("name")).thenReturn(mockCustomers);
        when(customerManagement.filterCustomers("none", mockCustomers)).thenReturn(mockCustomers);

        Model model = mock(Model.class);

        String view = managementController.management("name", "none", model, null);

        assertEquals("management", view);

        verify(model).addAttribute("customers", mockCustomers);
        verify(model).addAttribute("sortBy", "name");
        verify(model).addAttribute("filterType", "none");
        verify(model).addAttribute(eq("currentWeek"), anyInt());
        verify(model).addAttribute(eq("revenueLastWeek"), any());
        verify(model).addAttribute(eq("revenueThisWeek"), any());
        verify(model).addAttribute(eq("overloadCount"), any());
        verify(model).addAttribute(eq("ovens"), any());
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

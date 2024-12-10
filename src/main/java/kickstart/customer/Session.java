package kickstart.customer;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;

import com.mysema.commons.lang.Assert;

import kickstart.catalog.DisplayItem;

// Staging
public class Session {

    private final CustomerManagement customerManagement;

    private String sessionID;
    private Customer customer;

    private String location;
    private DisplayItem customPizza = null; // non persistent

    public Session(CustomerManagement customerManagement) {
        // Setup imports
        Assert.notNull(customerManagement, "CustomerManagement must not be null!");
        this.customerManagement = customerManagement;

        // Assign attributes
        sessionID = RequestContextHolder.getRequestAttributes().getSessionId();

        String currUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        List<Customer> filteredUsers = customerManagement.findAll()
                .filter(user -> user.getUserAccount().getUsername().equals(currUserEmail)).toList();
        if (filteredUsers.size() == 0) {
            customer = null;
            location = null;
        } else {
            customer = filteredUsers.get(0);
            location = customer.getLocation();
        }
    }

    public boolean trySave() {
        if (customer == null) {
            return false;
        }
        // cannot write to customer directly since it isn't persistent that way
        customerManagement.findAll().filter(user -> user.equals(customer)).iterator().next().setLocation(location);
        return true;
    }

    public String getSessionId() {
        return sessionID;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocation() {
        return location;
    }

    public void setCustomPizza(DisplayItem customPizza) {
        this.customPizza = customPizza;
    }

    public DisplayItem getCustomPizza() {
        return customPizza;
    }

}

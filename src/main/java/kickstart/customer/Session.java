package kickstart.customer;

import java.util.List;

import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.context.request.RequestAttributes;

import com.mysema.commons.lang.Assert;

import kickstart.catalog.DisplayItem;
import kickstart.customer.Customer.Location;

/**
 * This class represents a {@link Session} of an user. Registered aswell
 * as unregistered Users can have {@link Session}s. Upon construction, this
 * class will set a final sessionID, which is non persistent when someone
 * reloggs to the site. Because of this, the class tries to connect someones
 * sessionID to their CustomerAccount if they are registered.
 */
public class Session {

    /**
     * This is here in order to find someones {@link Customer}-Account
     * upon construction.
     */
    private final CustomerManagement customerManagement;

    /**
     * Unique per {@link Session} and non persistent across different
     * connections of the same user.
     */
    private final String sessionID;

    /**
     * Reference to an {@link Customer} if user is registered otherwise
     * null!
     */
    private Customer customer = null;

    /**
     * Chosen location (Filiale). Might be null if no location has been
     * selected!
     */
    private Location location = null;

    /**
     * Custom pizza object of user, theoretically this should only
     * exist for {@link Customer}s but probably wont cause problems
     * this way, since the custom pizza tab can only be accessed as
     * a {@link Customer}.
     * 
     * This attribute is NOT PERSISTENT, eg. it is not saved to an
     * CustomerAccount via the trySave() method.
     */
    private DisplayItem customPizza = null;

    /**
     * This attribute saves where the user wants to go after choosing
     * a {@link Location}.
     */
    private String redirect = "redirect:";

    /**
     * The constructor of a {@link Session}. This will automatically
     * generate the sessionID and find the {@link Customer}-Account
     * along their chosen location if the user is registered.
     * 
     * @param customerManagement must not be null!
     * @param requestContext     must not be null!
     * @param securityContext    must not be null!
     */
    public Session(CustomerManagement customerManagement, RequestAttributes requestContext,
            SecurityContext securityContext) {
        // Setup imports
        Assert.notNull(customerManagement, "CustomerManagement must not be null!");
        Assert.notNull(requestContext, "RequestContext must not be null!");
        Assert.notNull(securityContext, "SecurityContext must not be null!");
        this.customerManagement = customerManagement;

        // Assign attributes
        sessionID = requestContext.getSessionId();

        String currUserEmail = securityContext.getAuthentication().getName();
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

    /**
     * Saves the chosen location to the {@link Customer}-Account
     * if the user is registered.
     * 
     * @return true if the data was able to be linked to a
     *         {@link Customer}-Account, false otherwise.
     */
    public boolean trySave() {
        if (customer == null) {
            return false;
        }
        // this is a rare crash that happens when an account gets deleted
        var filteredUserAccounts = customerManagement.findAll().filter(user -> user.equals(customer));
        if (filteredUserAccounts.isEmpty()) {
            return false;
        }

        // cannot write to customer directly since it isn't persistent that way
        filteredUserAccounts.iterator().next().setLocation(location);
        return true;
    }

    /**
     * Returns the unique sessionID of this {@link Session}.
     * Might be used to detect if the current session has changed.
     * 
     * @return sessionID of this {@link Session}.
     */
    public String getSessionId() {
        return sessionID;
    }

    /**
     * Returns the {@link Customer}-Account associated with this
     * session.
     * 
     * @return {@link Customer} of this {@link Session}, might be null!
     */
    public Customer getCustomer() {
        return customer;
    }

    /**
     * Sets the chosen location of this User-{@link Session}.
     * 
     * @param location must not be null or empty.
     */
    public void setLocation(Location location) {
        Assert.notNull(location, "Location must not be null!");

        this.location = location;
    }

    /**
     * Reurns the chosen location of a user.
     * 
     * @return location of this {@link Session}.
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Sets the custom pizza object of this User-{@link Session}.
     * 
     * @param customPizza must not be null!
     */
    public void setCustomPizza(DisplayItem customPizza) {
        Assert.notNull(customPizza, "CustomPizza must not be null!");

        this.customPizza = customPizza;
    }

    /**
     * Returns the custom pizza of a user.
     * 
     * @return custom pizza of {@link Session}.
     */
    public DisplayItem getCustomPizza() {
        return customPizza;
    }

    /**
     * Returns the path of the page where the user wants to go.
     * 
     * @return redirect of this {@link Session}.
     */
    public String getRedirect() {
        return redirect;
    }

    /**
     * Sets the redirect of this {@link Session}.
     * 
     * @param redirect must not be null!
     */
    public void setRedirect(String redirect) {
        Assert.notNull(redirect, "Redirect must not be null!");
        this.redirect = redirect;
    }

}

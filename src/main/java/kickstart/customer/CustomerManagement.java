package kickstart.customer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.web.context.request.RequestContextHolder;

import kickstart.customer.Customer.CustomerIdentifier;

/**
 * Central unit responsible for managing all {@link Customer} by
 * deleting, demoting, promoting, finding, creating, ... etc.
 * them. Provides {@link CustomerController} with all necessary methods
 * to handle interactions.
 */
@Service
@Transactional
public class CustomerManagement {

    public static final Role CUSTOMER_ROLE = Role.of("CUSTOMER");
    public static final Role STAFF_ROLE = Role.of("STAFF");
    public static final Role BOSS_ROLE = Role.of("BOSS");

    private final CustomerRepository customers;
    private final UserAccountManagement userAccounts;

    // All sessions that have existed since startup
    // Could for sure be optimized
    private Map<String, Session> sessions = new HashMap<>();
    private String activeSessionID = null;

    /**
     * Used to instantiate the {@link CustomerManagement} that manages all
     * customers.
     * 
     * @param customers    must not be null.
     * @param userAccounts must not be null.
     */
    CustomerManagement(CustomerRepository customers, UserAccountManagement userAccounts) {
        Assert.notNull(customers, "CustomerRepository must not be null!");
        Assert.notNull(userAccounts, "UserAccountManagement must not be null!");

        this.customers = customers;
        this.userAccounts = userAccounts;
    }

    /**
     * Creates an user account with the Customer Role & saves it to the
     * {@link CustomerRepository}
     * 
     * @param form must not be null.
     */
    public Customer createCustomer(RegistrationForm form) {
        Assert.notNull(form, "Registration form must not be null!");

        // create userAccount : USERNAME = MAIL
        var password = UnencryptedPassword.of(form.getPassword());
        var userAccount = userAccounts.create(form.getMail(), password, CUSTOMER_ROLE);

        userAccount.setFirstname(form.getName());
        userAccount.setLastname(form.getLastName());
        userAccounts.save(userAccount);

        return customers.save(new Customer(userAccount, form.getAddress(), form.getPhone()));
    }

    /**
     * Creates an user account with the Boss + Customer Role &
     * saves it to the
     * {@link CustomerRepository}
     * 
     * @param form must not be null.
     */
    public void createBoss(RegistrationForm form) {
        Assert.notNull(form, "Registration form must not be null!");

        // create userAccount : USERNAME = MAIL
        var password = UnencryptedPassword.of(form.getPassword());
        var userAccount = userAccounts.create(form.getMail(), password, CUSTOMER_ROLE, BOSS_ROLE);
        // set first & last name
        userAccount.setFirstname(form.getName());
        userAccount.setLastname(form.getLastName());
        userAccounts.save(userAccount);

        customers.save(new Customer(userAccount, form.getAddress(), form.getPhone()));
    }

    /**
     * Creates an user account with the Staff + Customer Role &
     * saves it to the
     * {@link CustomerRepository}
     * 
     * @param form must not be null.
     */
    public void createStaff(RegistrationForm form) {
        Assert.notNull(form, "Registration form must not be null!");

        // create userAccount : USERNAME = MAIL
        var password = UnencryptedPassword.of(form.getPassword());
        var userAccount = userAccounts.create(form.getMail(), password, CUSTOMER_ROLE, STAFF_ROLE);
        // set first & last name
        userAccount.setFirstname(form.getName());
        userAccount.setLastname(form.getLastName());
        userAccounts.save(userAccount);

        customers.save(new Customer(userAccount, form.getAddress(), form.getPhone()));
    }

    /**
     * Checks if an user account with the given mail address already
     * exists & returns true if so
     * 
     * @param username must not be null.
     */
    public boolean userExists(String username) {
        Assert.notNull(username, "Username must not be null.");
        return userAccounts.findByUsername(username).isPresent();
    }

    /**
     * Promotes an user based on the given {@link CustomerIdentifier} to Staff
     * if the user doesn't have the Staff-Role yet.
     * 
     * @param id must not be null.
     */
    public void promoteToStaff(CustomerIdentifier id) {
        Assert.notNull(id, "ID must not be null.");

        // check if user exists with id
        customers.findById(id).ifPresent(customer -> {
            // check if user is alrdy STAFF or not
            if (!customer.getUserAccount().hasRole(STAFF_ROLE)) {
                customer.getUserAccount().add(STAFF_ROLE);
                customer.setRoleRank(2);
                System.out.println("JEMAND WURDE GERADE PROMOTET: " + customer.getUserAccount().getUsername());
                userAccounts.save(customer.getUserAccount());
            } else {
                System.out.println("IST BEREITS STAFF");
            }
        });
    }

    /**
     * Demotes an user based on the given {@link CustomerIdentifier} to Customer
     * if the user has the staff role.
     * 
     * @param id must not be null.
     */
    public void demoteToCustomer(CustomerIdentifier id) {
        Assert.notNull(id, "ID must not be null.");

        // check if user exists with id
        customers.findById(id).ifPresent(customer -> {
            // check if user is alrdy STAFF or not
            if (customer.getUserAccount().hasRole(STAFF_ROLE)) {
                customer.getUserAccount().remove(STAFF_ROLE);
                customer.setRoleRank(1);
                System.out.println("JEMAND WURDE DEMOTED: " + customer.getUserAccount().getUsername());
                userAccounts.save(customer.getUserAccount());
            } else {
                System.out.println("HAT DIE ROLLE NICHT");
            }
        });
    }

    /**
     * Deletes an user based on the given {@link CustomerIdentifier}
     * 
     * @param id must not be null.
     */
    public void deleteUser(CustomerIdentifier id) {
        Assert.notNull(id, "ID must not be null.");

        customers.findById(id).ifPresent(customer -> {
            customers.deleteById(id);
            System.out.println("USER WURDE GELÖSCHT: " + customer.getUserAccount().getUsername());
            userAccounts.disable(customer.getUserAccount().getId());
            userAccounts.delete(customer.getUserAccount());
        });
    }

    /**
     * Retrieves all {@link Customer} entities as a
     * {@link org.springframework.data.util.Streamable}.
     */
    public Streamable<Customer> findAll() {
        return customers.findAll();
    }

    /**
     * Returns a List of {@link Customer} based on sorting criteria. These could be:
     * firstname, lastname, mail, address, {@link Role}
     * 
     * @param sortBy
     * @return List<Customer>
     */
    public List<Customer> getAllCustomersSortedBy(String sortBy) {

        Streamable<Customer> customers = findAll();
        List<Customer> result;

        switch (sortBy) {
            case "firstname":
                result = customers.stream().sorted(
                        (o1, o2) -> o1.getUserAccount().getFirstname()
                                .compareToIgnoreCase(o2.getUserAccount().getFirstname()))
                        .collect(Collectors.toList());
                break;
            case "lastname":
                result = customers.stream().sorted(
                        (o1, o2) -> o1.getUserAccount().getLastname()
                                .compareToIgnoreCase(o2.getUserAccount().getLastname()))
                        .collect(Collectors.toList());
                break;
            case "mail":
                result = customers.stream().sorted(
                        (o1, o2) -> o1.getUserAccount().getUsername()
                                .compareToIgnoreCase(o2.getUserAccount().getUsername()))
                        .collect(Collectors.toList());
                break;
            case "address":
                result = customers.stream().sorted(
                        (o1, o2) -> o1.getAddress()
                                .compareToIgnoreCase(o2.getAddress()))
                        .collect(Collectors.toList());
                break;
            case "role":
                result = customers.stream().sorted((o1, o2) -> Integer.compare(o2.getRoleRank(), o1.getRoleRank()))
                        .collect(Collectors.toList());
                break;
            default:
                result = customers.stream().sorted(
                        (o1, o2) -> o1.getUserAccount().getFirstname()
                                .compareToIgnoreCase(o2.getUserAccount().getFirstname()))
                        .collect(Collectors.toList());
                break;
        }

        return result;
    }

    public List<Customer> filterCustomers(String filterType, List<Customer> customers) {
        List<Customer> result;
        switch (filterType) {
            case "customer":
                result = customers.stream()
                        .filter(customer -> customer.getHighestRole().equals(CUSTOMER_ROLE.toString()))
                        .collect(Collectors.toList());
                break;
            case "staff":
                result = customers.stream()
                        .filter(customer -> customer.getHighestRole().equals(STAFF_ROLE.toString()))
                        .collect(Collectors.toList());
                break;
            default:
                result = customers.stream().collect(Collectors.toList());
                break;
        }
        return result;
    }

    /**
     * Returns the {@link Session} of the current user of the site.
     * This method detects if the current {@link Session} is null or has
     * changed and will try to save the previeous {@link Session} before
     * returning a new one.
     */
    public Session getCurrentSession() {
        String currentSessionID = RequestContextHolder.getRequestAttributes().getSessionId();

        if (activeSessionID == null) {
            activeSessionID = currentSessionID;
            sessions.put(currentSessionID,
                    new Session(this, RequestContextHolder.getRequestAttributes(), SecurityContextHolder.getContext()));
        }
        if (!currentSessionID.equals(activeSessionID)) {
            sessions.get(activeSessionID).trySave();
            activeSessionID = currentSessionID;

            if (sessions.get(currentSessionID) == null) {
                sessions.put(currentSessionID, new Session(this, RequestContextHolder.getRequestAttributes(),
                        SecurityContextHolder.getContext()));
            }
        }

        return sessions.get(currentSessionID);
    }

}

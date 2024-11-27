package kickstart.customer;

import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import kickstart.customer.Customer.CustomerIdentifier;

@Service
@Transactional
public class CustomerManagement {

    public static final Role CUSTOMER_ROLE = Role.of("CUSTOMER");
    public static final Role STAFF_ROLE = Role.of("STAFF");
    public static final Role BOSS_ROLE = Role.of("BOSS");

    private final CustomerRepository customers;
    private final UserAccountManagement userAccounts;

    CustomerManagement(CustomerRepository customers, UserAccountManagement userAccounts) {
        Assert.notNull(customers, "CustomerRepository must not be null!");
        Assert.notNull(userAccounts, "UserAccountManagement must not be null!");

        this.customers = customers;
        this.userAccounts = userAccounts;
    }

    public Customer createCustomer(RegistrationForm form) {
        Assert.notNull(form, "Registration form must not be null!");

        var password = UnencryptedPassword.of(form.getPassword());
        var userAccount = userAccounts.create(form.getName(), password, CUSTOMER_ROLE);

        return customers.save(new Customer(userAccount, form.getAddress(), form.getPhone()));
    }

    public void createBoss(RegistrationForm form) {
        var password = UnencryptedPassword.of(form.getPassword());
        var userAccount = userAccounts.create(form.getName(), password, CUSTOMER_ROLE, BOSS_ROLE);

        customers.save(new Customer(userAccount, form.getAddress(), form.getPhone()));
    }

    public void createStaff(RegistrationForm form) {
        var password = UnencryptedPassword.of(form.getPassword());
        var userAccount = userAccounts.create(form.getName(), password, CUSTOMER_ROLE, STAFF_ROLE);

        customers.save(new Customer(userAccount, form.getAddress(), form.getPhone()));
    }

    // check if name alrdy exists
    public boolean usernameExists(String username) {
        return userAccounts.findByUsername(username).isPresent();
    }

    // promote Customer to Staff
    // @Transactional
    public void promoteToStaff(CustomerIdentifier id) {
        // check if user exists with id
        customers.findById(id).ifPresent(customer -> {
            // check if user is alrdy STAFF or not
            if (!customer.getUserAccount().hasRole(STAFF_ROLE)) {
                customer.getUserAccount().add(STAFF_ROLE);
                System.out.println("JEMAND WURDE GERADE PROMOTET: " + customer.getUserAccount().getUsername());
                userAccounts.save(customer.getUserAccount());
            } else {
                System.out.println("IST BEREITS STAFF");
            }
        });
    }

    // demote Staff to Customer
    public void demoteToCustomer(CustomerIdentifier id) {
        // check if user exists with id
        customers.findById(id).ifPresent(customer -> {
            // check if user is alrdy STAFF or not
            if (customer.getUserAccount().hasRole(STAFF_ROLE)) {
                customer.getUserAccount().remove(STAFF_ROLE);
                System.out.println("JEMAND WURDE DEMOTED: " + customer.getUserAccount().getUsername());
                userAccounts.save(customer.getUserAccount());
            } else {
                System.out.println("HAT DIE ROLLE NICHT");
            }
        });
    }

    // delete a user via CustomerID
    public void deleteUser(CustomerIdentifier id) {
        customers.findById(id).ifPresent(customer -> {
            customers.deleteById(id);
            System.out.println("USER WURDE GELÖSCHT: " + customer.getUserAccount().getUsername());
            userAccounts.disable(customer.getUserAccount().getId());
            userAccounts.delete(customer.getUserAccount());
        });
    }

    public Streamable<Customer> findAll() {
        return customers.findAll();
    }

}

package kickstart.catalog;

import static org.salespointframework.core.Currencies.EURO;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Cart;
import org.salespointframework.quantity.Metric;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mysema.commons.lang.Assert;

import kickstart.customer.CustomerManagement;
import kickstart.customer.Customer.Location;

@Controller
@SessionAttributes("cart")
public class CatalogController {

    private final ProductCatalog catalog;
    private final CustomerManagement customerManagement;

    @ModelAttribute("cart")
    public Cart initializeCart() {
        return new Cart();
    }

    private DisplayItem customPizzaTemplate() {
        DisplayItem customPizza = new DisplayItem("Custom Pizza", "PLACEHOLDER", Metric.UNIT,
                "/resources/assets/image.png");
        customPizza.addOrUpdateIngredient(catalog.findItemByName(String.format("Ingredient:%sTeig",
                customerManagement.getCurrentSession().getLocation().toString())), 1);
        customPizza.setBias(Money.of(5, EURO));
        customPizza.addCategory("customPizza");
        customPizza.setName("Pizza " + customPizza.getId().toString());

        // Add the created custom pizza to the catalog,
        // so we can display its name in the frontend
        // There might be a problem, where there
        // is a duplicate name but probably wont happen an
        catalog.save(customPizza);

        return customPizza;
    }

    public CatalogController(ProductCatalog catalog, CustomerManagement customerManagement) {
        Assert.notNull(catalog, "Catalog must not be null!");
        Assert.notNull(customerManagement, "CustomerManagement must not be null!");

        this.catalog = catalog;
        this.customerManagement = customerManagement;
    }

    @GetMapping("/changelocation")
    String changeLocation(@RequestParam("location") String location, @ModelAttribute("cart") Cart cart) {
        customerManagement.getCurrentSession().setLocation(Location.of(location));
        cart.clear();
        return customerManagement.getCurrentSession().getRedirect();
    }

    @GetMapping("/catalog")
    String catalog(Model model, RedirectAttributes redirectAttrs) {
        if (customerManagement.getCurrentSession().getLocation() == null) {
            customerManagement.getCurrentSession().setRedirect("redirect:catalog");
            redirectAttrs.addAttribute("selectLocation", true);
            return "redirect:";
        }

        String location = customerManagement.getCurrentSession().getLocation().toString();

        model.addAttribute("branch", location);
        model.addAttribute("pizza", catalog.findByCategory(String.format("%sPizza", location)));
        model.addAttribute("drinks", catalog.findByCategory(String.format("%sDrinks", location)));
        model.addAttribute("set", catalog.findByCategory(String.format("%sSet", location)));

        return "catalog";
    }

    @PostMapping("/changeprice")
    String changePrice(@RequestParam("item") DisplayItem item, @RequestParam("newPrice") Double newPrice) {
        item.setBias(item.getBias().add(Money.of(newPrice, EURO).subtract(item.getPrice())));
        catalog.save(item);

        return "redirect:catalog";
    }

    @GetMapping("/custompizza")
    String customPizzaInit(Model model, RedirectAttributes redirectAttrs) {
        if (customerManagement.getCurrentSession().getLocation() == null) {
            customerManagement.getCurrentSession().setRedirect("redirect:custompizza");
            redirectAttrs.addAttribute("selectLocation", true);
            return "redirect:";
        }
        if (customerManagement.getCurrentSession().getCustomPizza() == null) {
            customerManagement.getCurrentSession().setCustomPizza(customPizzaTemplate());
        }

        model.addAttribute("ingredients", catalog.findByAllCategories("pizzaIngredient",
                customerManagement.getCurrentSession().getLocation().toString() + "Ingredient"));
        model.addAttribute("customPizza", customerManagement.getCurrentSession().getCustomPizza());

        return "custompizza";
    }

    @PostMapping("/custompizza_changequantity")
    String changeQuantity(@RequestParam Integer mode, @RequestParam Product.ProductIdentifier id) {
        CatalogItem item = catalog.findById(id).get();
        customerManagement.getCurrentSession().getCustomPizza().addOrUpdateIngredient(item, mode);

        return "redirect:custompizza";
    }

    @PostMapping("/custompizza_addtocart")
    String addToCart(@ModelAttribute Cart cart) {
        if (customerManagement.getCurrentSession().getCustomer() == null) {
            return "redirect:login";
        }

        cart.addOrUpdateItem(customerManagement.getCurrentSession().getCustomPizza(), 1);
        customerManagement.getCurrentSession().setCustomPizza(customPizzaTemplate());

        return "redirect:catalog";
    }

    @PostMapping("/custompizza_cancel")
    String cancel() {
        customerManagement.getCurrentSession().setCustomPizza(customPizzaTemplate());

        return "redirect:";
    }

}

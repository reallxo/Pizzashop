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
        customPizza.addOrUpdateIngredient(
                catalog.findItemByName(customerManagement.getCurrentSession().getLocation().toString() + "Teig"), 1);
        customPizza.setBias(Money.of(5, EURO));
        customPizza.addCategory("customPizza");
        customPizza.setName("Pizza " + customPizza.getId().toString().substring(0, 5));

        return customPizza;
    }

    public CatalogController(ProductCatalog catalog, CustomerManagement customerManagement) {
        Assert.notNull(catalog, "Catalog must not be null!");
        Assert.notNull(customerManagement, "CustomerManagement must not be null!");

        this.catalog = catalog;
        this.customerManagement = customerManagement;
    }

    @GetMapping("/changelocation")
    String changeLocation(@RequestParam("location") String location) {
        customerManagement.getCurrentSession().setLocation(Location.of(location));

        return "redirect:catalog";
    }

    @GetMapping("/catalog")
    String catalog(Model model) {
        if (customerManagement.getCurrentSession().getLocation() == null) {
            return "welcome";
        }
        if (customerManagement.getCurrentSession().getLocation() != null) {
            model.addAttribute("branch", customerManagement.getCurrentSession().getLocation().toString());
            switch (customerManagement.getCurrentSession().getLocation().toString()) {
                case "Suedvorstadt":
                    model.addAttribute("pizza", catalog.findByCategory("SuedvorstadtPizza"));
                    model.addAttribute("drinks", catalog.findByCategory("SuedvorstadtDrinks"));
                    model.addAttribute("set", catalog.findByCategory("SuedvorstadtSet"));
                    break;
                case "Altstadt":
                    model.addAttribute("pizza", catalog.findByCategory("AltstadtPizza"));
                    model.addAttribute("drinks", catalog.findByCategory("AltstadtDrinks"));
                    model.addAttribute("set", catalog.findByCategory("AltstadtSet"));
                    break;
                case "Neustadt":
                    model.addAttribute("pizza", catalog.findByCategory("NeustadtPizza"));
                    model.addAttribute("drinks", catalog.findByCategory("NeustadtDrinks"));
                    model.addAttribute("set", catalog.findByCategory("NeustadtSet"));
                    break;
            }
        }
        return "catalog";
    }

    @PostMapping("/changeprice")
    String changePrice(@RequestParam("item") DisplayItem item, @RequestParam("newPrice") Double newPrice) {
        item.setBias(item.getBias().add(Money.of(newPrice, EURO).subtract(item.getPrice())));
        catalog.save(item);

        return "redirect:catalog";
    }

    @GetMapping("/custompizza")
    String customPizzaInit(Model model) {
        if (customerManagement.getCurrentSession().getLocation() == null) {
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

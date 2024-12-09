package kickstart.catalog;

import static org.salespointframework.core.Currencies.EURO;
import static org.salespointframework.core.Currencies.ZERO_EURO;

import javax.money.MonetaryAmount;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Cart;
import org.salespointframework.quantity.Metric;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

@Controller
@SessionAttributes("cart")
public class CatalogController {

    private final ProductCatalog catalog;

    private DisplayItem customPizza;
    private String pizzaOwner;

    @ModelAttribute("cart")
    public Cart initializeCart() {
        return new Cart();
    }

    private void resetCustomPizza() {
        customPizza = new DisplayItem("tba", Metric.UNIT, "/resources/assets/image.png");
        customPizza.addOrUpdateIngredient(catalog.findItemByName("Teig"), 1);

        customPizza.addCategory("customPizza");
        customPizza.setName("Pizza " + customPizza.getId().toString().substring(0, 5));
    }

    public CatalogController(ProductCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/catalog")
    String catalog(Model model) {
        model.addAttribute("pizza", catalog.findByCategory("Pizza"));
        model.addAttribute("drinks", catalog.findByCategory("Drinks"));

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
        String currUser = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!currUser.equals(pizzaOwner)) {
            resetCustomPizza();
            pizzaOwner = currUser;
        }

        model.addAttribute("ingredients", catalog.findByCategory("pizzaIngredient"));
        model.addAttribute("customPizza", customPizza);

        return "custompizza";
    }

    @PostMapping("/custompizza_changequantity")
    String changeQuantity(@RequestParam Integer mode, @RequestParam Product.ProductIdentifier id) {
        CatalogItem item = catalog.findById(id).get();
        customPizza.addOrUpdateIngredient(item, mode);

        return "redirect:custompizza";
    }

    @PostMapping("/custompizza_addtocart")
    String addToCart(@ModelAttribute Cart cart) {
        cart.addOrUpdateItem(customPizza, 1);
        resetCustomPizza();

        return "redirect:catalog";
    }

    @PostMapping("/custompizza_cancel")
    String cancel() {
        resetCustomPizza();

        return "redirect:";
    }

}

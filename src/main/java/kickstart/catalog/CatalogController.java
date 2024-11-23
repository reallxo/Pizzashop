package kickstart.catalog;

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


@Controller
@SessionAttributes("cart")
public class CatalogController {

    private final ProductCatalog catalog;
    private DisplayItem customPizza;

    @ModelAttribute("cart")
	public Cart initializeCart() {
		return new Cart();
	}

    private void resetCustomPizza() {
        customPizza = new DisplayItem("tba", Metric.UNIT);
        customPizza.addCategory("customPizza");
        customPizza.setName("Pizza " + customPizza.getId().toString().substring(0, 5));
    }

    public CatalogController(ProductCatalog catalog) {
        this.catalog = catalog;

        resetCustomPizza();
    }

    @GetMapping("/catalog")
    String catalog(Model model) {
        model.addAttribute("pizza", catalog.findByCategory("Pizza"));
		model.addAttribute("drinks", catalog.findByCategory("Drinks"));

        return "catalog";
    }

    @GetMapping("/custompizza")
    String customPizzaInit(Model model) {
        if(customPizza.x(catalog.findItemByName("Teig")) == 0) {
            customPizza.addIngredient(catalog.findItemByName("Teig"), 1);
        }

        model.addAttribute("ingredients", catalog.findByCategory("pizzaIngredient"));
        model.addAttribute("customPizza", customPizza);

        return "custompizza";
    }

    @PostMapping("/custompizza_changequantity")
    String changeQuantity(@RequestParam Integer mode, @RequestParam Product.ProductIdentifier id) {
        CatalogItem item = catalog.findById(id).get();
        customPizza.addIngredient(item, mode);
        
        return "redirect:custompizza";
    }

    @PostMapping("/custompizza_addtocart")
    String addToCart(@ModelAttribute Cart cart) {
        catalog.save(customPizza);
        cart.addOrUpdateItem(catalog.findItemByName(customPizza.getName()), 1);

        resetCustomPizza();

        return "redirect:catalog";
    }

    @PostMapping("/custompizza_cancel")
    String cancel() {
        resetCustomPizza();

        return "redirect:";
    }

}

package kickstart.catalog;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CatalogController {

    private final ProductCatalog catalog;

    public CatalogController(ProductCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/catalog")
    String inventory(Model model) {
        model.addAttribute("pizza", catalog.findByCategory("Pizza"));
		model.addAttribute("drinks", catalog.findByCategory("Drinks"));

        return "catalog";
    }

}

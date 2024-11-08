package kickstart.catalog;

import java.util.HashSet;
import static org.salespointframework.core.Currencies.*;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.quantity.Metric;
import org.springframework.stereotype.Component;
import org.salespointframework.catalog.Catalog;

import kickstart.inventory.Ingredient;

@Component
public class CatalogInitializer implements DataInitializer { 

    private final Catalog catalog;

    public CatalogInitializer(Catalog catalog)  {
        this.catalog = catalog;
    }
    
    @Override
	public void initialize() {
        var ingredient = new Ingredient("Salami", Money.of(1, EURO), Metric.KILOGRAM);
        var set = new HashSet<Ingredient>();
        set.add(ingredient);

        catalog.save(new CatalogItem(set, "test name", "img path"));
	}
}

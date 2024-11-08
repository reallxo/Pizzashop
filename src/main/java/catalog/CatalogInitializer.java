package catalog;

import java.util.HashSet;
import static org.salespointframework.core.Currencies.*;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.quantity.Metric;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Component;

import inventory.ingredient;

@Component
public class CatalogInitializer implements DataInitializer { 

    private final Catalog catalog;

    public CatalogInitializer(Catalog catalog)  {
        this.catalog = catalog;
    }
    
    @Override
	public void initialize() {
        var ingredient = new ingredient(new Product("Salami", Money.of(1, EURO), Metric.KILOGRAM), Quantity.of(10));
        var set = new HashSet<ingredient>();
        set.add(ingredient);

        catalog.add(new CatalogItem(set, "test name", "img path"));
	}
}

package kickstart.catalog;

import static org.salespointframework.core.Currencies.EURO;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.quantity.Metric;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import kickstart.inventory.Ingredient;

@Component
@Order(20)
class CatalogInitializer implements DataInitializer {

    private final ProductCatalog catalog;

    CatalogInitializer(ProductCatalog catalog) {
        this.catalog = catalog;
    }

    @Override
    public void initialize() {

		if (catalog.findAll().iterator().hasNext()) {
			return;
		}

        // Initialize Ingredients and save to catalog
		catalog.save(new Ingredient("Salami", Money.of(1, EURO), Metric.KILOGRAM));
		catalog.save(new Ingredient("Schinken", Money.of(1.5, EURO), Metric.KILOGRAM));
		catalog.save(new Ingredient("Käse", Money.of(2, EURO), Metric.KILOGRAM));
		catalog.save(new Ingredient("Teig", Money.of(3, EURO), Metric.KILOGRAM));
		catalog.save(new Ingredient("Salat", Money.of(2.5, EURO), Metric.UNIT));
		catalog.save(new Ingredient("Wasser", Money.of(1, EURO), Metric.LITER));
		catalog.save(new Ingredient("Cola", Money.of(2, EURO), Metric.LITER));

		catalog.save(new DisplayItem("Test Pizza 1", Money.of(20, EURO), Metric.UNIT));
		catalog.save(new DisplayItem("Test Pizza2", Money.of(10, EURO), Metric.UNIT));
		catalog.save(new DisplayItem("Test Pizza3", Money.of(14.5, EURO), Metric.UNIT));
		catalog.save(new DisplayItem("Test Drink 1", Money.of(3, EURO), Metric.UNIT));
		catalog.save(new DisplayItem("Test Drink 2", Money.of(2, EURO), Metric.UNIT));
		catalog.save(new DisplayItem("Test Salad 1", Money.of(5, EURO), Metric.UNIT));
        System.out.println("Catalog initialized!");
    }

}
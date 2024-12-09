package kickstart.catalog;

import static org.salespointframework.core.Currencies.EURO;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.quantity.Metric;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.mysema.commons.lang.Assert;

import kickstart.inventory.Ingredient;

@Component
@Order(20)
public class CatalogInitializer implements DataInitializer {

	private final ProductCatalog catalog;

	CatalogInitializer(ProductCatalog catalog) {
		Assert.notNull(catalog, "Catalog must not be null!");
		this.catalog = catalog;
	}

	@Override
	public void initialize() {
		// Check if the catalog is empty or not
		if (catalog.findAll().iterator().hasNext()) {
			return;
		}

		// Initialize ingredients and save to them to the catalog
		Ingredient salami = new Ingredient("Salami", Money.of(4, EURO), Metric.KILOGRAM);
		salami.addCategory("pizzaIngredient");

		Ingredient schinken = new Ingredient("Schinken", Money.of(3.5, EURO), Metric.KILOGRAM);
		schinken.addCategory("pizzaIngredient");

		Ingredient käse = new Ingredient("Käse", Money.of(2, EURO), Metric.KILOGRAM);
		käse.addCategory("pizzaIngredient");

		Ingredient teig = new Ingredient("Teig", Money.of(3, EURO), Metric.KILOGRAM);

		Ingredient salat = new Ingredient("Salat", Money.of(2.5, EURO), Metric.KILOGRAM);

		Ingredient wasser = new Ingredient("Wasser", Money.of(2, EURO), Metric.LITER);

		Ingredient cola = new Ingredient("Cola", Money.of(3.5, EURO), Metric.LITER);

		Ingredient fanta = new Ingredient("Fanta", Money.of(3, EURO), Metric.LITER);

		catalog.save(salami);
		catalog.save(schinken);
		catalog.save(käse);
		catalog.save(teig);
		catalog.save(salat);
		catalog.save(wasser);
		catalog.save(cola);
		catalog.save(fanta);

		// Initialize DisplayItems and save them to catalog
		DisplayItem pizzaSalami = new DisplayItem("Pizza Salami", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Salami.jpg");
		pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("Teig"), 1);
		pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("Käse"), 2);
		pizzaSalami.addOrUpdateIngredient(catalog.findItemByName("Salami"), 2);
		pizzaSalami.addCategory("Pizza");

		DisplayItem pizzaMargherita = new DisplayItem("Pizza Margherita", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Margherita.jpg");
		pizzaMargherita.addOrUpdateIngredient(catalog.findItemByName("Teig"), 1);
		pizzaMargherita.addOrUpdateIngredient(catalog.findItemByName("Käse"), 4);
		pizzaMargherita.addCategory("Pizza");

		DisplayItem pizzaSpeziale = new DisplayItem("Pizza Speziale", Metric.UNIT,
				"/resources/assets/catalog/Pizza_Speziale.jpg");
		pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("Teig"), 1);
		pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("Käse"), 2);
		pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("Salami"), 2);
		pizzaSpeziale.addOrUpdateIngredient(catalog.findItemByName("Schinken"), 2);
		pizzaSpeziale.addCategory("Pizza");

		DisplayItem Cola = new DisplayItem("Cola", Metric.UNIT, "/resources/assets/catalog/Cola.jpg");
		Cola.addOrUpdateIngredient(catalog.findItemByName("Cola"), 1);
		Cola.addCategory("Drinks");

		DisplayItem Wasser = new DisplayItem("Wasser", Metric.UNIT, "/resources/assets/catalog/Wasser.jpg");
		Wasser.addOrUpdateIngredient(catalog.findItemByName("Wasser"), 1);
		Wasser.addCategory("Drinks");

		DisplayItem Fanta = new DisplayItem("Fanta", Metric.UNIT, "/resources/assets/catalog/Fanta.jpg");
		Fanta.addOrUpdateIngredient(catalog.findItemByName("Fanta"), 1);
		Fanta.addCategory("Drinks");

		catalog.save(pizzaSalami);
		catalog.save(pizzaMargherita);
		catalog.save(pizzaSpeziale);
		catalog.save(Cola);
		catalog.save(Wasser);
		catalog.save(Fanta);

		System.out.println("Catalog initialized");
	}

}

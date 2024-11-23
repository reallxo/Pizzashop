package kickstart.inventory;

import static org.salespointframework.core.Currencies.*;
import org.javamoney.moneta.Money;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Metric;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.quantity.Quantity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import kickstart.catalog.DisplayItem;
import kickstart.catalog.ProductCatalog;

@Component
@Order(20)
class InventoryInitializer implements DataInitializer {

	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final ProductCatalog catalog;

	InventoryInitializer(UniqueInventory<UniqueInventoryItem> inventory, ProductCatalog catalog) {
		this.inventory = inventory;
		this.catalog = catalog;
	}

	@Override
	public void initialize() {

		if (catalog.findAll().iterator().hasNext()) {
			return;
		}

		// Initialize Ingredients and save to catalog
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

		// Initialize DisplayItems and save to catalog
		DisplayItem pizzaSalami = new DisplayItem("Pizza Salami", Metric.UNIT);
		pizzaSalami.addIngredient(catalog.findItemByName("Teig"), 1);
		pizzaSalami.addIngredient(catalog.findItemByName("Käse"), 2);
		pizzaSalami.addIngredient(catalog.findItemByName("Salami"), 2);
		pizzaSalami.addCategory("Pizza");

		DisplayItem pizzaMargherita = new DisplayItem("Pizza Margherita", Metric.UNIT);
		pizzaMargherita.addIngredient(catalog.findItemByName("Teig"), 1);
		pizzaMargherita.addIngredient(catalog.findItemByName("Käse"), 4);
		pizzaMargherita.addCategory("Pizza");

		DisplayItem pizzaSpeziale = new DisplayItem("Pizza Speziale", Metric.UNIT);
		pizzaSpeziale.addIngredient(catalog.findItemByName("Teig"), 1);
		pizzaSpeziale.addIngredient(catalog.findItemByName("Käse"), 2);
		pizzaSpeziale.addIngredient(catalog.findItemByName("Salami"), 2);
		pizzaSpeziale.addIngredient(catalog.findItemByName("Schinken"), 2);
		pizzaSpeziale.addCategory("Pizza");

		DisplayItem Cola = new DisplayItem("Cola", Metric.UNIT);
		Cola.addIngredient(catalog.findItemByName("Cola"), 1);
		Cola.addCategory("Drinks");

		DisplayItem Wasser = new DisplayItem("Wasser", Metric.UNIT);
		Wasser.addIngredient(catalog.findItemByName("Wasser"), 1);
		Wasser.addCategory("Drinks");

		DisplayItem Fanta = new DisplayItem("Fanta", Metric.UNIT);
		Fanta.addIngredient(catalog.findItemByName("Fanta"), 1);
		Fanta.addCategory("Drinks");

		catalog.save(pizzaSalami);
		catalog.save(pizzaMargherita);
		catalog.save(pizzaSpeziale);
		catalog.save(Cola);
		catalog.save(Wasser);
		catalog.save(Fanta);

		// Iterate over ProductCatalog and save the items to the inventory
		catalog.findByCategory("ingredient").forEach(ingredient -> {
			if (inventory.findByProduct(ingredient).isEmpty()) {
				inventory.save(new UniqueInventoryItem(ingredient, Quantity.of(10, ingredient.getMetric())));
			}
		});

		System.out.println("Inventory initialized");
	}
}
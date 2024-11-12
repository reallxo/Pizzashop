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
class InventoryInitializer implements DataInitializer{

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
		catalog.save(new Ingredient("Salami", Money.of(1, EURO), Metric.KILOGRAM));
		catalog.save(new Ingredient("Schinken", Money.of(1.5, EURO), Metric.KILOGRAM));
		catalog.save(new Ingredient("Käse", Money.of(2, EURO), Metric.KILOGRAM));
		catalog.save(new Ingredient("Teig", Money.of(3, EURO), Metric.KILOGRAM));
		catalog.save(new Ingredient("Salat", Money.of(2.5, EURO), Metric.UNIT));
		catalog.save(new Ingredient("Wasser", Money.of(1, EURO), Metric.LITER));
		catalog.save(new Ingredient("Cola", Money.of(2, EURO), Metric.LITER));

		// Staging
		DisplayItem testDisplayItem = new DisplayItem("testDisplayItem", ZERO_EURO, Metric.UNIT);
		testDisplayItem.addIngredients(catalog.findByName("Käse").iterator().next(), 2);
		testDisplayItem.addIngredients(catalog.findByName("Salami").iterator().next(), 2);
		catalog.save(testDisplayItem);

		// Iterate over ProductCatalog and save the items to the inventory
		catalog.findAll().forEach(ingredient -> {
			if(inventory.findByProduct(ingredient).isEmpty()) {
				inventory.save(new UniqueInventoryItem(ingredient, Quantity.of(10, ingredient.getMetric())));
			}
			System.out.println(ingredient);
		});
		
		System.out.println("Inventory initialized");
	}
}
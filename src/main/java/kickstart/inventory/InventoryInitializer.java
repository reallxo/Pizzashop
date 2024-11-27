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
		// Iterate over ProductCatalog and save the items to the inventory
		catalog.findByCategory("ingredient").forEach(ingredient -> {
			if (inventory.findByProduct(ingredient).isEmpty()) {
				inventory.save(new UniqueInventoryItem(ingredient, Quantity.of(10, ingredient.getMetric())));
			}
		});

		System.out.println("Inventory initialized");
	}
}
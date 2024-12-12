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

	private final UniqueInventory<UniqueInventoryItem> svs_inventory;
	private final UniqueInventory<UniqueInventoryItem> as_inventory;
	private final UniqueInventory<UniqueInventoryItem> neus_inventory;
	private final ProductCatalog catalog;

	InventoryInitializer(UniqueInventory<UniqueInventoryItem> svs_inventory, UniqueInventory<UniqueInventoryItem> as_inventory, UniqueInventory<UniqueInventoryItem> neus_inventory, ProductCatalog catalog) {
		this.svs_inventory = svs_inventory;
		this.as_inventory = as_inventory;
		this.neus_inventory = neus_inventory;
		this.catalog = catalog;
	}

	@Override
	public void initialize() {
		// Iterate over ProductCatalog and save the items to the inventory
		catalog.findByCategory("SuedvorstadtIngredient").forEach(ingredient -> {
				svs_inventory.save(new UniqueInventoryItem(ingredient, Quantity.of(10, ingredient.getMetric())));
		});
		catalog.findByCategory("AltstadtIngredient").forEach(ingredient -> {
				as_inventory.save(new UniqueInventoryItem(ingredient, Quantity.of(10, ingredient.getMetric())));
		});
		catalog.findByCategory("NeustadtIngredient").forEach(ingredient -> {
				neus_inventory.save(new UniqueInventoryItem(ingredient, Quantity.of(10, ingredient.getMetric())));
		});
		System.out.println(catalog.findByCategory("NeustadtIngredient").toList());
		neus_inventory.findAll().forEach(item -> System.out.println(item.getProduct().getName()));
	}
}
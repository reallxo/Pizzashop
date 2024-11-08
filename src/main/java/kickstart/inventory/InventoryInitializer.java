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

@Component
@Order(20)
class InventoryInitializer implements DataInitializer{

	private final UniqueInventory<UniqueInventoryItem> inventory;

	InventoryInitializer(UniqueInventory<UniqueInventoryItem> inventory) {
		this.inventory = inventory;
	}
	@Override
	public void initialize() {
		//initialize ingredients
		inventory.save(new UniqueInventoryItem(new Ingredient("Salami", Money.of(1, EURO), Metric.KILOGRAM), Quantity.of(10, Metric.KILOGRAM)));
		inventory.save(new UniqueInventoryItem(new Ingredient("Schinken", Money.of(1.5, EURO), Metric.KILOGRAM), Quantity.of(10, Metric.KILOGRAM)));
		inventory.save(new UniqueInventoryItem(new Ingredient("Käse", Money.of(2, EURO), Metric.KILOGRAM), Quantity.of(10, Metric.KILOGRAM)));
		inventory.save(new UniqueInventoryItem(new Ingredient("Teig", Money.of(3, EURO), Metric.KILOGRAM), Quantity.of(10, Metric.KILOGRAM)));
		inventory.save(new UniqueInventoryItem(new Ingredient("Salat", Money.of(2.5, EURO), Metric.UNIT), Quantity.of(10, Metric.UNIT)));
		inventory.save(new UniqueInventoryItem(new Ingredient("Wasser", Money.of(1, EURO), Metric.LITER), Quantity.of(10, Metric.LITER)));
		inventory.save(new UniqueInventoryItem(new Ingredient("Cola", Money.of(2, EURO), Metric.LITER), Quantity.of(10, Metric.LITER)));
		System.out.println("Inventory initialized");
	}
}
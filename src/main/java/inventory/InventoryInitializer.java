package inventory;

import static org.salespointframework.core.Currencies.*;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.quantity.Metric;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.quantity.Quantity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
public class InventoryInitializer implements DataInitializer{

	private final UniqueInventory<ingredient> inventory;

	public InventoryInitializer(UniqueInventory<ingredient> inventory) {
		this.inventory = inventory;
	}
	@Override
	public void initialize() {
		//initialize ingredients
		inventory.save(new ingredient(new Product("Salami", Money.of(1, EURO), Metric.KILOGRAM), Quantity.of(10)));
		inventory.save(new ingredient(new Product("Schinken", Money.of(1.5, EURO), Metric.KILOGRAM), Quantity.of(10)));
		inventory.save(new ingredient(new Product("Käse", Money.of(2, EURO), Metric.KILOGRAM), Quantity.of(10)));
		inventory.save(new ingredient(new Product("Teig", Money.of(3, EURO), Metric.KILOGRAM), Quantity.of(10)));
		inventory.save(new ingredient(new Product("Salat", Money.of(2.5, EURO), Metric.UNIT), Quantity.of(10)));
		inventory.save(new ingredient(new Product("Wasser", Money.of(1, EURO), Metric.LITER), Quantity.of(10)));
		inventory.save(new ingredient(new Product("Cola", Money.of(2, EURO), Metric.LITER), Quantity.of(10)));
	}
}
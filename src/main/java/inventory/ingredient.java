package inventory;

import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;

public class ingredient extends UniqueInventoryItem {
	public ingredient(Product product, Quantity quantity) {
		super(product, quantity);
	}
}
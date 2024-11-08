package inventory;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InventoryController {
	private final UniqueInventory<UniqueInventoryItem> inventory;

	InventoryController(UniqueInventory<UniqueInventoryItem> inventory) {this.inventory = inventory;}

	public void reduceQuantity(UniqueInventoryItem item, int quantity) {
		item.decreaseQuantity(Quantity.of(quantity));
	}
	public void increaseQuantity(UniqueInventoryItem item, int quantity) {
		item.increaseQuantity(Quantity.of(quantity));
	}
	@GetMapping("/inventory")
	String inventory(Model model) {

		model.addAttribute("inventory", inventory.findAll());

		return "inventory";
	}
}
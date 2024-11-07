package inventory;

import inventory.ingredient;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InventoryController {
	private final UniqueInventory<ingredient> inventory;

	InventoryController(UniqueInventory<ingredient> inventory) {this.inventory = inventory;}

	public void reduceQuantity(ingredient ingredient, int quantity) {
		ingredient.decreaseQuantity(Quantity.of(quantity));
	}
	public void increaseQuantity(ingredient ingredient, int quantity) {
		ingredient.increaseQuantity(Quantity.of(quantity));
	}
	@GetMapping("/inventory")
	String inventory(Model model) {

		model.addAttribute("inventory", inventory.findAll());

		return "inventory";
	}
}
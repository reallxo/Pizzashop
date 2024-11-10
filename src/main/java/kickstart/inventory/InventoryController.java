package kickstart.inventory;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class InventoryController {
	private final UniqueInventory<UniqueInventoryItem> inventory;

	@Autowired
	InventoryController(UniqueInventory<UniqueInventoryItem> inventory) {this.inventory = inventory;}

	@GetMapping("/inventory")
	String inventory(Model model) {

		model.addAttribute("inventory", inventory.findAll());
		System.out.println("inventory created");

		return "inventory";
	}
}
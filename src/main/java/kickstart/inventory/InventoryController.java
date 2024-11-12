package kickstart.inventory;

import org.salespointframework.inventory.InventoryItem;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class InventoryController {
	private final UniqueInventory<UniqueInventoryItem> inventory;

	InventoryController(UniqueInventory<UniqueInventoryItem> inventory) {this.inventory = inventory;}

	@GetMapping("/inventory")
	@PreAuthorize("hasRole('BOSS')")
	String inventory(Model model) {

		model.addAttribute("inventory", inventory.findAll());
		System.out.println("inventory created");

		return "inventory";
	}
	@PostMapping("/inventory")
	public String addToStock(@RequestParam int addedQuantity, @RequestParam("id") UniqueInventoryItem.InventoryItemIdentifier id, Model model) {
		inventory.findById(id).ifPresent(value -> {
			value.increaseQuantity(Quantity.of(addedQuantity, value.getQuantity().getMetric()));
			inventory.save(value);
		});
		model.addAttribute("inventory", inventory.findAll());
		return "inventory";
	}
}
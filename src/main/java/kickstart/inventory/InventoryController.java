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

import kickstart.customer.CustomerManagement;
import kickstart.customer.Customer.Location;
import kickstart.catalog.ProductCatalog;

@Controller
class InventoryController {
	private final UniqueInventory<UniqueInventoryItem> svs_inventory;
	private final UniqueInventory<UniqueInventoryItem> as_inventory;
	private final UniqueInventory<UniqueInventoryItem> neus_inventory;
	private final CustomerManagement customerManagement;

	InventoryController(UniqueInventory<UniqueInventoryItem> svs_inventory, UniqueInventory<UniqueInventoryItem> as_inventory, UniqueInventory<UniqueInventoryItem> neus_inventory, CustomerManagement customerManagement) {
		this.svs_inventory = svs_inventory;
		this.as_inventory = as_inventory;
		this.neus_inventory = neus_inventory;
		this.customerManagement = customerManagement;
	}
	@GetMapping("/inventory")
	@PreAuthorize("hasRole('BOSS')")
	String inventory(Model model) {

		if (customerManagement.getCurrentSession().getLocation() != null) {

			switch (customerManagement.getCurrentSession().getLocation().toString()) {
				case "Suedvorstadt":
					model.addAttribute("inventory", svs_inventory);
					break;
				case "Altstadt":
					model.addAttribute("inventory", as_inventory);
					break;
				case "Neustadt":
					model.addAttribute("inventory", neus_inventory);
					break;
			}
		}
		return "inventory";
	}
	@PostMapping("/inventory")
	public String addToStock(@RequestParam("inventory") UniqueInventory<UniqueInventoryItem> inventory, @RequestParam int addedQuantity, @RequestParam("id") UniqueInventoryItem.InventoryItemIdentifier id, Model model) {
		inventory.findById(id).ifPresent(value -> {
			value.increaseQuantity(Quantity.of(addedQuantity, value.getQuantity().getMetric()));
			inventory.save(value);
		});
		model.addAttribute("inventory", inventory.findAll());
		return "inventory";
	}
}
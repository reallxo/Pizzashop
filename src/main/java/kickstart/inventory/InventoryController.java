package kickstart.inventory;

import org.salespointframework.inventory.InventoryItem;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import kickstart.customer.CustomerManagement;
import kickstart.customer.Customer.Location;
import kickstart.catalog.ProductCatalog;

import java.util.ArrayList;
import java.util.List;

@Controller
class InventoryController {

	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final CustomerManagement customerManagement;
	private final ProductCatalog catalog;

	InventoryController(UniqueInventory<UniqueInventoryItem> inventory, ProductCatalog catalog,
			CustomerManagement customerManagement) {
		this.catalog = catalog;
		this.inventory = inventory;
		this.customerManagement = customerManagement;
	}

	@GetMapping("/inventory")
	@PreAuthorize("hasAnyRole('BOSS', 'STAFF')")
	String inventory(Model model) {
		if (customerManagement.getCurrentSession().getLocation() == null) {
			return "welcome";
		}
		model.addAttribute("inventory", getBranchInventory());
		model.addAttribute("branch", customerManagement.getCurrentSession().getLocation().toString());
		return "inventory";
	}

	@PostMapping("/inventory")
	public String addToStock(@RequestParam int addedQuantity,
			@RequestParam("id") UniqueInventoryItem.InventoryItemIdentifier id, Model model) {
		inventory.findById(id).ifPresent(value -> {
			value.increaseQuantity(Quantity.of(addedQuantity, value.getQuantity().getMetric()));
			inventory.save(value);
		});
		model.addAttribute("inventory", getBranchInventory());
		return "inventory";
	}

	@Transactional
	protected List<UniqueInventoryItem> getBranchInventory() {
		List<UniqueInventoryItem> branchInventoryItems = new ArrayList<>();
		if (customerManagement.getCurrentSession().getLocation() != null) {
			switch (customerManagement.getCurrentSession().getLocation().toString()) {
				case "Suedvorstadt":
					catalog.findByCategory("SuedvorstadtIngredient")
							.forEach(item -> inventory.findByProduct(item).ifPresent(branchInventoryItems::add));
					break;
				case "Altstadt":
					catalog.findByCategory("AltstadtIngredient")
							.forEach(item -> inventory.findByProduct(item).ifPresent(branchInventoryItems::add));
					break;
				case "Neustadt":
					catalog.findByCategory("NeustadtIngredient")
							.forEach(item -> inventory.findByProduct(item).ifPresent(branchInventoryItems::add));
					break;
			}
		}
		return branchInventoryItems;
	}
}
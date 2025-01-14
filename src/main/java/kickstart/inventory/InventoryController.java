package kickstart.inventory;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import kickstart.customer.CustomerManagement;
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
	String inventory(Model model, RedirectAttributes redirectAttrs) {
		if (customerManagement.getCurrentSession().getLocation() == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:inventory");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:";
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
		return "redirect:inventory";
	}

	protected List<UniqueInventoryItem> getBranchInventory() {
		List<UniqueInventoryItem> branchInventoryItems = new ArrayList<>();
		if (customerManagement.getCurrentSession().getLocation() != null) {
			catalog.findByCategory(customerManagement.getCurrentSession().getLocation().toString() + "Ingredient")
					.forEach(item -> inventory.findByProduct(item).ifPresent(branchInventoryItems::add));
		}
		return branchInventoryItems;
	}
}
package kickstart.order;

import kickstart.catalog.DisplayItem;
import org.javamoney.moneta.Money;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.quantity.Metric;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.money.MonetaryAmount;
import java.net.DatagramSocket;

import static org.salespointframework.core.Currencies.EURO;

@Controller
@SessionAttributes("cart")
public class CartController {

	UniqueInventory<UniqueInventoryItem> inventory;

	@ModelAttribute("cart")
	public Cart initializeCart() {
		return new Cart();
	}

	public CartController(UniqueInventory<UniqueInventoryItem> inventory) {
		this.inventory = inventory;
	}

	@PostMapping("/cart")
	public String addToCart(@RequestParam("item") String product, @ModelAttribute Cart cart) {
		//cart.addOrUpdateItem(product, 1);
		return "redirect:/cart";
	}

	@GetMapping("/cart")
	public String showCart(Model model) {
		return "cart";
	}

	@GetMapping("/test")
	public String test(Model model) {
		DisplayItem testItem1 = new DisplayItem("Pizza 1", Money.of(2, EURO), Metric.UNIT);
		DisplayItem testItem2 = new DisplayItem("Pizza 2", Money.of(2, EURO), Metric.UNIT);
		DisplayItem testItem3 = new DisplayItem("Pizza 3", Money.of(2, EURO), Metric.UNIT);
		model.addAttribute("testItem1", testItem1);
		model.addAttribute("testItem2", testItem2);
		model.addAttribute("testItem3", testItem3);
		return "test";
	}
}



package kickstart.order;

import kickstart.catalog.CatalogItem;
import kickstart.catalog.DisplayItem;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.quantity.Metric;
import org.salespointframework.quantity.QQuantity;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.money.MonetaryAmount;
import java.net.DatagramSocket;

import static org.salespointframework.core.Currencies.EURO;

@Controller
@SessionAttributes("cart")
public class CartController {

	private final Catalog catalog;
	UniqueInventory<UniqueInventoryItem> inventory;

	@ModelAttribute("cart")
	public Cart initializeCart() {
		return new Cart();
	}

	public CartController(UniqueInventory<UniqueInventoryItem> inventory, @Qualifier("catalog") Catalog catalog) {
		this.inventory = inventory;
		this.catalog = catalog;
	}

	@PostMapping("/add")
	public String addToCart(@RequestParam("item")CatalogItem item, @ModelAttribute Cart cart) {
		var product = cart.stream()
			.filter(p -> p.getProduct().equals(item))
			.findFirst();
		if(product.isPresent()) {
			Quantity newQuantity = cart.getQuantity(item).add(Quantity.of(1));
			cart.addOrUpdateItem(item, newQuantity);
		}else {
			cart.addOrUpdateItem(item, Quantity.of(1));
		}
		return "redirect:/test";
	}

	@PostMapping("/cart")
	public String removeFromCart(@RequestParam("item")String cartItemId, @RequestParam Product product, @ModelAttribute Cart cart) {
		Quantity updatedQuantity = cart.getQuantity(product).subtract(Quantity.of(1));
		cart.removeItem(cartItemId);
		if(!updatedQuantity.equals(Quantity.of(0))) {
			cart.addOrUpdateItem(product, updatedQuantity);
		}
		return("redirect:/cart");
	}

	@GetMapping("/cart")
	public String showCart(Model model, @ModelAttribute Cart cart) {
		model.addAttribute("cart", cart);
		MonetaryAmount totalPrice = Money.of(0, EURO);
		for (CartItem item : cart) {
			totalPrice = totalPrice.multiply(item.getQuantity().getAmount());
		}
		model.addAttribute("sum", totalPrice);
		return "cart";
	}

	@GetMapping("/test")
	public String test(Model model) {
		Streamable<DisplayItem> products = catalog.findAll().filter(p -> p instanceof DisplayItem);
		model.addAttribute("products", products);
		return "test";
	}
}



package kickstart.order;

import kickstart.catalog.CatalogItem;
import kickstart.catalog.DisplayItem;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.*;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Metric;
import org.salespointframework.quantity.QQuantity;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.beans.factory.annotation.Qualifier;

import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.money.MonetaryAmount;
import java.net.DatagramSocket;
import java.sql.SQLOutput;
import java.util.*;

import static org.salespointframework.core.Currencies.EURO;

@Controller
@SessionAttributes("cart")
public class CartController {

	private final OrderManagement<Order> orderManagement;
	private final Catalog catalog;
	UniqueInventory<UniqueInventoryItem> inventory;
	private final OrderService orderService;

	@ModelAttribute("cart")
	public Cart initializeCart() {
		return new Cart();
	}

	public CartController(OrderManagement<Order> orderManagement, UniqueInventory<UniqueInventoryItem> inventory, @Qualifier("catalog") Catalog catalog, OrderService orderService) {
		this.orderManagement = orderManagement;
		this.inventory = inventory;
		this.catalog = catalog;
		this.orderService = orderService;
	}

	@PostMapping("/add")
	public String addToCart(@RequestParam("item") CatalogItem item, @ModelAttribute Cart cart) {
		cart.addOrUpdateItem(item, Quantity.of(1));
		return "redirect:/catalog";
	}

	@PostMapping("/cart")
	public String removeFromCart(@RequestParam("item") String cartItemId, /*@RequestParam Product product,*/
			@ModelAttribute Cart cart) {
		/*
		Quantity updatedQuantity = cart.getQuantity(product).subtract(Quantity.of(1));
		cart.removeItem(cartItemId);
		if (!updatedQuantity.equals(Quantity.of(0))) {
			cart.addOrUpdateItem(product, updatedQuantity);
		}
		*/
		Product product = cart.getItem(cartItemId).get().getProduct();
		cart.addOrUpdateItem(product, -1);
		
		return ("redirect:/cart");
	}

	@GetMapping("/checkout")
	@PreAuthorize("hasAnyRole('BOSS','STAFF','CUSTOMER')")
	public String buy(@ModelAttribute Cart cart) {
		return "checkout";
	}

	@PostMapping("/stepbeforecheckout")
	public String processCheckout(@ModelAttribute Cart cart, @LoggedIn UserAccount userAccount) {
		// Reduce inventory quantity
		cart.forEach(cartItem -> {
			CatalogItem catalogItem = (CatalogItem) cartItem.getProduct();
			catalogItem.getIngredients().keySet().forEach(ingredient -> {
				Quantity ingredientAmount = catalogItem.getIngredients().get(ingredient)
						.times(cartItem.getQuantity().getAmount().intValue());
				// Catch inventory insufficient quantity
				if (!inventory.findByProduct(ingredient).get().getQuantity().isGreaterThanOrEqualTo(ingredientAmount)) {
					return;
				}
				inventory.findByProduct(ingredient).get().decreaseQuantity(ingredientAmount);
			});
		});

		var order = new Order(userAccount.getId(), Cash.CASH);

		cart.addItemsTo(order);
		orderManagement.payOrder(order);
		cart.clear();
		orderService.addOrder(order);
		return "redirect:/checkout";
	}

	@GetMapping("/cart")
	@PreAuthorize("hasAnyRole('BOSS','STAFF','CUSTOMER')")
	public String showCart(Model model, @ModelAttribute Cart cart) {
		model.addAttribute("cart", cart);
		MonetaryAmount totalPrice = Money.of(0, EURO);
		for (CartItem item : cart) {
			totalPrice = totalPrice.multiply(item.getQuantity().getAmount());
		}
		model.addAttribute("sum", totalPrice);
		return "cart";
	}
}
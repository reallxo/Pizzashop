package kickstart.order;

import kickstart.catalog.CatalogItem;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.*;
import org.salespointframework.payment.Cash;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.beans.factory.annotation.Qualifier;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.money.MonetaryAmount;

import static org.salespointframework.core.Currencies.EURO;

@Controller
@SessionAttributes("cart")
public class CartController {

	private final OrderManagement<OrderEntity> orderManagement;
	private static int orderCount = 0;

	private final Catalog catalog;
	private final CustomerManagement customerManagement;
	UniqueInventory<UniqueInventoryItem> inventory;
	private final OrderService orderService;

	@ModelAttribute("cart")
	public Cart initializeCart() {
		return new Cart();
	}

	public CartController(OrderManagement<OrderEntity> orderManagement,
						  UniqueInventory<UniqueInventoryItem> inventory, @Qualifier("catalog") Catalog catalog, OrderService orderService, CustomerManagement customerManagement) {
		this.orderManagement = orderManagement;
		this.inventory = inventory;
		this.catalog = catalog;
		this.orderService = orderService;
		this.customerManagement = customerManagement;
	}

	@PostMapping("/addSet")
	public String addSet(Model model, @ModelAttribute Cart cart) {
		if(customerManagement.getCurrentSession().getLocation() != null) {
			switch(customerManagement.getCurrentSession().getLocation().toString()) {
				case ("Suedvorstadt"):
					catalog.findByCategory("SuedvorstadtSet").forEach(item -> cart.addOrUpdateItem((Product) item, Quantity.of(1)));
					break;
				case ("Altstadt"):
					catalog.findByCategory("AltstadtSet").forEach(item -> cart.addOrUpdateItem((Product) item, Quantity.of(1)));
					break;
				case ("Neustadt"):
					catalog.findByCategory("NeustadtSet").forEach(item -> cart.addOrUpdateItem((Product) item, Quantity.of(1)));
					System.out.println(catalog.findByName("NeustadtSet").toSet());
					break;
			}
		}
		model.addAttribute("cart", cart);
		return "redirect:/cart";
	}
	@PostMapping("/add")
	public String addToCart(@RequestParam("item") CatalogItem item, @ModelAttribute Cart cart) {
		cart.addOrUpdateItem(item, Quantity.of(1));
		return "redirect:/catalog";
	}

	@PostMapping("/cart")
	public String removeFromCart(@RequestParam("item") String cartItemId, /*@RequestParam Product product,*/
			@ModelAttribute Cart cart) {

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
	public String processCheckout(@ModelAttribute Cart cart, @LoggedIn UserAccount userAccount, @RequestParam("deliveryOption") String deliveryOption) {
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

		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if(location == null) {
			return "welcome";
		}
		boolean isPickup = "pickup".equals(deliveryOption); // Abholen oder Liefern

		OrderEntity order = new OrderEntity(userAccount.getId(), Cash.CASH, orderCount, isPickup, location);

		cart.addItemsTo(order);
		orderManagement.payOrder(order);
		order.pay();
		cart.clear();
		orderService.addOrder(order);
		orderCount++;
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
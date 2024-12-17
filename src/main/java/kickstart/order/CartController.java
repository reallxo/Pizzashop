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
	UniqueInventory<UniqueInventoryItem> inventory;
	private final OrderService orderService;
	private final CustomerManagement customerManagement;

	@ModelAttribute("cart")
	public Cart initializeCart() {
		return new Cart();
	}

	public CartController(OrderManagement<OrderEntity> orderManagement,
			UniqueInventory<UniqueInventoryItem> inventory, @Qualifier Catalog catalog, OrderService orderService,
			CustomerManagement customerManagement) {

		this.orderManagement = orderManagement;
		this.inventory = inventory;
		this.catalog = catalog;
		this.orderService = orderService;
		this.customerManagement = customerManagement;
	}

	@PostMapping("/addSet")
	public String addSet(Model model, @ModelAttribute Cart cart) {
		if (customerManagement.getCurrentSession().getLocation() != null) {
			switch (customerManagement.getCurrentSession().getLocation().toString()) {
				case ("Suedvorstadt"):
					catalog.findByCategory("SuedvorstadtSet")
							.forEach(item -> cart.addOrUpdateItem((Product) item, Quantity.of(1)));
					break;
				case ("Altstadt"):
					catalog.findByCategory("AltstadtSet")
							.forEach(item -> cart.addOrUpdateItem((Product) item, Quantity.of(1)));
					break;
				case ("Neustadt"):
					catalog.findByCategory("NeustadtSet")
							.forEach(item -> cart.addOrUpdateItem((Product) item, Quantity.of(1)));
					System.out.println(catalog.findByName("NeustadtSet").toSet());
					break;
			}
		}
		model.addAttribute("cart", cart);
		return "redirect:/cart";
	}

	/**
	 * This method takes a {@link CatalogItem]} and adds it to the user's
	 * {@link Cart} with a quantity of 1
	 * 
	 * @param item The {@link CatalogItem]} to be added to the cart
	 * @param cart The {@link Cart} object to which the item should be added or
	 *             updated
	 */
	@PostMapping("/add")
	public String addToCart(@RequestParam("item") CatalogItem item, @ModelAttribute Cart cart) {
		cart.addOrUpdateItem(item, Quantity.of(1));
		return "redirect:/catalog";
	}

	/**
	 * Removes an item from the {@link Cart} or decreases its quantity
	 * 
	 * @param cartItemId The ID of the item to be removed from the cart
	 * @param cart       The {@link Cart} object from which the item should be
	 *                   removed or its quantity decreased
	 */
	@PostMapping("/cart")
	public String removeFromCart(@RequestParam("item") String cartItemId, @ModelAttribute Cart cart) {

		Product product = cart.getItem(cartItemId).get().getProduct();
		cart.addOrUpdateItem(product, -1);

		return ("redirect:/cart");
	}

	/**
	 * Displays the checkout page and shows the current order status for the user
	 * Retrieves the current session's customer and user account information
	 * then finds the corresponding order
	 * Depending on whether the order is completed or not, it retrieves the correct
	 * {@link OrderStatus}
	 */
	@GetMapping("/checkout")
	public String buy(Model model) {
		OrderStatus orderstatus = null;
		var x = customerManagement.getCurrentSession().getCustomer().getUserAccount().getId().toString();
		if (orderService.findOrder(x) == null) {
			OrderEntity order = orderService.findCompletedOrder(x);
			orderstatus = order.getCurrentOrderStatus();
		} else {
			OrderEntity order = orderService.findOrder(x);
			orderstatus = order.getCurrentOrderStatus();
		}
		model.addAttribute("orderStatus", orderstatus);
		return "checkout";
	}

	/**
	 * Processes the checkout process by updating the inventory and creating a new
	 * order
	 * This method iterates over the items in the cart, calculates the required
	 * ingredients based on the quantity,
	 * and checks if the inventory has sufficient stock. If sufficient stock is
	 * available, the inventory is updated
	 * A new order is then created with the user's account, chosen delivery option
	 * (pickup or delivery), and items from the cart
	 * The order is then paid, and the cart is cleared
	 * 
	 * @param cart           The {@link Cart} object containing the items to be
	 *                       processed
	 * @param userAccount    userAccount The logged-in user's account
	 * @param deliveryOption The chosen delivery option ("pickup" or "delivery")
	 */
	@PostMapping("/processbeforecheckout")
	public String processCheckout(@ModelAttribute Cart cart, @LoggedIn UserAccount userAccount,
			@RequestParam("deliveryOption") String deliveryOption) {
		cart.forEach(cartItem -> {
			CatalogItem catalogItem = (CatalogItem) cartItem.getProduct();
			catalogItem.getIngredients().keySet().forEach(ingredient -> {
				Quantity ingredientAmount = catalogItem.getIngredients().get(ingredient)
						.times(cartItem.getQuantity().getAmount().intValue());
				if (!inventory.findByProduct(ingredient).get().getQuantity().isGreaterThanOrEqualTo(ingredientAmount)) {
					return;
				}
				inventory.findByProduct(ingredient).get().decreaseQuantity(ingredientAmount);
			});
		});

		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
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

	/**
	 * Displays the cart with its items and total price
	 * This method retrieves the current cart object from the model and calculates
	 * the total price
	 * 
	 * @param cart The {@link Cart} object containing the items to be displayed.
	 */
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
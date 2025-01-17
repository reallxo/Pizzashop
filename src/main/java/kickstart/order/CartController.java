package kickstart.order;

import ch.qos.logback.core.net.SyslogOutputStream;
import kickstart.catalog.CatalogItem;
import kickstart.catalog.ProductCatalog;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.*;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Metric;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreFilter;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.querydsl.core.types.Order;

import javax.money.MonetaryAmount;

import static org.salespointframework.core.Currencies.EURO;

import java.util.Iterator;
import java.util.Objects;

@Controller
@SessionAttributes("cart")
public class CartController {

	private final OrderManagement<OrderEntity> orderManagement;
	private static int orderCount = 0;

	private final ProductCatalog catalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;
	private final OrderService orderService;
	private final CustomerManagement customerManagement;

	@ModelAttribute("cart")
	public Cart initializeCart() {
		return new Cart();
	}

	public CartController(OrderManagement<OrderEntity> orderManagement,
			UniqueInventory<UniqueInventoryItem> inventory, ProductCatalog catalog, OrderService orderService,
			CustomerManagement customerManagement) {

		this.orderManagement = orderManagement;
		this.inventory = inventory;
		this.catalog = catalog;
		this.orderService = orderService;
		this.customerManagement = customerManagement;
	}

	/**
	 * This method takes the corresponding set and adds it to the user's
	 * {@link Cart} with a quantity of 1
	 * The cart showed in the model is also refreshed
	 *
	 * @param cart The {@link Cart} object to which the item should be added or
	 *             updated
	 */
	@PostMapping("/addSet")
	public String addSet(Model model, @ModelAttribute Cart cart, RedirectAttributes redirectAttrs) {
		// Idk how somemight might get here, but just in case
		if (customerManagement.getCurrentSession().getLocation() == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:cart");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:";
		}
		if (cart.isEmpty()) {
			redirectAttrs.addAttribute("addSetFirst", true);
			return "redirect:/cart";
		}
		Product set = catalog.findItemByName(
				String.format("%sSet", customerManagement.getCurrentSession().getLocation().toString()));
		cart.addOrUpdateItem(set, Quantity.of(1));
		model.addAttribute("cart", cart);

		return "redirect:/cart";
	}

	/**
	 * This method takes a {@link CatalogItem]} which always is a free drink,
	 * this is then added to the user's {@link Cart} with a quantity of 1
	 *
	 * @param item The {@link CatalogItem]} to be added to the cart
	 * @param cart The {@link Cart} object to which the item should be added or
	 *             updated
	 *
	 */
	@PostMapping("/addFreeDrink")
	public String addFreeDrink(@RequestParam("item") CatalogItem item, @ModelAttribute Cart cart) {
		cart.addOrUpdateItem(item, Quantity.of(1));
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
	public String addToCart(@RequestParam("item") CatalogItem item, @ModelAttribute Cart cart,
			RedirectAttributes redirectAttr) {
		if (customerManagement != null && customerManagement.getCurrentSession().getCustomer() == null) {
			return "redirect:login";
		}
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
	 * Updates the delivery option for the current {@link Cart}
	 * Recalculates the total price based on the selected delivery option and
	 * applies a discount if applicable
	 * Adds the updated total price and the delivery option to the redirect
	 * attributes
	 *
	 * @param deliveryOption     The selected delivery option.
	 * @param redirectAttributes Flash attributes to carry data to the redirected
	 *                           view
	 * @param cart               The current {@link Cart} containing items and
	 *                           prices
	 */
	@PostMapping("/updateDeliveryOption")
	public String updateDeliveryOption(
			@RequestParam("deliveryOption") String deliveryOption, RedirectAttributes redirectAttributes,
			Model model, @ModelAttribute Cart cart) {

		MonetaryAmount ssetprice;

		for (CartItem item : cart) {
			if (item.getProductName().contains("Set")) {
				ssetprice = item.getPrice();
				redirectAttributes.addFlashAttribute("totalprice",
						cart.getPrice().subtract(ssetprice).multiply(0.9).add(ssetprice));
			} else {
				redirectAttributes.addFlashAttribute("totalprice", cart.getPrice().multiply(0.9));
			}
		}
		redirectAttributes.addFlashAttribute("deliveryOption", deliveryOption);
		return "redirect:/cart";
	}

	/**
	 * Displays the checkout page and shows the current order status for the user
	 * Retrieves the current session's customer and user account information
	 * then finds the corresponding order
	 * Depending on whether the order is completed or not, it retrieves the correct
	 * {@link OrderStatus}
	 */
	@GetMapping("/checkout")
	@PreAuthorize("hasAnyRole('BOSS','STAFF','CUSTOMER')")
	public String buy(Model model) {
		OrderStatus orderstatus = null;
		var x = customerManagement.getCurrentSession().getCustomer().getUserAccount().getId().toString();

		OrderEntity order = orderService.findOrder(x);

		OrderEntity lastMatchingOrder = null;

		for (OrderEntity curOrder : orderService.getOrders()) {
			String userId;
			try {
				userId = curOrder.getUserAccountIdentifier().toString();
			} catch (NullPointerException e) {
				continue;
			}
			if (userId.equals(x)) {
				lastMatchingOrder = curOrder;
			}
		}

		if (lastMatchingOrder == null) {

			for (OrderEntity curOrder : orderService.getCompletedOrders()) {
				String userId;
				try {
					userId = curOrder.getUserAccountIdentifier().toString();
				} catch (NullPointerException e) {
					continue;
				}
				if (userId.equals(x)) {
					lastMatchingOrder = curOrder;
				}
			}
		}

		if (lastMatchingOrder != null) {
			order = lastMatchingOrder;
		} else {
			return "redirect:";
		}

		MonetaryAmount totalprice = null;

		MonetaryAmount ssetprice;

		for (OrderLine orderline : order.getOrderLines()) {
			if (orderline.getProductName().contains("Set")) {
				ssetprice = orderline.getPrice();
				totalprice = order.getTotal().subtract(ssetprice).multiply(0.9).add(ssetprice);
			} else {
				totalprice = order.getTotal().multiply(0.9);
			}
		}
		if (order.isWillBePickedUp()) {
			model.addAttribute("totalprice", totalprice);
		} else {
			model.addAttribute("totalprice", order.getTotal());
		}
		model.addAttribute("order", order);
		model.addAttribute("customer", customerManagement.getCurrentSession().getCustomer());
		model.addAttribute("useraccount", customerManagement.getCurrentSession().getCustomer().getUserAccount());
		model.addAttribute("orderStatus", orderstatus);
		model.addAttribute("orderStatusIsPaid", orderstatus == OrderStatus.PAID);
		model.addAttribute("catalog", catalog);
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
			@RequestParam("deliveryOption") String deliveryOption, RedirectAttributes redirectAttrs) {
		// Check if inventory has enough ingredients
		if(redirectAttrs.getFlashAttributes().containsKey("inventoryMsg")){
			redirectAttrs.addFlashAttribute("inventoryMsg");
		}
		for (Iterator<CartItem> cartIter = cart.iterator(); cartIter.hasNext();) {
			CartItem cartItem = cartIter.next();
			CatalogItem catalogItem = (CatalogItem) cartItem.getProduct();
			for (CatalogItem ingredient : catalogItem.getIngredients().keySet()) {
				Quantity ingredientAmount = catalogItem.getIngredients().get(ingredient)
						.times(cartItem.getQuantity().getAmount().intValue());
				if (!inventory.findByProduct(ingredient).get().getQuantity()
						.isGreaterThanOrEqualTo(ingredientAmount)) {
					// not enough ingredients
					// does nothing silently
					redirectAttrs.addFlashAttribute("inventoryMsg", true);
					return "redirect:cart";
				}
				// this might cause the ingredients to be partially decreased when
				// there are not enough items in the inventory, but hasnt happend yet
				inventory.findByProduct(ingredient).get().decreaseQuantity(ingredientAmount);
			}
		}

		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:cart");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:";
		}
		boolean isPickup = "pickup".equals(deliveryOption); // Abholen oder Liefern

		OrderEntity order = new OrderEntity(userAccount.getId(), Cash.CASH, orderCount, isPickup, location);

		cart.addItemsTo(order);
		orderManagement.payOrder(order);
		order.pay(cart.stream().toList());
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
	public String showCart(Model model, @ModelAttribute Cart cart, RedirectAttributes redirectAttrs) {
		if (cart.isEmpty()) {
			redirectAttrs.addAttribute("cartEmpty", true);
			return "redirect:catalog";
		}
		model.addAttribute("cart", cart);
		boolean gratis = true;
		for (CartItem item : cart) {
			if (item.getProductName().contains("Set") && cart.get().count() == 1) {
				redirectAttrs.addAttribute("addSetFirst", true);
				return "redirect:catalog";
			}
			if (item.getProductName().contains("Gratis")) {
				gratis = false;
				if (cart.getPrice().isLessThan(Money.of(30, EURO))) {
					cart.removeItem(item.getId());
					redirectAttrs.addAttribute("freeDrinkRemoved", true);
					return "redirect:cart";
				}
			}
		}

		if (cart.getPrice().isGreaterThanOrEqualTo(Money.of(30, EURO)) && gratis) {
			model.addAttribute("gratis", true);
			model.addAttribute("gratisdrinks",
					catalog.findByCategory(customerManagement.getCurrentSession().getLocation() + "GratisDrinks"));
		} else {
			model.addAttribute("gratis", false);
		}

		MonetaryAmount ssetprice;

		for (CartItem item : cart) {
			if (item.getProductName().contains("Set")) {
				ssetprice = item.getPrice();
				model.addAttribute("totalprice", cart.getPrice().subtract(ssetprice).multiply(0.9).add(ssetprice));
			} else {
				model.addAttribute("totalprice", cart.getPrice().multiply(0.9));
			}
		}

		return "cart";
	}
}
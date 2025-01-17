package kickstart.order;

import jakarta.servlet.http.HttpServletRequest;
import kickstart.catalog.CatalogItem;
import kickstart.catalog.ProductCatalog;
import kickstart.customer.Customer;
import kickstart.customer.CustomerManagement;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Order;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class OrderController {

	private final CustomerManagement customerManagement;
	private final OrderService orderService;
	private final ProductCatalog catalog;
	private final UniqueInventory<UniqueInventoryItem> inventory;

	public OrderController(CustomerManagement customerManagement,
			OrderService orderService, ProductCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory) {
		this.customerManagement = customerManagement;
		this.orderService = orderService;
		this.catalog = catalog;
		this.inventory = inventory;
	}

	/**
	 * Retrieves a list of incoming orders from the {@link OrderService}
	 * And displays all currently incoming orders for users with the 'BOSS' role
	 */
	@GetMapping("/incoming_orders")
	@PreAuthorize("hasAnyRole('BOSS', 'STAFF')")
	public String showIncomingOrders(Model model, RedirectAttributes redirectAttrs) {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:incoming_orders");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:";
		}
		List<OrderEntity> orders = orderService.getDisplayIncomingOrders(location);
		model.addAttribute("orders", orders);
		return "incomingorders";
	}

	/**
	 * Displays the canceled order page for the logged-in user
	 * Retrieves the user's completed order and its status, then adds the status to
	 * the model
	 *
	 * @param userAccount The logged-in user's account information
	 */
	@GetMapping("/canceled")
	@PreAuthorize("hasAnyRole('BOSS','STAFF','CUSTOMER')")
	public String canceled(Model model, @LoggedIn UserAccount userAccount) {
		String id = userAccount.getId().toString();
		OrderEntity order = orderService.findCompletedOrder(id);
		OrderStatus orderStatus = order.getCurrentOrderStatus();
		model.addAttribute("orderStatus", orderStatus);
		return "canceled";
	}

	/**
	 * Cancels an order if it has not yet been processed
	 * If the order status is {@link OrderStatus#PAID}, the order is moved to the
	 * list of completed orders,
	 * removed from the active orders, and marked as canceled
	 *
	 * @param userAccount The logged-in user's account information
	 */
	@PostMapping("cancel")
	public String cancelOrder(@LoggedIn UserAccount userAccount, Model model) {
		String id = userAccount.getId().toString();
		OrderEntity order = orderService.findOrder(id);
		if (order.getCurrentOrderStatus().equals(OrderStatus.PAID)) {
			orderService.completedOrders.add(order);
			orderService.orders.remove(order);
			order.setCanceled();
			return ("redirect:/canceled");
		}
		return ("redirect:/checkout");
	}

	/**
	 * Processes an order line based on the provided item
	 *
	 * @param item    The product ID to be processed
	 * @param request request The {@link HttpServletRequest} object used to set
	 *                request attributes
	 */
	@PostMapping("/process")
	public String processOrderLine(@RequestParam String item, HttpServletRequest request) {
		if (orderService.processOrderLine(item)) {
			request.setAttribute("pizzaId", item);
			return "forward:/ovens/process";
		}
		return "redirect:/incoming_orders";
	}

	/**
	 * Calls the {@link OrderService#moveAndFinalize(int, String)} method
	 * with the provided order number and order type
	 *
	 * @param orderNumber The number of the order to be finalized
	 * @param orderType   The type of the order (e.g., "delivery" or "pickup")
	 */
	@PostMapping("/finalize_order")
	public String finalizeOrder(Model model, @RequestParam("id") int orderNumber,
			@RequestParam("orderType") String orderType) {
		orderService.moveAndFinalize(orderNumber, orderType);
		return "redirect:/ready_orders";
	}

	/**
	 * Updates the status of a specific order to "in delivery" and redirects to the
	 * ready orders page
	 *
	 * @param orderNumber The number identifying the order to be updated
	 */
	@PostMapping("/start_Order_Delivery")
	public String startOrderDelivery(Model model, @RequestParam("id") int orderNumber) {
		OrderEntity movingOrder = null;
		for (OrderEntity order : orderService.orders) {
			if (order.getOrderNumber() == orderNumber) {
				movingOrder = order;

				break;
			}
		}
		movingOrder.setDelivery();
		return "redirect:/ready_orders";
	}

	/**
	 * Displays ready orders, separated into pickup and delivery categories
	 * Retrieves the list of orders that are ready for pickup and delivery using
	 * the {@link OrderService}
	 */
	@GetMapping("/ready_orders")
	@PreAuthorize("hasAnyRole('BOSS', 'STAFF')")
	public String readyOrders(Model model, RedirectAttributes redirectAttrs) {
		Customer.Location location = customerManagement.getCurrentSession().getLocation();
		if (location == null) {
			customerManagement.getCurrentSession().setRedirect("redirect:ready_orders");
			redirectAttrs.addAttribute("selectLocation", true);
			return "redirect:";
		}
		List<OrderEntity> deliveryOrders = orderService.filterDelivery(location);
		List<OrderEntity> pickUpOrders = orderService.filterPickup(location);

		model.addAttribute("pickUpOrders", pickUpOrders);
		model.addAttribute("deliveryOrders", deliveryOrders);
		model.addAttribute("READY", OrderStatus.READY);
		return "readyorders";
	}

	/**
	 * Displays the order history for users with the 'BOSS' role
	 * This method processes completed orders, matches each order's user account
	 * identifier
	 * with the corresponding customer, and creates a map of customers and their
	 * orders
	 */
	@GetMapping("/orderhistory")
	@PreAuthorize("hasAnyRole('BOSS', 'STAFF')")
	String orders(Model model) {
		List<OrderInformation> ordersWithoutOpenSets = new ArrayList<>();
		List<OrderInformation> ordersWithOpenSets = new ArrayList<>();

		orderService.completedOrders.forEach(order -> {
			if (order.getCurrentOrderStatus() != OrderStatus.CANCELLED) {
				customerManagement.findAll().forEach(customer -> {
					if (order.getUserAccountIdentifier().equals(customer.getUserAccount().getId())) {
						if (order.getBorrowedSet() == null) {
							ordersWithoutOpenSets.add(new OrderInformation(customer, order));
						} else {
							ordersWithOpenSets.add(new OrderInformation(customer, order));
						}
					}
				});
			}
		});

		model.addAttribute("ordersWithoutOpenSets", ordersWithoutOpenSets);
		model.addAttribute("ordersWithOpenSets", ordersWithOpenSets);
		return "orderhistory";
	}

	/**
	 * This post mapping is called when a customer returns a cutlery set
	 * they borrowed. This method then adds an offset to the corresponding
	 * orders monetary value in order to account for the returned
	 * cauton.
	 */
	@PostMapping("/returnborrowedset")
	public String returnBorrowedSet(@RequestParam("order") OrderEntity order) {
		orderService.completedOrders.forEach(foundOrder -> {
			if (foundOrder.equals(order)) {
				// Put returned sets back into inventory and set money offset in the order class
				// so that the revenue calculation is right
				CatalogItem product = catalog
						.findItemByName(String.format("Ingredient:%sSet", foundOrder.getLocation().toString()));
				UniqueInventoryItem inventoryItem = inventory.findByProduct(product).get();

				inventoryItem.increaseQuantity(
						Quantity.of(foundOrder.getBorrowedSet().getAmount(), inventoryItem.getQuantity().getMetric()));
				inventory.save(inventoryItem);

				foundOrder.setBias(inventoryItem.getProduct().getPrice()
						.multiply(foundOrder.getBorrowedSet().getAmount()).negate());

				// And mark the order as having no open sets
				foundOrder.setBorrowedSet(null);
			}
		});

		return "redirect:orderhistory";
	}

	/**
	 * Simple Information class to easily access properties of orders
	 * in the frontend.
	 */
	private class OrderInformation {
		@SuppressWarnings("unused")
		public Customer customerAccount;
		@SuppressWarnings("unused")
		public Order order;

		public OrderInformation(Customer customerAccount, Order order) {
			this.customerAccount = customerAccount;
			this.order = order;
		}

	}

}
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
	private final CustomerManagement customerManagement;
	private final OrderManagement<Order> orderManagement;
	private final Catalog catalog;
	UniqueInventory<UniqueInventoryItem> inventory;

	@ModelAttribute("cart")
	public Cart initializeCart() {
		return new Cart();
	}

	public CartController(OrderManagement<Order> orderManagement, UniqueInventory<UniqueInventoryItem> inventory, @Qualifier("catalog") Catalog catalog, CustomerManagement customerManagement) {
		this.orderManagement = orderManagement;
		this.inventory = inventory;
		this.catalog = catalog;
		this.customerManagement = customerManagement;
	}

	@PostMapping("/add")
	public String addToCart(@RequestParam("item")CatalogItem item, @ModelAttribute Cart cart) {
		cart.addOrUpdateItem(item, Quantity.of(1));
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

	@GetMapping("/checkout")
	public String buy(@ModelAttribute Cart cart, Model model) {


		return "checkout";
	}

	@PostMapping("/stepbeforecheckout")
	public String processCheckout(@ModelAttribute Cart cart, @LoggedIn UserAccount userAccount) {
		var order = new Order(userAccount.getId(), Cash.CASH);

		cart.addItemsTo(order);
		orderManagement.payOrder(order);
		cart.clear();
		return "redirect:/checkout";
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

	@GetMapping("/incoming_orders")
	@PreAuthorize("hasRole('BOSS')")
	public String showIncomingOrders(Model model) {
		Queue<List<OrderLine>> orders = new ArrayDeque<>();
		var paidOrders = orderManagement.findBy(OrderStatus.PAID);
		paidOrders.forEach(order -> {
			ArrayList<OrderLine> productList = new ArrayList<>();
			order.getOrderLines().forEach(orderLine -> {
				productList.add(orderLine);
			});
			orders.add(productList);
			model.addAttribute("orders", orders);
		});
		return "incomingorders";
	}

	@GetMapping("/orderhistory")
	@PreAuthorize("hasRole('BOSS')")
	String orders(Model model) {
		Map<Customer, Order> customers = new HashMap<>();
		var paidOrders = orderManagement.findBy(OrderStatus.PAID);
		paidOrders.forEach(order -> {
			var x = order.getUserAccountIdentifier();
			customerManagement.findAll().forEach(customer -> {
				var y = customer.getUserAccount().getId();
				if (x.equals(y)) {
					System.out.println(customer.getUserAccount().getUsername());
					customers.put(customer, order);
				}
				var iD = order.getOrderLines().stream().findFirst().get().getProductIdentifier();
				Product product = (Product) catalog.findById(iD).get();
				System.out.println(product);
			});
		});

		//model.addAttribute("ordersCompleted", orderManagement.findBy(OrderStatus.PAID));
		model.addAttribute("test", customers);
		return "orderhistory";
	}









}


/*List <String> b = new LinkedList<>();
var  a = orderManagement.findBy(OrderStatus.PAID);
		customerManagement.findAll().forEach(customer -> {
	a.forEach(completedorder ->{
	System.out.println(customer.getUserAccount().getUsername());
	if (customer.getUserAccount().getId() == completedorder.getUserAccountIdentifier()){
	b.add(customer.getUserAccount().getUsername());
	}
	});
	});*/
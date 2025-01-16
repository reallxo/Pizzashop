package kickstart.order;

import jakarta.persistence.*;
import kickstart.catalog.CatalogItem;
import kickstart.catalog.DisplayItem;
import kickstart.customer.Customer;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;
import org.salespointframework.payment.PaymentMethod;
import org.salespointframework.useraccount.UserAccount;

import com.mysema.commons.lang.Assert;

import static org.salespointframework.core.Currencies.ZERO_EURO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.money.MonetaryAmount;

/**
 * Extends Salespoint's {@link Order} class with new functions.
 */

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public class OrderEntity extends Order {
	/**
	 * Saves multiple {@link OrderLineEntity} inside a list representing the
	 * products
	 * that have not been processed yet.
	 */
	@OneToMany(cascade = { CascadeType.PERSIST })
	private List<OrderLineEntity> incomingOrderLines = new ArrayList<>();

	/**
	 * Saves the {@link OrderLineEntity} inside a list that are already processed.
	 */
	@OneToMany(cascade = { CascadeType.PERSIST })
	private List<OrderLineEntity> readyOrderLines = new ArrayList<>();

	@Enumerated(EnumType.STRING)
	private OrderStatus orderStatus = OrderStatus.OPEN;

	/**
	 * Saves restaurant where the order was placed.
	 */
	private final Customer.Location location;
	/**
	 * Saves the unique number of the order that also {@link OrderLineEntity}
	 * receives.
	 */
	private final int orderNumber;

	/**
	 * The customer gets the option to let the order be delivered or picking it up
	 * from the restaurant by themselves.
	 */
	private final boolean willBePickedUp;

	MonetaryAmount totalPrice = Money.of(0, "EUR");
	/**
	 * Helps to compare how many products have been processed so far.
	 */
	int sumProducts = 0;

	/**
	 * Saves how many borrowed cutlery sets are associated with this
	 * {@link OrderEntity}.
	 */
	private SetWithTimestamp borrowedSet = null;

	/**
	 * This is an offeset that gets added to getTotal(). This should only be
	 * non zero in orders with borrowed sets of cutlery. When these sets are
	 * retruned, the bias gets set to the negative total of the prices of the
	 * sets, since the money goes back to the customer.
	 */
	private MonetaryAmount bias = ZERO_EURO;

	/**
	 * @param userAccountIdentifier Attribute of {@link Order}
	 * @param paymentMethod         Attribute of {@link Order}
	 * @param orderNumber           number of order
	 * @param willBePickedUp        opposite of willBeDelivered
	 * @param location              designation for restaurant
	 */
	public OrderEntity(UserAccount.UserAccountIdentifier userAccountIdentifier,
			PaymentMethod paymentMethod, int orderNumber, boolean willBePickedUp,
			Customer.Location location) {
		super(userAccountIdentifier, paymentMethod);
		if (orderNumber < 0) {
			throw new IllegalArgumentException("Order number cannot be negative");
		}
		if (location == null) {
			throw new NullPointerException("Location cannot be null");
		}
		this.orderNumber = orderNumber;
		this.willBePickedUp = willBePickedUp;
		this.location = location;
	}

	/**
	 * Only relevant for SpringBoot
	 */
	@Deprecated
	public OrderEntity() {
		super();
		this.orderNumber = 0;
		this.willBePickedUp = false;
		this.location = null;
	}

	public void pay(List<CartItem> cartItems) {
		if (super.getOrderLines().isEmpty()) {
			return;
		}
		if (orderStatus != OrderStatus.OPEN) {
			throw new IllegalStateException("Status OPEN expected.");
		}
		this.totalPrice = super.getTotal();
		if (isWillBePickedUp()) {

			MonetaryAmount ssetprice;

			for (OrderLine orderline : super.getOrderLines()) {
				if (orderline.getProductName().contains("Set")) {
					ssetprice = orderline.getPrice();
					this.totalPrice = super.getTotal().subtract(ssetprice).multiply(0.9).add(ssetprice);

				} else {
					this.totalPrice = super.getTotal().multiply(0.9);
				}
			}
		} else {
			this.totalPrice = super.getTotal();
		}
		orderStatus = OrderStatus.PAID;
		for (CartItem cartItem : cartItems) {
			int quantity = cartItem.getQuantity().getAmount().intValue();
			sumProducts += quantity;
			CatalogItem item = (CatalogItem) cartItem.getProduct();
			incomingOrderLines.add(new OrderLineEntity(item.getId(), item.getDisplayName(), quantity, this.orderNumber));
		}
	}

	/**
	 * Method is responsible to change the order state to {@link OrderStatus} READY
	 * the moment every product is in readyOrderLines.
	 *
	 * @return whether all products from order saved in lists of
	 *         {@link OrderLineEntity}
	 *         have been processed.
	 */
	public boolean checkIfReady() {
		int sumReadyOrders = 0;
		if (!incomingOrderLines.isEmpty() || orderStatus != OrderStatus.IN_PROCESS) {
			return false;
		}
		for (OrderLineEntity orderLineEntity : readyOrderLines) {
			sumReadyOrders += orderLineEntity.getQuantity();
		}
		if (sumReadyOrders == sumProducts) {
			orderStatus = OrderStatus.READY;
		}
		return sumReadyOrders == sumProducts;
	}

	public MonetaryAmount getTotalPrice() {
		return totalPrice.add(bias);
	}

	public void setTotalPrice(MonetaryAmount totalPrice) {
		this.totalPrice = totalPrice;
	}

	/**
	 * Changes the {@link OrderStatus} to PAID
	 * <p>
	 * is only supposed to be called in the {@link CartController}
	 * </p>
	 * 
	 * @throws IllegalStateException if the state is not OPEN, e.g. if it is already
	 *                               PAID.
	 */

	public void pay() {
		if (super.getOrderLines().isEmpty()) {
			return;
		}
		if (orderStatus != OrderStatus.OPEN) {
			throw new IllegalStateException("Status OPEN expected.");
		}
		this.totalPrice = super.getTotal();
		if (isWillBePickedUp()) {

			MonetaryAmount ssetprice;

			for (OrderLine orderline : super.getOrderLines()) {
				if (orderline.getProductName().contains("Set")) {
					ssetprice = orderline.getPrice();
					this.totalPrice = super.getTotal().subtract(ssetprice).multiply(0.9).add(ssetprice);
				} else {
					this.totalPrice = super.getTotal().multiply(0.9);
				}
			}
		} else {
			this.totalPrice = super.getTotal();
		}
		orderStatus = OrderStatus.PAID;
		for (OrderLine orderLine : super.getOrderLines()) {
			sumProducts += orderLine.getQuantity().getAmount().intValue();
			incomingOrderLines.add(new OrderLineEntity(orderLine, this.orderNumber));
		}
	}

	public List<OrderLineEntity> getIncomingOrderLines() {
		return incomingOrderLines;
	}

	public List<OrderLineEntity> getReadyOrderLines() {
		return readyOrderLines;
	}

	public OrderStatus getCurrentOrderStatus() {
		return orderStatus;
	}

	public int getOrderNumber() {
		return orderNumber;
	}

	public boolean isWillBePickedUp() {
		return willBePickedUp;
	}

	public void setPickup() {
		orderStatus = OrderStatus.COMPLETED;
	}

	public void setCanceled() {
		orderStatus = OrderStatus.CANCELLED;
	}

	public void setDelivery() {
		orderStatus = OrderStatus.IN_DELIVERY;
	}

	public Customer.Location getLocation() {
		return location;
	}

	/**
	 * Decrements the quantity of the inside incomingOrderLines located product,
	 * and removes it in case the new quantity is zero.
	 *
	 * @param orderLineEntity the product of which the quantity will be decremented.
	 * @throws IllegalArgumentException when incomingOrderLines does not contain
	 *                                  orderLineEntity
	 */
	public void reduceQuantity(OrderLineEntity orderLineEntity) {
		if (orderLineEntity == null) {
			throw new NullPointerException("OrderLineEntity cannot be null");
		}
		if (!incomingOrderLines.contains(orderLineEntity)) {
			throw new IllegalArgumentException("OrderLineEntity " + orderLineEntity + " is not in incomingOrderLines");
		}
		orderStatus = OrderStatus.IN_PROCESS;
		if (orderLineEntity.decrementQuantity()) {
			incomingOrderLines.remove(orderLineEntity);
		}
	}

	/**
	 * This method will be called when a product's process has finished.
	 * It's {@link OrderLineEntity} quantity is either incremented or it will be
	 * copied into readyOrderLines with quantity 1;
	 *
	 * @param orderLineEntity the product that will be added to readyOrderLines
	 * @throws IllegalArgumentException if the entities orderNumber does not match
	 *                                  with
	 *                                  order's order number.
	 */
	public void addToReadyOrderLines(OrderLineEntity orderLineEntity) {
		if (orderLineEntity == null) {
			throw new NullPointerException("OrderLineEntity cannot be null");
		}

		for (OrderLineEntity e : readyOrderLines) {
			if (e.equals(orderLineEntity)) {
				e.incrementQuantity();

				if (orderLineEntity.getProductName().contains("Set")) {
					borrowedSet.incrementAmount();
				}

				return;
			}
		}

		if (orderLineEntity.getNumberOrder() != orderNumber) {
			throw new IllegalArgumentException("Order number does not match.");
		}

		if (orderLineEntity.getProductName().contains("Set")) {
			borrowedSet = new SetWithTimestamp(1);
		}

		readyOrderLines.add(new OrderLineEntity(orderLineEntity, this.orderNumber));
	}

	/**
	 * Sets the bias of this {@link OrderEntity}.
	 * 
	 * @param bias must not be null!
	 */
	public void setBias(MonetaryAmount bias) {
		Assert.notNull(bias, "Bias must not be null!");

		this.bias = bias;
	}

	@Override
	public MonetaryAmount getTotal() {
		return super.getTotal();
	}

	/**
	 * Returns the {@link SetWithTimestamp} borrowed set of
	 * cutlery associated with this order if present, otherwise null.
	 * 
	 * @return {@link SetWithTimestamp} or null!
	 */
	public SetWithTimestamp getBorrowedSet() {
		return borrowedSet;
	}

	/**
	 * Sets the borrowed set of cutlery of this {@link OrderEntity}.
	 * 
	 * @param set {@link SetWithTimestamp} or null if set is returned.
	 */
	public void setBorrowedSet(SetWithTimestamp set) {
		borrowedSet = set;
	}

	/**
	 * This class encapsulates an {@link Integer} amount and a automatically
	 * generated {@link LocalDate} deadline. It is used to modell the borrowing
	 * of cutlery sets in Papa Pizza.
	 */
	@Embeddable
	public class SetWithTimestamp {

		/**
		 * The amount of borrowed sets.
		 */
		private Integer amount;
		/**
		 * The date until which the sets are to be returned.
		 */
		private LocalDate deadline;

		/**
		 * Creates a new instance of {@link SetWithTimestamp} with the given
		 * amount. The deadline ist automatically set to be in two weeks.
		 * 
		 * @param amount must not be null!
		 */
		public SetWithTimestamp(Integer amount) {
			Assert.notNull(amount, "Amount must not be null!");

			deadline = LocalDate.now().plusDays(14);
			this.amount = amount;
		}

		/**
		 * Increments the amount of borrowed sets of this {@link SetWithTimestamp}.
		 */
		public void incrementAmount() {
			amount++;
		}

		/**
		 * Returns the date until which the borrowed sets are to be returned!
		 * 
		 * @return {@link LocalDate} deadline.
		 */
		public LocalDate getDeadline() {
			return deadline;
		}

		/**
		 * Returns the amount of cutlery sets borrowed.
		 * 
		 * @return {@link Integer} deadline.
		 */
		public Integer getAmount() {
			return amount;
		}

	}
}

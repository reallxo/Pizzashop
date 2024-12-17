package kickstart.order;

import jakarta.persistence.*;
import kickstart.customer.Customer;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;
import org.salespointframework.payment.PaymentMethod;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
	@OneToMany(cascade = { CascadeType.ALL })
	private List<OrderLineEntity> incomingOrderLines = new ArrayList<>();

	/**
	 * Saves the {@link OrderLineEntity} inside a list that are already processed.
	 */
	@OneToMany(cascade = { CascadeType.ALL })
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

	/**
	 * Helps to compare how many products have been processed so far.
	 */
	int sumProducts = 0;

	// Staging
	private SetWithTimestamp borrowedSet = null;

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
	public OrderEntity() {
		super();
		this.orderNumber = 0;
		this.willBePickedUp = false;
		this.location = null;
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

				// Staging
				if (orderLineEntity.getProductName() == "SuedvorstadtSet"
						|| orderLineEntity.getProductName() == "AltstadtSet"
						|| orderLineEntity.getProductName() == "NeustadtSet") {
					borrowedSet.incrementAmount();
				}

				return;
			}
		}
		if (orderLineEntity.getNumberOrder() != orderNumber) {
			throw new IllegalArgumentException("Order number does not match.");
		}

		// Staging
		if (orderLineEntity.getProductName() == "SuedvorstadtSet" || orderLineEntity.getProductName() == "AltstadtSet"
				|| orderLineEntity.getProductName() == "NeustadtSet") {
			borrowedSet = new SetWithTimestamp(1);
		}

		readyOrderLines.add(new OrderLineEntity(orderLineEntity, this.orderNumber));
	}

	// Staging
	public SetWithTimestamp getBorrowedSet() {
		return borrowedSet;
	}

	// Staging
	public void setBorrowedSet(SetWithTimestamp set) {
		borrowedSet = set;
	}

	// Staging
	@Embeddable
	public class SetWithTimestamp {

		private Integer amount;
		private LocalDate deadline;

		public SetWithTimestamp(Integer amount) {
			deadline = LocalDate.now().plusDays(14);
			this.amount = amount;
		}

		public void incrementAmount() {
			amount++;
		}

		public LocalDate getDeadline() {
			return deadline;
		}

		public Integer getAmount() {
			return amount;
		}

	}
}

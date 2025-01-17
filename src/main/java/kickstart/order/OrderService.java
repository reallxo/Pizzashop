package kickstart.order;

import ch.qos.logback.core.net.SyslogOutputStream;
import kickstart.customer.Customer;
import kickstart.management.Time;
import org.javamoney.moneta.Money;
import org.salespointframework.order.Order;
import org.springframework.stereotype.Service;
import javax.money.MonetaryAmount;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Handles all Objects from {@link OrderEntity} being instantiated in
 * {@link CartController}
 * and fulfills many usages of {@link OrderController}
 *
 * <p>
 * Contains all orders that have to be processed, that are ready and that
 * have been delivered in the past.
 * </p>
 */
@Service
public class OrderService {
	/**
	 * Holds all orders that have to be processed and are ready.
	 */
	ArrayList<OrderEntity> orders = new ArrayList<>();
	/**
	 * Holds all orders that have been completed. They either were picked up by the
	 * customer
	 * or delivered by staff.
	 */
	ArrayList<OrderEntity> completedOrders = new ArrayList<>();

	public OrderService() {
	}

	/**
	 * @param order that will be added to orders
	 * @throws IllegalArgumentException when the order status is not accepted or
	 *                                  orders already contains an order with the
	 *                                  same number (duplicate).
	 */
	public void addOrder(OrderEntity order) {
		if (order == null) {
			throw new NullPointerException("order is null");
		}

		if (!(order.getCurrentOrderStatus() == OrderStatus.OPEN ||
				order.getCurrentOrderStatus() == OrderStatus.PAID)) {
			throw new IllegalArgumentException("order is not open");
		}
		orders.forEach(orderEntity -> {
			if (orderEntity.getOrderNumber() == order.getOrderNumber()) {
				throw new IllegalArgumentException("Order with same number already exists");
			}
		});
		orders.add(order);
	}

	/**
	 * @return order list
	 */
	public ArrayList<OrderEntity> getOrders() {
		return orders;
	}

	/**
	 * @return the next item that is categorized as a pizza.
	 */
	public OrderLineEntity getNextPizza() {
		for (OrderEntity order : orders) {
			for (OrderLineEntity orderLine : order.getIncomingOrderLines()) {
				if (orderLine.getProductName().contains("Pizza")) {
					return orderLine;
				}
			}
		}
		return null;
	}

	/**
	 * @param location represents the restaurant
	 * @return the list of orders staff sees when going to "Ready Orders"
	 *         in the table of orders that have to be delivered.
	 */

	/**
	 * @return list of all completed orders
	 */
	public List<OrderEntity> getCompletedOrders() {
		return completedOrders;
	}

	public MonetaryAmount getRevenueLastWeek(Customer.Location location) {
		MonetaryAmount total = Money.of(0, "EUR");
		for (OrderEntity order : getCompletedOrdersFromLastWeek(location)) {

				total = total.add(order.getTotalPrice());
		}

		return total;
	}

	/**
	 *
	 * @return list of all completed orders from last calendar week
	 */
	public List<OrderEntity> getCompletedOrdersFromLastWeek(Customer.Location location) {
		Time time = new Time();

		int[] lastWeekArray = time.getLastCalendarWeek();
		int lastWeek = lastWeekArray[0];
		int lastWeekYear = lastWeekArray[1];

		return completedOrders.stream()
				.filter(order -> {
					LocalDate completionDate = order.getDateCreated().toLocalDate();
					int orderWeek = completionDate.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());
					int orderYear = completionDate.getYear();
					return orderWeek == lastWeek && orderYear == lastWeekYear
							&& order.getCurrentOrderStatus() != OrderStatus.CANCELLED
							&& order.getLocation() == location;
				})
				.collect(Collectors.toList());
	}

	/**
	 *
	 * @return revenue of current calendar week
	 */
	public MonetaryAmount getRevenueThisWeek(Customer.Location location) {
		MonetaryAmount total = Money.of(0, "EUR");
		for (OrderEntity order : getCompletedOrdersFromThisWeek(location)) {

				total = total.add(order.getTotalPrice());

		}

		return total;
	}

	/**
	 *
	 * @return completed orders from last calendar week
	 */
	public List<OrderEntity> getCompletedOrdersFromThisWeek(Customer.Location location) {
		Time time = new Time();

		int[] WeekArray = time.getCalendarWeek();
		int week = WeekArray[0];
		int weekYear = WeekArray[1];

		return completedOrders.stream()
				.filter(order -> {
					LocalDate completionDate = order.getDateCreated().toLocalDate();
					int orderWeek = completionDate.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear());
					int orderYear = completionDate.getYear();
					return orderWeek == week && orderYear == weekYear
							&& order.getCurrentOrderStatus() != OrderStatus.CANCELLED
							&& order.getLocation() == location;
				})
				.collect(Collectors.toList());
	}

	public List<OrderEntity> filterDelivery(Customer.Location location) {
		return getDisplayReadyOrders(location).stream().filter(order -> !order.isWillBePickedUp() &&
				!order.getReadyOrderLines().isEmpty()).toList();
	}

	/**
	 * @param location represents the restaurant
	 * @return the list of orders staff sees when going to "Ready Orders"
	 *         in the table of orders that will be picked up by customer.
	 */
	public List<OrderEntity> filterPickup(Customer.Location location) {
		return getDisplayReadyOrders(location).stream().filter(order -> order.isWillBePickedUp() &&
				!order.getReadyOrderLines().isEmpty()).toList();
	}

	public OrderEntity findOrder(String id) {
		for (OrderEntity order : orders) {
			if (order.getUserAccountIdentifier().toString().equals(id)) {
				return order;
			}
		}
		return null;
	}

	/**
	 * Searches for an OrderLineEntity inside orders.
	 * <p>
	 * Potential null value has to be handled when calling this function.
	 * </p>
	 *
	 * @param iD of {@link OrderLineEntity}
	 * @return either found {@link OrderLineEntity} or null
	 */
	public OrderLineEntity findOrderLine(String iD) {
		for (OrderEntity order : orders) {
			for (OrderLineEntity orderLine : order.getIncomingOrderLines()) {
				if (orderLine.getiD().equals(iD)) {
					return orderLine;
				}
			}
		}
		return null;
	}

	/**
	 * @param id of {@link OrderEntity}
	 * @return either matching {@link OrderEntity} or null
	 */
	public OrderEntity findCompletedOrder(String id) {
		for (OrderEntity order : completedOrders) {
			if (order.getUserAccountIdentifier().toString().equals(id)) {
				return order;
			}
		}
		return null;
	}

	/**
	 * Decrements the quantity of entity.
	 * Quantity will be update inside incomingOrders-attribute of
	 * {@link OrderEntity}.
	 * 
	 * @param orderLine whose quantity will be updated.
	 */
	public void updateIncomingOrders(OrderLineEntity orderLine) {
		if (orderLine == null) {
			throw new NullPointerException("orderLine is null");
		}
		orders.forEach(order -> {
			if (order.getOrderNumber() == orderLine.getNumberOrder()) {
				order.reduceQuantity(orderLine);
				return;
			}
		});
	}

	/**
	 * Moves the matching order from orders to completedOrders,
	 * as it was either picked up or delivered.
	 * 
	 * @param orderNumber of completed order.
	 */
	public void moveAndFinalize(int orderNumber, String orderType) {
		OrderEntity movingOrder = null;
		for (OrderEntity order : orders) {
			if (order.getOrderNumber() == orderNumber) {
				movingOrder = order;
				break;
			}
		}
		movingOrder.setPickup();
		completedOrders.add(movingOrder);
		orders.remove(movingOrder);
	}

	/**
	 * Increments or adds entity to readyOrderLines-attribute
	 * inside {@link OrderEntity}.
	 * 
	 * @param orderLine that was processed.
	 */
	public void addToReadyOrderLines(OrderLineEntity orderLine) {
		if (orderLine == null) {
			throw new NullPointerException("orderLine is null");
		}

		for (OrderEntity order : orders) {
			if (order.getOrderNumber() == orderLine.getNumberOrder()) {
				order.addToReadyOrderLines(orderLine);
				order.checkIfReady();

				return;
			}
		}
	}

	/**
	 * @param location of restaurant
	 * @return list of orders according to location
	 */
	private List<OrderEntity> getDisplayReadyOrders(Customer.Location location) {
		return orders.stream().filter(order -> order.getLocation() == location).toList();
	}

	/**
	 * @param location of restaurant
	 * @return list of orders that still have to be processed match the given
	 *         location.
	 */
	public List<OrderEntity> getDisplayIncomingOrders(Customer.Location location) {
		return orders.stream()
				.filter(order -> order.getLocation() == location && !order.getIncomingOrderLines().isEmpty()).toList();
	}

	/**
	 * If the entity's product is a pizza, the controller will be
	 * handed over to the {@link kickstart.ovens.OvenController}, otherwise
	 * the entity will be processed immediately.
	 * 
	 * @param id of {@link OrderLineEntity}
	 * @return if object is a pizza or not
	 */
	public boolean processOrderLine(String id) {
		OrderLineEntity orderLine = findOrderLine(id);
		if (orderLine == null) {
			return false;
		}
		if (orderLine.getProductName().contains("Pizza")) {
			return true;
		} else {
			updateIncomingOrders(orderLine);
			addToReadyOrderLines(orderLine);
		}
		return false;
	}

}
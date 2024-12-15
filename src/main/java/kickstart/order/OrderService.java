package kickstart.order;


import kickstart.customer.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles all Objects from {@link OrderEntity} being instantiated
 *
 *
 *
 */
@Service
public class OrderService {
	ArrayList<OrderEntity> orders = new ArrayList<>();
	ArrayList<OrderEntity> completedOrders= new ArrayList<>();

	public OrderService() {}

	public void addOrder(OrderEntity order) {
		if(order == null) {
			throw new NullPointerException("order is null");
		}
		orders.forEach(orderEntity -> {
			if(orderEntity.getOrderNumber() == order.getOrderNumber()) {
				throw new IllegalArgumentException("Order with same number already exists");
			}
		});
		orders.add(order);
	}

	public ArrayList<OrderEntity> getOrders() {
		return orders;
	}

	public OrderLineEntity getNextPizza() {
		for (OrderEntity order : orders) {
			for(OrderLineEntity orderLine : order.getIncomingOrderLines()) {
				if(orderLine.getProductName().contains("Pizza")) {
					return orderLine;
				}
			}
		}
		return null;
	}

	public List<OrderEntity> filterDelivery(Customer.Location location){
		return getDisplayReadyOrders(location).stream().
			filter(order -> !order.isWillBePickedUp() &&
				!order.getReadyOrderLines().isEmpty()).toList();
	}

	public List<OrderEntity> filterPickup(Customer.Location location){
		return getDisplayReadyOrders(location).stream().
			filter(order -> order.isWillBePickedUp() &&
				!order.getReadyOrderLines().isEmpty()).toList();
	}

	public OrderLineEntity findOrderLine(String iD) {
		for (OrderEntity order : orders) {
			for(OrderLineEntity orderLine : order.getIncomingOrderLines()) {
				if(orderLine.getiD().equals(iD)) {
					return orderLine;
				}
			}
		}
		return null;
	}

	public void updateIncomingOrders(OrderLineEntity orderLine) {
		if (orderLine == null) {
			throw new NullPointerException("orderLine is null");
		}
		for(OrderEntity order : orders) {
			if(order.getOrderNumber() == orderLine.getNumberOrder()) {
				order.reduceQuantity(orderLine);
			}
			return;
		}
	}

	public void moveAndFinalize(int orderNumber){
		ArrayList<OrderEntity> readyOrders = getOrders();
		OrderEntity movingOrder = null;
		for (OrderEntity order : readyOrders) {
			if (order.getOrderNumber() == orderNumber) {
				movingOrder = order;
				break;
			}
		}
		if (movingOrder != null) {
			completedOrders.add(movingOrder);
			readyOrders.remove(movingOrder);
		}
	}

	public void addToReadyOrderLines(OrderLineEntity orderLine) {
		if(orderLine == null) {
			throw new NullPointerException("orderLine is null");
		}
		for(OrderEntity order : orders) {
			if(order.getOrderNumber() == orderLine.getNumberOrder()) {
				order.addToReadyOrderLines(orderLine);
				order.checkIfReady();
				return;
			}
		}
	}

	private List<OrderEntity> getDisplayReadyOrders(Customer.Location location) {
		return orders.stream().filter(order -> order.getLocation() == location).toList();
	}

	public List<OrderEntity> getDisplayIncomingOrders(Customer.Location location) {
		return orders.stream().
			filter(order -> order.getLocation() == location && !order.getIncomingOrderLines().isEmpty()).
			toList();
	}

	public boolean processOrderLine(String id) {
		OrderLineEntity orderLine = findOrderLine(id);
		if(orderLine == null) {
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

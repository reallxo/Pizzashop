package kickstart.order;


import kickstart.customer.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
	ArrayList<OrderEntity> orders = new ArrayList<>();
	ArrayList<OrderEntity> completedOrders= new ArrayList<>();

	public OrderService() {}

	public void addOrder(OrderEntity order) {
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

	public void checkForEmptiness(OrderLineEntity orderLine) {
		for(OrderEntity order : orders) {
			if(order.getOrderNumber() == orderLine.getNumberOrder()) {
				order.reduceQuantity(orderLine);
			}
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
		completedOrders.add(movingOrder);
		readyOrders.remove(movingOrder);
	}

	public void addToReadyOrderLines(OrderLineEntity orderLine) {
		for(OrderEntity order : orders) {
			if(order.getOrderNumber() == orderLine.getNumberOrder()) {
				order.addOrderLineEntity(orderLine);
				order.checkIfReady();
				return;
			}
		}
	}

	public List<OrderEntity> getDisplayReadyOrders(Customer.Location location) {
		return orders.stream().filter(order -> order.getLocation() == location).toList();
	}

	public List<OrderEntity> getDisplayIncomingOrders(Customer.Location location) {
		ArrayList<OrderEntity> displayOrders = new ArrayList<>();
		orders.forEach(order -> {
			if(order.getLocation() == location && !order.getIncomingOrderLines().isEmpty()) {
				displayOrders.add(order);
			}
		});
		return displayOrders;
	}

	public boolean processOrderLine(String id) {
		OrderLineEntity orderLine = findOrderLine(id);
		if (orderLine.getProductName().contains("Pizza")) {
			return true;
		} else {
			checkForEmptiness(orderLine);
			addToReadyOrderLines(orderLine);
		}
		return false;
	}
}

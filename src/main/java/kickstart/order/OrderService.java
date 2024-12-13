package kickstart.order;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
	ArrayList<OrderEntity> orders = new ArrayList<>();
	ArrayList<OrderEntity> completedOrders= new ArrayList<>();
	ArrayList<OrderEntity> readyOrders = new ArrayList<>();
	public OrderService() {}

	public void addOrder(OrderEntity order) {
		orders.add(order);
	}

	public void addReadyOrder(OrderEntity order) {
		readyOrders.add(order);
	}

	public ArrayList<OrderEntity> getOrders() {
		return orders;
	}

	public void addCompletedOrder(OrderEntity order){
		completedOrders.add(order);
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

	public List<OrderEntity> filterDelivery(){
		List<OrderEntity> deliveryOrders = getOrders().stream()
			.filter(order -> !order.isWillBePickedUp())
			.toList();
		return deliveryOrders;
	}

	public List<OrderEntity> filterPickup(){
		List<OrderEntity> pickUpOrders = getOrders().stream()
			.filter(OrderEntity::isWillBePickedUp)
			.toList();
		return pickUpOrders;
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

	public boolean processOrderLine(String id) {
		OrderLineEntity orderLine = findOrderLine(id);
		if (orderLine.getProductName().contains("Pizza")) {
			return true;
		} else {
			addToReadyOrderLines(orderLine);
			checkForEmptiness(orderLine);
		}
		return false;
	}
}

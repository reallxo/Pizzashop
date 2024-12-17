package kickstart.order;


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

	public List<OrderEntity> filterDelivery(){
		ArrayList<OrderEntity> deliveryOrders = new ArrayList<>();
		orders.forEach(order -> {
			if(!order.getReadyOrderLines().isEmpty()
			&& !order.isWillBePickedUp()) {
				deliveryOrders.add(order);
			}
		});
		return deliveryOrders;
	}

	public List<OrderEntity> filterPickup(){
		ArrayList<OrderEntity> pickUpOrders = new ArrayList<>();
		orders.forEach(order -> {
			if(!order.getReadyOrderLines().isEmpty()
			&& order.isWillBePickedUp()) {
				pickUpOrders.add(order);
			}
		});
		return pickUpOrders;
	}

	public OrderEntity findOrder(String id){
		for (OrderEntity order : orders){
			if(order.getUserAccountIdentifier().toString().equals(id)){
				return order;
			}
		}
		return null;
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

	public OrderEntity findCompletedOrder(String id){
		for (OrderEntity order : completedOrders){
			if(order.getUserAccountIdentifier().toString().equals(id)){
				return order;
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

	public void moveAndFinalize(int orderNumber, String orderType){
		OrderEntity movingOrder = null;
		for (OrderEntity order : orders) {
			if (order.getOrderNumber() == orderNumber) {
				movingOrder = order;
				break;
			}
		}
		System.out.println(orderType);
		if (orderType.equals("pickUp")){
			movingOrder.setPickup();
		}
		if (orderType.equals("delivery")){
			movingOrder.setDelivery();
		}
		completedOrders.add(movingOrder);
		orders.remove(movingOrder);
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

	public List<OrderEntity> getDisplayOrders() {
		return orders.stream().
			filter(order -> !order.getIncomingOrderLines().isEmpty()).
			toList();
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

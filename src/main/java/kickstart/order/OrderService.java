package kickstart.order;

import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class OrderService {
	ArrayList<OrderEntity> orders = new ArrayList<>();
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

	public void addToReadyOrderLines(OrderLineEntity orderLine) {
		for(OrderEntity order : orders) {
			if(order.getOrderNumber() == orderLine.getNumberOrder()) {
				order.addOrderLineEntity(orderLine);
				return;
			}
		}
	}

	public boolean processOrderLine(String id) {
		OrderLineEntity orderLine = findOrderLine(id);
		if(orderLine == null) {
			throw new NullPointerException();
		}
		if (orderLine.getProductName().contains("Pizza")) {
			return true;
		} else {
			addToReadyOrderLines(orderLine);
			checkForEmptiness(orderLine);
		}
		return false;
	}
}

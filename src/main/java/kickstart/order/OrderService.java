package kickstart.order;

import kickstart.ovens.OrderLineEntity;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {
	ArrayList<ArrayList<OrderLineEntity>> incomingOrderLines = new ArrayList<>();
	ArrayList<HashMap<OrderLineEntity, Integer>> readyOrderLines = new ArrayList<>();

	public OrderService() {}

	public void addOrder(Order order) {
		ArrayList<OrderLineEntity> curOrder = new ArrayList<>();
		for(OrderLine orderLine : order.getOrderLines()) {
			curOrder.add(new OrderLineEntity(orderLine, incomingOrderLines.size()));
		}
		incomingOrderLines.add(curOrder);
		System.out.println("OrderLines before baking: \n" + incomingOrderLines);
	}

	public ArrayList<ArrayList<OrderLineEntity>> getIncomingOrderLines() {
		return incomingOrderLines;
	}

	public ArrayList<HashMap<OrderLineEntity, Integer>> getReadyOrderLines() {
		return readyOrderLines;
	}

	public OrderLineEntity getNextPizza() {
		for (ArrayList<OrderLineEntity> order : incomingOrderLines) {
			for(OrderLineEntity orderLine : order) {
				if(orderLine.getProductName().contains("Pizza")) {
					return orderLine;
				}
			}
		}
		return null;
	}

	public OrderLineEntity findOrderLine(String iD) {
		ArrayList<OrderLineEntity> currentOrder = incomingOrderLines.getFirst();
		for(OrderLineEntity orderLine : currentOrder) {
			if(orderLine.getiD().equals(iD)) {
				return orderLine;
			}
		}
		return null;
	}

	public void checkForEmptiness(OrderLineEntity orderLine) {
		ArrayList<OrderLineEntity> currentOrder = incomingOrderLines.getFirst();
		if(orderLine.decrementQuantity()) {
			currentOrder.remove(orderLine);
		}
		if(currentOrder.isEmpty()) {
			incomingOrderLines.remove(currentOrder);
		}
	}

	public void addToReadyOrderLines(OrderLineEntity orderLine) {
		if (readyOrderLines.isEmpty()) {
			HashMap<OrderLineEntity, Integer> orderLines = new HashMap<>();
			orderLines.put(orderLine, 1);
			readyOrderLines.add(orderLines);
		} else {
			for (HashMap<OrderLineEntity, Integer> processedOrder : readyOrderLines) {
				if (processedOrder.keySet().stream().findFirst().get().
					getNumberOrder() == orderLine.getNumberOrder()) {
					if (processedOrder.containsKey(orderLine)) {
						processedOrder.put(orderLine, processedOrder.get(orderLine) + 1);
					} else {
						processedOrder.put(orderLine, 1);
					}
					System.out.println("I made it " + orderLine.getProductName() + " " + orderLine.getNumberOrder());
					return;
				}
			}
			System.out.println("I landed here " + orderLine.getProductName() + " " + orderLine.getNumberOrder());
			HashMap<OrderLineEntity, Integer> processedOrder = new HashMap<>();
			processedOrder.put(orderLine, 1);
			readyOrderLines.add(processedOrder);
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

	public boolean bakeNextPizza() {
		OrderLineEntity nextPizza = getNextPizza();
		if(nextPizza == null) {
			return false;
		}
		incomingOrderLines.forEach(order -> {
			for(OrderLineEntity orderLine : order) {
				if (orderLine.equals(nextPizza)) {
					if(orderLine.decrementQuantity()){
						order.remove(orderLine);
					}
					break;
				}
			}
		});
		System.out.println("OrderLines after baking: \n" + incomingOrderLines);
		return true;
	}
}

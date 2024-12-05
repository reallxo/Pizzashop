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
			curOrder.add(new OrderLineEntity(orderLine, curOrder.size()));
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

	private OrderLineEntity getNextPizza() {
		for (ArrayList<OrderLineEntity> order : incomingOrderLines) {
			for(OrderLineEntity orderLine : order) {
				if(orderLine.getProductName().contains("Pizza")) {
					return orderLine;
				}
			}
		}
		return null;
	}

	public void processOrderLine(String id){
		ArrayList<OrderLineEntity> currentOrder = incomingOrderLines.getFirst();
		for(OrderLineEntity orderLine : currentOrder) {
			if(orderLine.getiD().equals(id)) {
				if(readyOrderLines.isEmpty()) {
					HashMap<OrderLineEntity, Integer> orderLines = new HashMap<>();
					orderLines.put(orderLine, 1);
					readyOrderLines.add(orderLines);
				}else {
					for(HashMap<OrderLineEntity, Integer> processedOrder : readyOrderLines) {
						if(processedOrder.keySet().stream().findFirst().get().
							getNumberOrder() == orderLine.getNumberOrder()) {
							if(processedOrder.containsKey(orderLine)) {
								processedOrder.put(orderLine, processedOrder.get(orderLine) + 1);
							}else {
								processedOrder.put(orderLine, 1);
							}
							if(orderLine.decrementQuantity()) {
								currentOrder.remove(orderLine);
							}
							return;
						}
					}
					HashMap<OrderLineEntity, Integer> processedOrder = new HashMap<>();
					processedOrder.put(orderLine, 1);
					readyOrderLines.add(processedOrder);
					if(orderLine.decrementQuantity()) {
						currentOrder.remove(orderLine);
					}
				}
				return;
			}
		}

	}

	public boolean isNextPizza() {
		return getNextPizza() != null;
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

package kickstart.order;

import kickstart.catalog.DisplayItem;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;
import org.salespointframework.order.QOrderLine;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Service
public class OrderService {

	ArrayList<HashMap<OrderLine, Quantity>> orderLines = new ArrayList<>();
	private final Catalog<Product> catalog;

	public OrderService(Catalog<Product> catalog) {
		this.catalog = catalog;
	}

	public void addOrder(Order order) {
		HashMap<OrderLine, Quantity> curOrder = new HashMap<>();
		for(OrderLine orderLine : order.getOrderLines()) {
			curOrder.put(orderLine, orderLine.getQuantity());
		}
		orderLines.add(curOrder);
		System.out.println("OrderLines before baking: \n" + orderLines);
	}

	public ArrayList<HashMap<OrderLine, Quantity>> getOrderLines() {
		return orderLines;
	}

	private OrderLine getNextPizza() {
		for (HashMap<OrderLine, Quantity> order : orderLines) {
			for(OrderLine orderLine : order.keySet()) {
				if(orderLine.getProductName().contains("Pizza")) {
					return orderLine;
				}
			}
		}
		return null;
	}

	public boolean isNextPizza() {
		return getNextPizza() != null;
	}

	public boolean bakeNextPizza() {
		OrderLine nextPizza = getNextPizza();
		if(nextPizza == null) {
			return false;
		}
		orderLines.forEach(order -> {
			for(Map.Entry<OrderLine, Quantity> entry : order.entrySet()) {
				if (entry.getKey().equals(nextPizza)) {
					Quantity newQuantity = entry.getValue().subtract(Quantity.of(1));
					if (newQuantity.equals(Quantity.of(0))) {
						order.remove(entry.getKey());
					} else {
						entry.setValue(newQuantity);
					}
					break;
				}
			}
		});
		System.out.println("OrderLines after baking: \n" + orderLines);
		return true;
	}
}

package kickstart.ovens;

import org.salespointframework.catalog.Product;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;

import java.util.UUID;

public class OrderLineEntity {
	private final String iD;
	private final Product.ProductIdentifier productId;
	private final String productName;
	private int quantity;
	private final int numberOrder;

	public OrderLineEntity(OrderLine orderLine, int numberOrder) {
		iD = UUID.randomUUID().toString();
		productName = orderLine.getProductName();
		productId = orderLine.getProductIdentifier();
		quantity = orderLine.getQuantity().getAmount().intValue();
		this.numberOrder = numberOrder;
	}

	public int getNumberOrder() {
		return numberOrder;
	}

	public void incrementQuantity() {
		quantity++;
	}

	public boolean decrementQuantity() {
		quantity--;
		System.out.println("Quantity is now: " + quantity);
		return quantity == 0;
	}

	public String getiD() {
		return iD;
	}

	public Product.ProductIdentifier getProductId() {
		return productId;
	}

	public String getProductName() {
		return productName;
	}

	public int getQuantity() {
		return quantity;
	}
}

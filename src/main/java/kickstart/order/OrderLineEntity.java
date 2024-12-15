package kickstart.order;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.OrderLine;

import java.util.Objects;
import java.util.UUID;



@Entity
public class OrderLineEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private final String iD;
	private final Product.ProductIdentifier productId;
	private final String productName;
	private int quantity;
	private final int numberOrder;

	OrderLineEntity(OrderLine orderLine, int numberOrder) {
		iD = UUID.randomUUID().toString();
		productName = orderLine.getProductName();
		productId = orderLine.getProductIdentifier();
		quantity = orderLine.getQuantity().getAmount().intValue();
		this.numberOrder = numberOrder;
	}

	OrderLineEntity(OrderLineEntity orderLine, int numberOrder) {
		iD = UUID.randomUUID().toString();
		productName = orderLine.getProductName();
		productId = orderLine.getProductId();
		quantity = 1;
		this.numberOrder = numberOrder;
	}

	public OrderLineEntity(Product.ProductIdentifier productId, String productName, int quantity, int numberOrder) {
		iD = UUID.randomUUID().toString();
		this.productId = productId;
		this.productName = productName;
		this.quantity = quantity;
		this.numberOrder = numberOrder;
	}

	public OrderLineEntity() {
		iD = null;
		productId = null;
		productName = null;
		quantity = 0;
		numberOrder = 0;
	}

	public int getNumberOrder() {
		return numberOrder;
	}

	public void incrementQuantity() {
		quantity++;
	}

	public boolean decrementQuantity() {
		if(quantity == 0) {
			throw new IllegalStateException("Cannot decrement quantity zero.");
		}
		quantity--;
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

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass()) return false;
		OrderLineEntity that = (OrderLineEntity) o;
		return numberOrder == that.numberOrder && Objects.equals(productId, that.productId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(productId, numberOrder);
	}
}

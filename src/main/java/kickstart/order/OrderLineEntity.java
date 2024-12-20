package kickstart.order;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.OrderLine;

import java.util.Objects;
import java.util.UUID;


/**
 * Saves ordered product and its quantity
 *
 * <p>Reimplementation of Salespoint's {@link OrderLine}</p>
 */
@Entity
public class OrderLineEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private final String iD;
	private final Product.ProductIdentifier productId;
	private final String productName;
	private int quantity;
	private final int numberOrder;

	/**
	 * Removes location's name from productName
	 * @param orderLine Salespoint's OrderLine whose values are copied
	 * @param numberOrder number of order the orderLineEntity belongs to
	 */

	OrderLineEntity(OrderLine orderLine, int numberOrder) {
		iD = UUID.randomUUID().toString();
		String displayName = orderLine.getProductName();
		if(orderLine.getProductName().contains("Neustadt")) {
			displayName = displayName.substring("Neustadt".length());
		}else if(orderLine.getProductName().contains("Altstadt")) {
			displayName = displayName.substring("Altstadt".length());
		}else if(orderLine.getProductName().contains("Suedvorstadt")) {
			displayName = displayName.substring("Suedvorstadt".length());
		}
		this.productName = displayName;
		productId = orderLine.getProductIdentifier();
		quantity = orderLine.getQuantity().getAmount().intValue();
		this.numberOrder = numberOrder;
	}

	/**
	 * This constructor's purpose is to clone the values of an already existing
	 * orderLineEntity but setting its quantity to 1
	 * <p>Usage in {@link OrderEntity}</p>
	 *
	 * @param orderLine existing OrderLineEntity whose values are copied
	 * @param numberOrder number of order the entity belongs to
	 */

	OrderLineEntity(OrderLineEntity orderLine, int numberOrder) {
		iD = UUID.randomUUID().toString();
		productName = orderLine.getProductName();
		productId = orderLine.getProductId();
		quantity = 1;
		this.numberOrder = numberOrder;
	}


	/**
	 * Constructor is not supposed to be used, but is relevant for existing tests
	 *
	 * @param productId product id
	 * @param displayName product name
	 * @param quantity product quantity
	 * @param numberOrder number of order the entity belongs to
	 */
	@Deprecated
	public OrderLineEntity(Product.ProductIdentifier productId, String displayName, int quantity, int numberOrder) {
		iD = UUID.randomUUID().toString();
		this.productId = productId;
		this.productName = displayName;
		this.quantity = quantity;
		this.numberOrder = numberOrder;
	}


	/**
	 * This constructor is just relevant for SpringBoot
	 */

	public OrderLineEntity() {
		iD = null;
		productId = null;
		productName = null;
		quantity = 0;
		numberOrder = 0;
	}

	/**
	 * @return Returns the number of the assigned order
	 */

	public int getNumberOrder() {
		return numberOrder;
	}

	/**
	 * Increments the quantity of the product
	 * <p>This method is supposed to be called on the ready OrderLineEntities,
	 * not on the incoming ones.</p>
	 */

	public void incrementQuantity() {
		quantity++;
	}

	/**
	 * @throws IllegalStateException if the quantity would go negative
	 * @return whether the quantity is zero, and it might have to be removed.
	 */

	public boolean decrementQuantity() {
		if(quantity == 0) {
			throw new IllegalStateException("Cannot decrement quantity zero.");
		}
		quantity--;
		return quantity == 0;
	}

	/**
	 * @return iD of the orderLineEntity
	 */

	public String getiD() {
		return iD;
	}


	/**
	 * @return iD of the assigned product
	 */

	public Product.ProductIdentifier getProductId() {
		return productId;
	}

	/**
	 * @return name of the assigned product
	 */

	public String getProductName() {
		return productName;
	}

	/**
	 * @return ordered quantity the customer chose
	 */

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

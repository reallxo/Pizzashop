package kickstart.order;

import jakarta.persistence.*;
import kickstart.customer.Customer;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderLine;
import org.salespointframework.payment.PaymentMethod;
import org.salespointframework.useraccount.UserAccount;

import java.util.ArrayList;
import java.util.List;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public class OrderEntity extends Order {
    @OneToMany(
        cascade = {CascadeType.ALL}
    )
    private List<OrderLineEntity> incomingOrderLines = new ArrayList<>();
    @OneToMany(
        cascade = {CascadeType.ALL}
    )
    private List<OrderLineEntity> readyOrderLines = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus = OrderStatus.OPEN;

	private final Customer.Location location;
    private final int orderNumber;
    private final boolean willBePickedUp;
    int sumProducts = 0;

    public OrderEntity(UserAccount.UserAccountIdentifier userAccountIdentifier,
                       PaymentMethod paymentMethod, int orderNumber, boolean willBePickedUp,
					   Customer.Location location) {
        super(userAccountIdentifier, paymentMethod);
        this.orderNumber = orderNumber;
        this.willBePickedUp = willBePickedUp;
		this.location = location;
    }

    public OrderEntity() {
        super();
        this.orderNumber = 0;
        this.willBePickedUp = false;
		this.location = null;
    }

    public boolean checkIfReady() {
        int sumReadyOrders = 0;
        if(!incomingOrderLines.isEmpty() || orderStatus != OrderStatus.IN_PROCESS) {
			return false;
        }
        for(OrderLineEntity orderLineEntity : readyOrderLines) {
            sumReadyOrders += orderLineEntity.getQuantity();
        }
        if(sumReadyOrders == sumProducts) {
            orderStatus = OrderStatus.READY;

        }
        return sumReadyOrders == orderNumber;
    }

    public void pay() {
        if (super.getOrderLines().isEmpty()) {
            return;
        }
        if(orderStatus != OrderStatus.OPEN) {
            throw new IllegalStateException("Status OPEN expected.");
        }
        orderStatus = OrderStatus.PAID;
        for (OrderLine orderLine : super.getOrderLines()) {
            sumProducts += orderLine.getQuantity().getAmount().intValue();
            incomingOrderLines.add(new OrderLineEntity(orderLine, this.orderNumber));
        }
    }

    public void deliver() {
        //TODO
    }

    public void cancel() {
        //TODO
    }

    public void pickUp() {
        //TODO
    }

    public List<OrderLineEntity> getIncomingOrderLines() {
        return incomingOrderLines;
    }

    public List<OrderLineEntity> getReadyOrderLines() {
        return readyOrderLines;
    }

    public OrderStatus getCurrentOrderStatus() {
        return orderStatus;
    }

    public int getOrderNumber() {
        return orderNumber;
    }

	public boolean isWillBePickedUp() {
		return willBePickedUp;
	}

	public Customer.Location getLocation() {
		return location;
	}

	public void reduceQuantity(OrderLineEntity orderLineEntity) {
        orderStatus = OrderStatus.IN_PROCESS;
		if(orderLineEntity.decrementQuantity()){
            incomingOrderLines.remove(orderLineEntity);
        }
    }

    public void addOrderLineEntity(OrderLineEntity orderLineEntity) {
        for (OrderLineEntity e : readyOrderLines) {
            if (e.equals(orderLineEntity)) {
                e.incrementQuantity();
                return;
            }
        }
        readyOrderLines.add(new OrderLineEntity(orderLineEntity, this.orderNumber));
    }
}

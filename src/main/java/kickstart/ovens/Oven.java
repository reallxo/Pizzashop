package kickstart.ovens;

import org.salespointframework.catalog.Product;
import org.salespointframework.order.OrderLine;

public class Oven {
	private int id;
	private int remainingTime;
	private Status status;
	private OrderLineEntity orderLine;


	public Oven(int id) {
		this.id = id;
		this.status = Status.EMPTY;
		this.remainingTime = 0;
	}

	public String getProductName() {
		if(orderLine == null) {
			return "";
		}
		return this.orderLine.getProductName();
	}

	public int getId() {
		return id;
	}

	public int getRemainingTime() {
		return remainingTime;
	}

	public Status getStatus() {
		return status;
	}

	public boolean isEmpty() {
		return status == Status.EMPTY;
	}

	public boolean occupy(OrderLineEntity orderLine) {
		if (status == Status.EMPTY) {
			this.orderLine = orderLine;
			remainingTime = 10;
			status = Status.OCCUPIED;
			return true;
		}
		return false;
	}

	public OrderLineEntity free() {
		status = Status.EMPTY;
		return this.orderLine;
	}

	public void decreaseRemainingTime() {
		if (remainingTime > 0) {
			remainingTime--;
		}else {
			status = Status.FINISHED;
		}
	}
}

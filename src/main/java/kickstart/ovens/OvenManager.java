package kickstart.ovens;

import kickstart.order.OrderLineEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class OvenManager {
	private ArrayList<Oven> ovens;

	public OvenManager() {
		this.ovens = new ArrayList<>();

		for (int i = 1; i <= 4; i++) { //hardcoded maximale öfen
			ovens.add(new Oven(i));
		}
	}

	public void addOven() {
		ovens.add(new Oven(ovens.size() + 1));
	}

	public void removeOven() {
		if (!ovens.isEmpty()) {
			ovens.remove(ovens.size() - 1);
		} else {
			throw new IllegalStateException("Ovens already empty.");
		}
	}

	public void occupyOven(OrderLineEntity orderLine) {
		Oven oven = findOven();
		if(oven != null) {
			oven.occupy(orderLine);
		}
	}

	public void occupyOven(int id, OrderLineEntity orderLine) {
		ovens.get(id - 1).occupy(orderLine);
	}

	private Oven findOven() {
		for (Oven oven : ovens) {
			if(oven.isEmpty()){
				return oven;
			}
		}
		return null;
	}

	public boolean isOvenAvailable() {
		for (Oven oven : ovens) {
			if (oven.isEmpty()) {
				return true;
			}
		}
		return false;
	}

	public boolean isOvenAvailable(int id) {
		return ovens.get(id - 1).isEmpty();
	}

	public OrderLineEntity freeOven(int id) {
		if(!(1 <= id && id <= ovens.size())) {
			throw new IllegalArgumentException("Invalid Oven ID");
		}
		return ovens.get(id - 1).free();
	}

	public ArrayList<Oven> getOvens() {
		return ovens;
	}

	public void updateOvenTimers() {
		for (Oven oven: ovens) {
			if (oven.getStatus() == Status.OCCUPIED) {
				oven.decreaseRemainingTime();
			}
		}
	}
}

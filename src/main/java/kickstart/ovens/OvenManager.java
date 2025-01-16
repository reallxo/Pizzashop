package kickstart.ovens;

import kickstart.order.OrderLineEntity;
import kickstart.order.OrderService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;

@Component
public class OvenManager {
	private HashMap<String, ArrayList<Oven>> ovensByLocation;
	private HashMap<String,Integer> ovensOverload;
	private OrderService orderService;

	public OvenManager(OrderService orderService) {
		this.ovensByLocation = new HashMap<>();
		this.ovensOverload = new HashMap<String, Integer>();
		this.orderService = orderService;

		/**
		 * initialize oven hashmap by location, every location starts with 4 ovens
		 */
		ovensByLocation.put("Suedvorstadt",new ArrayList<>());
		ovensByLocation.put("Altstadt",new ArrayList<>());
		ovensByLocation.put("Neustadt",new ArrayList<>());

		for (String location : ovensByLocation.keySet()) {
			for (int i = 1; i <= 4; i++) {
				ovensByLocation.get(location).add(new Oven (i));
			}
		}

		/**
		 * initialize oven overload with 0.
		 */
		ovensOverload.put("Suedvorstadt",0);
		ovensOverload.put("Altstadt",0);
		ovensOverload.put("Neustadt",0);


	}

	public int getOverloadCount(String location) {
		return ovensOverload.get(location);
	}
	/**
	 * helper method to get oven list for a location
	 * @param location
	 * @return oven list
	 */
	public ArrayList<Oven> getOvenListForLocation(String location) {
		if (!ovensByLocation.containsKey(location)) {
			throw new IllegalArgumentException("Location " + location + " does not exist!");
		}
		return ovensByLocation.get(location);
	}


	/**
	 *
	 * adds new Oven to given location, if location does not exist
	 */
	public void addOven(String location) {
		if (ovensByLocation.containsKey(location)) {
			ArrayList<Oven> ovens = ovensByLocation.get(location);
			ovens.add(new Oven(ovens.size() + 1));

			ovensOverload.put(location,0);
		} else throw new IllegalArgumentException("Location " + location + " does not exist!");
	}

	/**
	 *
	 * checks if locations exists and if list is not empty, if true removes oven.
	 */
	public void removeOven(String location) {
		if (!ovensByLocation.containsKey(location)) {
			throw new IllegalArgumentException("Location " + location + " does not exist!");
		}
		ArrayList<Oven> ovens = ovensByLocation.get(location);

		if (ovens.size() > 1 && isOvenRemovable(location)) {
			ovens.remove(ovens.size() - 1);
			ovensOverload.put(location,0);
		}
	}

    /// TO DO
	public void occupyOven(String location, OrderLineEntity orderLine) {
		Oven oven = findOven(location);
		if(oven != null) {
			oven.occupy(orderLine);
		}
	}
	// TO DO
	public void occupyOven(String location,int id, OrderLineEntity orderLine) {
		ArrayList<Oven> ovens = getOvenListForLocation(location);
		ovens.get(id - 1).occupy(orderLine);
	}

	private Oven findOven(String location) {
		ArrayList<Oven> ovens = getOvenListForLocation(location);

		for (Oven oven : ovens) {
			if(oven.isEmpty()){
				return oven;
			}
		}
		return null;
	}

	public boolean isOvenRemovable(String location) {
		ArrayList<Oven> ovens = getOvenListForLocation(location);
		Oven oven = ovens.get(ovens.size() - 1 );
		if (oven.isEmpty()) {
			return true;
		}
		return false;
	}
	public boolean isOvenAvailable(String location) {
		ArrayList<Oven> ovens = getOvenListForLocation(location);

		for (Oven oven : ovens) {
			if (oven.isEmpty()) {
				return true;
			}
		}
		return false;
	}

	public void checkOverload(String location) {
		ArrayList<Oven> ovens = getOvenListForLocation(location);
		OrderLineEntity orderLine = orderService.getNextPizza();
		if(!isOvenAvailable(location) && orderLine != null) {
			ovensOverload.put(location, ovensOverload.get(location) + 1);
		}
	}

	public boolean isOvenAvailable(String location, int id) {
		ArrayList<Oven> ovens = getOvenListForLocation(location);

		return ovens.get(id - 1).isEmpty();
	}

	public OrderLineEntity freeOven(String location, int id) {
		ArrayList<Oven> ovens = getOvenListForLocation(location);

		if(!(1 <= id && id <= ovens.size())) {
			throw new IllegalArgumentException("Invalid Oven ID");
		}
		return ovens.get(id - 1).free();
	}

	public ArrayList<Oven> getOvens(String location) {
		ArrayList<Oven> ovens = getOvenListForLocation(location);

		return ovens;
	}

	public void updateOvenTimers() {
		for (String location : ovensByLocation.keySet()) {
			ArrayList<Oven> ovens = ovensByLocation.get(location);
			for (Oven oven: ovens) {
				if (oven.getStatus() == Status.OCCUPIED) {
					oven.decreaseRemainingTime();
				}
		}

		}
	}
}

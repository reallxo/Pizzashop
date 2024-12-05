package kickstart.ovens;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class OvenManager {
	private HashMap<Integer, Oven> ovens;

	public OvenManager() {
		this.ovens = new HashMap<>();

		for (int i = 1; i <= 4; i++) { //hardcoded maximale öfen
			ovens.put(i, new Oven(i));
		}
	}

	public boolean occupyOven(int id) {
		return ovens.get(id).occupy();
	}

	public void freeOven(int id) {
		Oven oven = ovens.get(id);
		if (oven.getStatus() == Oven.Status.FINISHED) {
			ovens.get(id).free();
		}
	}

	public Map<Integer, Oven> getOvens() {
		return ovens;
	}

	public void updateOvenTimers() {
		for (Oven oven: ovens.values()) {
			if (oven.getStatus() == Oven.Status.OCCUPIED) {
				oven.decreaseRemainingTime();
			}
		}
	}
}

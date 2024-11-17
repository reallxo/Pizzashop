package kickstart.ovens;

public class Oven {
	private int id;
	private int remainingTime;
	private Status status;

	public Oven(int id) {
		this.id = id;
		this.status = Status.FREI;
		this.remainingTime = 0;
	}

	public enum Status {
		FREI, BELEGT, FERTIG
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

	public void occupy() {
		if (status == Status.FREI) {
			remainingTime = 300;
			status = Status.BELEGT;
		}
	}

	public void free() {
		if (status == Status.FERTIG) {
			status = Status.FREI;
		}
	}

	public void decreaseRemainingTime() {
		if (remainingTime > 0) {
			remainingTime--;
		}
		if (remainingTime == 0) {
			status = Status.FERTIG;
		}
	}
}

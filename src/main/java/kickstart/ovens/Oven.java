package kickstart.ovens;

public class Oven {
	private int id;
	private int remainingTime;
	private Status status;

	public Oven(int id) {
		this.id = id;
		this.status = Status.EMPTY;
		this.remainingTime = 0;
	}

	public enum Status {
		EMPTY, OCCUPIED, FINISHED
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

	public boolean occupy() {
		if (status == Status.EMPTY) {
			remainingTime = 10;
			status = Status.OCCUPIED;
			return true;
		}
		return false;
	}

	public void free() {
		status = Status.EMPTY;
	}

	public void decreaseRemainingTime() {
		if (remainingTime > 0) {
			remainingTime--;
		}else {
			status = Status.FINISHED;
		}
	}
}

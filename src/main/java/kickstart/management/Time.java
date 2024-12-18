package kickstart.management;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;

public class Time {
	private LocalDate currentTime;


	public Time() {
		this.currentTime = LocalDate.now();
	}

	/**
	 * return last calendar week and year
	 * @return array: [calendar week, year].
	 */
	public int[] getLastCalendarWeek() {

		WeekFields weekFields = WeekFields.of(Locale.getDefault());

		int currentWeek = currentTime.get(weekFields.weekOfWeekBasedYear());
		int currentYear = currentTime.getYear();


		int lastWeek = currentWeek - 1;
		int lastWeekYear = currentYear;

		if (currentWeek == 1) {
			LocalDate lastWeekDate = currentTime.minusWeeks(1);
			lastWeek = lastWeekDate.get(weekFields.weekOfWeekBasedYear());
			lastWeekYear = lastWeekDate.getYear();
		}

		return new int[]{lastWeek, lastWeekYear};
	}
	/**
	 * return current calendar week and year
	 * @return array: [calendar week, year].
	 */
	public int[] getCalendarWeek() {

		WeekFields weekFields = WeekFields.of(Locale.getDefault());


		int currentWeek = currentTime.get(weekFields.weekOfWeekBasedYear());
		int currentYear = currentTime.getYear();


		int week = currentWeek;
		int weekYear = currentYear;

		if (currentWeek == 1) {
			LocalDate WeekDate = currentTime;
			week = WeekDate.get(weekFields.weekOfWeekBasedYear());
			weekYear = WeekDate.getYear();
		}
		return new int[]{week, weekYear};
	}
}

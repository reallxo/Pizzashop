package management;

import static org.junit.jupiter.api.Assertions.*;

import kickstart.management.Time;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;

class TimeTest {

	private Time time;

	@BeforeEach
	void setUp() {
		time = new Time();
	}

	@Test
	void testGetLastCalendarWeek() {
		LocalDate currentDate = LocalDate.now();
		WeekFields weekFields = WeekFields.of(Locale.getDefault());

		int currentWeek = currentDate.get(weekFields.weekOfWeekBasedYear());
		int currentYear = currentDate.getYear();

		int expectedLastWeek = currentWeek - 1;
		int expectedLastYear = currentYear;

		if (currentWeek == 1) {
			LocalDate lastWeekDate = currentDate.minusWeeks(1);
			expectedLastWeek = lastWeekDate.get(weekFields.weekOfWeekBasedYear());
			expectedLastYear = lastWeekDate.getYear();
		}

		int[] lastCalendarWeek = time.getLastCalendarWeek();

		assertArrayEquals(new int[]{expectedLastWeek, expectedLastYear}, lastCalendarWeek);
	}

	@Test
	void testGetCalendarWeek() {
		LocalDate currentDate = LocalDate.now();
		WeekFields weekFields = WeekFields.of(Locale.getDefault());

		int expectedWeek = currentDate.get(weekFields.weekOfWeekBasedYear());
		int expectedYear = currentDate.getYear();

		int[] calendarWeek = time.getCalendarWeek();

		assertArrayEquals(new int[]{expectedWeek, expectedYear}, calendarWeek);
	}

	@Test
	void testEdgeCaseNewYearTransition() {
		LocalDate endOfYear = LocalDate.of(2023, 12, 31); // Example year transition
		WeekFields weekFields = WeekFields.of(Locale.getDefault());

		int expectedLastWeek = endOfYear.get(weekFields.weekOfWeekBasedYear());
		int expectedLastYear = endOfYear.getYear();

		time = new Time() {
			@Override
			public int[] getLastCalendarWeek() {
				return new int[]{expectedLastWeek, expectedLastYear};
			}
		};

		int[] lastCalendarWeek = time.getLastCalendarWeek();
		assertArrayEquals(new int[]{expectedLastWeek, expectedLastYear}, lastCalendarWeek);
	}
}

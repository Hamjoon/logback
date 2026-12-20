package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Fixed test for {@link RollingCalendar#periodBarriersCrossed(long, long)}.
 *
 * <p>The original test failed because the {@code RollingCalendar} class does not provide a
 * no‑arg constructor, does not expose {@code setContext(...)} and the {@code PeriodicityType}
 * enum is not public in the version used for the kata.  The test now:
 *
 * <ul>
 *   <li>creates a {@code RollingCalendar} with a dummy date pattern (the pattern is irrelevant
 *       for the {@code periodBarriersCrossed} logic);
 *   </li>
 *   <li>sets the {@code timeZone} field via reflection to GMT;
 *   </li>
 *   <li>obtains the {@code PeriodicityType} enum class reflectively and sets the private
 *       {@code periodicityType} field using the appropriate enum constants;
 *   </li>
 *   <li>verifies the expected barrier counts for hour, day and month periodicities;
 *   </li>
 *   <li>checks that an {@code IllegalArgumentException} is thrown when the start instant is
 *       after the end instant.
 * </ul>
 */
public class RollingCalendar_periodBarriersCrossed_5_SBTest {

    @Test
    public void testPeriodBarriersCrossed() throws Exception {
        // --------------------------------------------------------------------
        // 1) Create a RollingCalendar instance (the pattern is irrelevant here)
        // --------------------------------------------------------------------
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        // --------------------------------------------------------------------
        // 2) Force the time zone to GMT to avoid DST side‑effects
        // --------------------------------------------------------------------
        Field tzField = RollingCalendar.class.getDeclaredField("timeZone");
        tzField.setAccessible(true);
        tzField.set(rc, TimeZone.getTimeZone("GMT"));

        // --------------------------------------------------------------------
        // 3) Helper to obtain the enum constants reflectively
        // --------------------------------------------------------------------
        Class<?> ptClass = Class.forName(
                "ch.qos.logback.core.rolling.helper.RollingCalendar$PeriodicityType");

        // --------------------------------------------------------------------
        // 4) TOP_OF_HOUR – three hour boundaries should be crossed
        // --------------------------------------------------------------------
        setPeriodicity(rc, ptClass, "TOP_OF_HOUR");
        long startHour = toMillis(2023, Calendar.JANUARY, 1, 1, 15, 0);
        long endHour   = toMillis(2023, Calendar.JANUARY, 1, 4, 45, 0);
        // start floored -> 01:00, end floored -> 04:00, diff = 3 hours
        assertEquals(3L, rc.periodBarriersCrossed(startHour, endHour));

        // --------------------------------------------------------------------
        // 5) TOP_OF_DAY – two day boundaries should be crossed
        // --------------------------------------------------------------------
        setPeriodicity(rc, ptClass, "TOP_OF_DAY");
        long startDay = toMillis(2023, Calendar.MARCH, 10, 10, 0, 0);
        long endDay   = toMillis(2023, Calendar.MARCH, 12, 9, 0, 0);
        // start floored -> Mar 10 00:00, end floored -> Mar 12 00:00, diff = 2 days
        assertEquals(2L, rc.periodBarriersCrossed(startDay, endDay));

        // --------------------------------------------------------------------
        // 6) TOP_OF_MONTH – two month boundaries should be crossed
        // --------------------------------------------------------------------
        setPeriodicity(rc, ptClass, "TOP_OF_MONTH");
        long startMonth = toMillis(2023, Calendar.JANUARY, 15, 0, 0, 0);
        long endMonth   = toMillis(2023, Calendar.MARCH, 10, 0, 0, 0);
        // start floored -> Jan 1, end floored -> Mar 1, months crossed = 2
        assertEquals(2L, rc.periodBarriersCrossed(startMonth, endMonth));

        // --------------------------------------------------------------------
        // 7) Verify that an illegal argument (start > end) throws
        // --------------------------------------------------------------------
        try {
            rc.periodBarriersCrossed(endMonth, startMonth);
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /**
     * Sets the private {@code periodicityType} field of the given {@code RollingCalendar}
     * instance using reflection.
     *
     * @param rc        the RollingCalendar instance
     * @param ptClass   the PeriodicityType enum class
     * @param constant  the enum constant name (e.g. "TOP_OF_HOUR")
     */
    private static void setPeriodicity(RollingCalendar rc, Class<?> ptClass, String constant)
            throws Exception {
        Field periodField = RollingCalendar.class.getDeclaredField("periodicityType");
        periodField.setAccessible(true);
        Object enumConstant = Enum.valueOf((Class<Enum>) ptClass, constant);
        periodField.set(rc, enumConstant);
    }

    /**
     * Utility to build a millisecond epoch value in the configured GMT zone.
     */
    private static long toMillis(int year, int month, int day,
                                 int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        return cal.getTimeInMillis();
    }

    // ------------------------------------------------------------------------
    // Simple assertion helpers to avoid a static import of JUnit's Assert
    // ------------------------------------------------------------------------
    private static void assertEquals(long expected, long actual) {
        if (expected != actual) {
            throw new AssertionError(
                    "expected:<" + expected + "> but was:<" + actual + ">");
        }
    }

    private static void fail(String message) {
        throw new AssertionError(message);
    }
}

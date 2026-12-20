package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link RollingCalendar#periodBarriersCrossed(long, long)}.
 * The test covers three scenarios:
 * <ul>
 *   <li>No barrier crossed when start and end are within the same period.</li>
 *   <li>Exactly one barrier crossed when the interval spans a single period boundary.</li>
 *   <li>Multiple barriers crossed when the interval spans several period boundaries.</li>
 * </ul>
 */
public class RollingCalendar_periodBarriersCrossed_5_STest {

    @Test
    public void testPeriodBarriersCrossed() {
        // Use UTC to avoid DST complications.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar cal = Calendar.getInstance(utc);
        cal.setLenient(false);

        // Helper to create a RollingCalendar for daily rolling (date pattern ".yyyy-MM-dd").
        // The RollingCalendar constructor that matches the library signature is
        // RollingCalendar(String datePattern, TimeZone tz, Locale locale).
        RollingCalendar dailyCalendar = new RollingCalendar("'.'yyyy-MM-dd", utc, Locale.US);
        // Provide a context (required by ContextAwareBase) – a simple ContextBase is sufficient.
        dailyCalendar.setContext(new ContextBase());

        // 1) Same day – no barrier should be crossed.
        cal.set(2022, Calendar.JANUARY, 1, 10, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startSameDay = cal.getTimeInMillis();

        cal.set(2022, Calendar.JANUARY, 1, 12, 0, 0);
        long endSameDay = cal.getTimeInMillis();

        assertEquals("No barrier should be crossed within the same day",
                0L, dailyCalendar.periodBarriersCrossed(startSameDay, endSameDay));

        // 2) Exactly one day boundary crossed.
        cal.set(2022, Calendar.JANUARY, 1, 0, 0, 0);
        long startOneDay = cal.getTimeInMillis();

        cal.set(2022, Calendar.JANUARY, 2, 0, 0, 0);
        long endOneDay = cal.getTimeInMillis();

        assertEquals("Exactly one barrier should be crossed between consecutive midnights",
                1L, dailyCalendar.periodBarriersCrossed(startOneDay, endOneDay));

        // 3) Multiple day boundaries crossed (3 days → 3 barriers).
        cal.set(2022, Calendar.JANUARY, 1, 0, 0, 0);
        long startMultiDay = cal.getTimeInMillis();

        cal.set(2022, Calendar.JANUARY, 4, 0, 0, 0);
        long endMultiDay = cal.getTimeInMillis();

        assertEquals("Three barriers should be crossed from Jan 1 to Jan 4",
                3L, dailyCalendar.periodBarriersCrossed(startMultiDay, endMultiDay));
    }
}

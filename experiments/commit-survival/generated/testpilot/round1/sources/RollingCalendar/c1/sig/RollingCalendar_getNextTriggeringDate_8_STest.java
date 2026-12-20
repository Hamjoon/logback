package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import java.time.Instant;
import java.util.Locale;
import java.util.TimeZone;
import static org.junit.Assert.*;

public class RollingCalendar_getNextTriggeringDate_8_STest {

    @Test
    public void testGetNextTriggeringDate() {
        // Use a simple daily pattern and UTC to avoid timezone/DST complications
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd", TimeZone.getTimeZone("UTC"), Locale.US);

        // An arbitrary instant during the day
        Instant now = Instant.parse("2023-01-01T10:15:30Z");

        // The method under test
        Instant nextTrigger = rc.getNextTriggeringDate(now);

        // Expected: the start of the next day (midnight UTC)
        Instant expected = Instant.parse("2023-01-02T00:00:00Z");

        assertEquals("The next triggering date should be the start of the following day", expected, nextTrigger);
    }
}

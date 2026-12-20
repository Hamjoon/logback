package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link RollingCalendar#getEndOfNextNthPeriod(java.time.Instant, int)}.
 */
public class RollingCalendar_getEndOfNextNthPeriod_7_STest {

    @Test
    public void testGetEndOfNextNthPeriod() {
        // Arrange – a RollingCalendar configured for daily periods in UTC
        RollingCalendar rc = new RollingCalendar();
        rc.setDatePattern("yyyy-MM-dd");                     // daily granularity
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));         // deterministic zone
        rc.setContext(Mockito.mock(Context.class));          // context not used for calculation

        Instant baseInstant = Instant.parse("2023-01-01T10:15:30Z");

        // Act & Assert – 1 period ahead should be the start of the next day
        Instant expectedNextDay = Instant.parse("2023-01-02T00:00:00Z");
        assertEquals(expectedNextDay, rc.getEndOfNextNthPeriod(baseInstant, 1));

        // Act & Assert – 2 periods ahead should be the start of the day after next
        Instant expectedTwoDaysLater = Instant.parse("2023-01-03T00:00:00Z");
        assertEquals(expectedTwoDaysLater, rc.getEndOfNextNthPeriod(baseInstant, 2));
    }
}

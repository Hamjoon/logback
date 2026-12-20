package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.time.Instant;
import java.util.TimeZone;
import static org.junit.Assert.*;

public class RollingCalendar_getNextTriggeringDate_8_STest {

    @Test
    public void testGetNextTriggeringDate() {
        // Arrange – create a RollingCalendar that rolls over daily at UTC midnight
        RollingCalendar rc = new RollingCalendar();
        // Provide a minimal Context (mock is sufficient)
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        rc.setContext(mockContext);
        rc.setDatePattern("'.'yyyy-MM-dd");               // daily pattern
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));      // deterministic timezone
        rc.start();                                       // initialise internal state

        // Input instant: 2023‑03‑15T10:23:45Z (some time during the day)
        Instant input = Instant.parse("2023-03-15T10:23:45Z");
        // Expected next triggering instant: start of the next day (2023‑03‑16T00:00:00Z)
        Instant expected = Instant.parse("2023-03-16T00:00:00Z");

        // Act
        Instant actual = rc.getNextTriggeringDate(input);

        // Assert
        assertEquals("The next triggering date should be the start of the following UTC day",
                     expected, actual);
    }
}

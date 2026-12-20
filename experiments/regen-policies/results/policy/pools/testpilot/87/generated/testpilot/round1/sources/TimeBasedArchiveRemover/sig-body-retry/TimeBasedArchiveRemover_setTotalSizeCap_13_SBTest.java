package ch.qos.logback.core.rolling.helper;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_setTotalSizeCap_13_SBTest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Arrange: create the remover with the required constructor arguments
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
        RollingCalendar rollingCalendar = new RollingCalendar();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        long expectedCap = 123_456_789L; // arbitrary non‑zero value

        // Act: set the total size cap
        remover.setTotalSizeCap(expectedCap);

        // Assert: the private field `totalSizeCap` now holds the expected value
        java.lang.reflect.Field totalSizeCapField = TimeBasedArchiveRemover.class
                .getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long actualCap = totalSizeCapField.getLong(remover);

        assertEquals("totalSizeCap should be set to the provided value", expectedCap, actualCap);
    }
}

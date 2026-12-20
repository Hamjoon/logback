package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedArchiveRemover#setTotalSizeCap(long)}.
 */
public class TimeBasedArchiveRemover_setTotalSizeCap_13_SBTest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Arrange: create the remover with the required constructor arguments
        ContextBase context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);
        RollingCalendar rollingCalendar = new RollingCalendar();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        long expectedCap = 10L * 1024 * 1024; // 10 MiB

        // Act: set the total size cap
        remover.setTotalSizeCap(expectedCap);

        // Assert: the private field 'totalSizeCap' now holds the expected value
        Field totalSizeCapField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long actualCap = (Long) totalSizeCapField.get(remover);
        assertEquals("The totalSizeCap field should be set to the value passed to setTotalSizeCap",
                     expectedCap, actualCap);
    }
}

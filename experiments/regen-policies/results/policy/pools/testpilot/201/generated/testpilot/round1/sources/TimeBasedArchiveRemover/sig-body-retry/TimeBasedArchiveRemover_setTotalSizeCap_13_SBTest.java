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
        // Arrange – create the required constructor arguments
        ContextBase context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern, context);
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        long expectedCap = 12_345L;

        // Act
        remover.setTotalSizeCap(expectedCap);

        // Assert – use reflection to read the private field
        Field totalSizeCapField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long actualCap = (Long) totalSizeCapField.get(remover);

        assertEquals(
                "The totalSizeCap field should be set to the value passed to setTotalSizeCap",
                expectedCap,
                actualCap);
    }
}

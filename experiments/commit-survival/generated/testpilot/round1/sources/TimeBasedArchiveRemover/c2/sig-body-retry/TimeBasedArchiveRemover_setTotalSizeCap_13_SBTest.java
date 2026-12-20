package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedArchiveRemover#setTotalSizeCap(long)}.
 */
public class TimeBasedArchiveRemover_setTotalSizeCap_13_SBTest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Arrange: create the remover instance with the required constructor arguments.
        // The actual values of the arguments are irrelevant for this test because
        // setTotalSizeCap does not use them.
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", false);
        RollingCalendar rollingCalendar = new RollingCalendar();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // Use reflection to obtain the private field that stores the cap
        Field capField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        capField.setAccessible(true);

        // Assert the default value (should be 0L according to the source code contract)
        long defaultCap = (Long) capField.get(remover);
        assertEquals("Default totalSizeCap should be 0", 0L, defaultCap);

        // Act: set a new total size cap
        long newCap = 12345L;
        remover.setTotalSizeCap(newCap);

        // Assert: the internal field reflects the new value
        long actualCap = (Long) capField.get(remover);
        assertEquals("totalSizeCap should be updated by setTotalSizeCap", newCap, actualCap);
    }
}

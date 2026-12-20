package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link TimeBasedArchiveRemover#setTotalSizeCap(long)}.
 */
public class TimeBasedArchiveRemover_setTotalSizeCap_13_STest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Arrange
        // The constructor of TimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar.
        // For this unit‑test we only need the object to exist so that we can call setTotalSizeCap.
        // Passing null for both arguments is safe because setTotalSizeCap does not touch them.
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(null, null);
        long expectedCap = 12_345L;

        // Act
        remover.setTotalSizeCap(expectedCap);

        // Assert – use reflection to verify the private field was updated
        Field totalSizeCapField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long actualCap = (Long) totalSizeCapField.get(remover);

        assertEquals(
                "The totalSizeCap field should be set to the value passed to setTotalSizeCap",
                expectedCap,
                actualCap
        );
    }
}

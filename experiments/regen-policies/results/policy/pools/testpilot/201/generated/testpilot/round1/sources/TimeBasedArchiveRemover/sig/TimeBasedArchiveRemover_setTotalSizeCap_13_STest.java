package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedArchiveRemover#setTotalSizeCap(long)}.
 */
public class TimeBasedArchiveRemover_setTotalSizeCap_13_STest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Arrange: create the remover instance
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();

        // Act: set a concrete total size cap (e.g., 10 MB)
        long expectedCap = 10L * 1024L * 1024L; // 10 MiB
        remover.setTotalSizeCap(expectedCap);

        // Assert: the private field `totalSizeCap` must contain the value we set.
        // We use reflection because the field is private and there is no public getter.
        Field totalSizeCapField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long actualCap = (Long) totalSizeCapField.get(remover);

        assertEquals("The totalSizeCap field should be updated by setTotalSizeCap(long)",
                     expectedCap, actualCap);
    }
}

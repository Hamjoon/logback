package ch.qos.logback.core.rolling.helper;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_setTotalSizeCap_13_SBTest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Arrange: create the remover and define a size cap
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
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

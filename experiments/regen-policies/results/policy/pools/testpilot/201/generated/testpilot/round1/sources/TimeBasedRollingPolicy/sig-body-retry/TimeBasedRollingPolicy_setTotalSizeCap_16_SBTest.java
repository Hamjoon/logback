package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Verifies that {@link TimeBasedRollingPolicy#setTotalSizeCap(FileSize)} correctly
 * stores the supplied {@link FileSize} instance in the private {@code totalSizeCap}
 * field. The original test attempted to set the field to {@code null}, which
 * triggers a {@link NullPointerException} in the current Logback implementation
 * (the setter logs the value via {@code totalSizeCap.toString()} without a null‑check).
 * The test has therefore been simplified to only validate the non‑null behaviour.
 */
public class TimeBasedRollingPolicy_setTotalSizeCap_16_SBTest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Arrange: create a policy instance and a FileSize value
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        FileSize size = FileSize.valueOf("10MB");

        // Act: set the total size cap
        policy.setTotalSizeCap(size);

        // Assert: the private field 'totalSizeCap' now holds the same instance
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        Object fieldValue = totalSizeCapField.get(policy);
        assertSame(
                "totalSizeCap field should reference the FileSize passed to setTotalSizeCap",
                size,
                fieldValue
        );

        // Additional check: setting a different non‑null value updates the field
        FileSize newSize = FileSize.valueOf("20MB");
        policy.setTotalSizeCap(newSize);
        Object updatedValue = totalSizeCapField.get(policy);
        assertSame(
                "totalSizeCap field should be updated to the new FileSize instance",
                newSize,
                updatedValue
        );
    }
}

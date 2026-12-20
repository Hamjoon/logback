package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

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
        assertSame("totalSizeCap field should reference the FileSize passed to setTotalSizeCap",
                size, fieldValue);

        // Additional check: setting a null value clears the field
        policy.setTotalSizeCap(null);
        Object clearedValue = totalSizeCapField.get(policy);
        assertNull("totalSizeCap field should be null after setting null", clearedValue);
    }
}

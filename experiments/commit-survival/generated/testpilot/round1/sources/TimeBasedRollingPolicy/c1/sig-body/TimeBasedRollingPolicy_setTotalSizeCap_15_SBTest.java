package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedRollingPolicy#setTotalSizeCap(FileSize)}.
 */
public class TimeBasedRollingPolicy_setTotalSizeCap_15_SBTest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Arrange: create a policy instance and two different size caps
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        FileSize firstCap = FileSize.valueOf("10MB");
        FileSize secondCap = FileSize.valueOf("20MB");

        // Act: set the first cap
        policy.setTotalSizeCap(firstCap);

        // Assert: the private field 'totalSizeCap' now holds the first value
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        Object fieldValue = totalSizeCapField.get(policy);
        assertNotNull("totalSizeCap should not be null after setting", fieldValue);
        assertEquals("totalSizeCap should match the value set", firstCap, fieldValue);

        // Act: set a different cap
        policy.setTotalSizeCap(secondCap);

        // Assert: the field reflects the new value
        Object newFieldValue = totalSizeCapField.get(policy);
        assertEquals("totalSizeCap should be updated to the new value", secondCap, newFieldValue);
    }
}

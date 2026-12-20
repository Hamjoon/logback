package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTotalSizeCap_15_STest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // 1. Set a non‑null size and verify it is stored correctly via reflection
        FileSize tenMegabytes = FileSize.valueOf("10MB");
        policy.setTotalSizeCap(tenMegabytes);

        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        Object storedValue = totalSizeCapField.get(policy);
        assertEquals("The totalSizeCap should be the value that was set", tenMegabytes, storedValue);

        // 2. Set the size to null and verify the field is cleared via reflection
        policy.setTotalSizeCap(null);
        Object clearedValue = totalSizeCapField.get(policy);
        assertNull("The totalSizeCap should be null after setting a null value", clearedValue);
    }
}

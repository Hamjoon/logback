package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTotalSizeCap_16_STest {

    /**
     * Utility that uses reflection to read the private {@code totalSizeCap}
     * field from a {@link TimeBasedRollingPolicy} instance.
     */
    private static FileSize getTotalSizeCapViaReflection(TimeBasedRollingPolicy<?> policy) {
        try {
            Field f = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
            f.setAccessible(true);
            return (FileSize) f.get(policy);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access totalSizeCap field via reflection", e);
        }
    }

    @Test
    public void testSetTotalSizeCap() {
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Define a concrete FileSize (10 MB) and set it
        FileSize tenMegabytes = new FileSize(10 * 1024 * 1024);
        policy.setTotalSizeCap(tenMegabytes);

        // Verify that the internal field now holds the same instance that was set
        assertEquals("TotalSizeCap should be the value that was set",
                tenMegabytes, getTotalSizeCapViaReflection(policy));

        // Setting a different size should replace the previous value
        FileSize oneMegabyte = new FileSize(1 * 1024 * 1024);
        policy.setTotalSizeCap(oneMegabyte);
        assertEquals("TotalSizeCap should be updated to the new value",
                oneMegabyte, getTotalSizeCapViaReflection(policy));

        // Setting null should clear the value (the policy allows null, which means “no cap”)
        policy.setTotalSizeCap(null);
        assertNull("TotalSizeCap should be null after setting null",
                getTotalSizeCapViaReflection(policy));
    }
}

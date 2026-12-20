package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTotalSizeCap_15_SBTest {

    /**
     * Retrieves the {@code totalSizeCap} field from a {@link TimeBasedRollingPolicy}
     * instance via reflection. This is necessary because the public getter
     * {@code getTotalSizeCap()} is not available in the version of Logback that
     * the test suite is compiled against.
     */
    private static FileSize getTotalSizeCapViaReflection(TimeBasedRollingPolicy<?> policy) {
        try {
            Field field = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
            field.setAccessible(true);
            return (FileSize) field.get(policy);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access totalSizeCap field via reflection", e);
        }
    }

    @Test
    public void testSetTotalSizeCap() {
        // Create a raw‑type instance of the policy (the generic type is not relevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Initially the totalSizeCap should be null
        assertNull("totalSizeCap should be null before it is set",
                getTotalSizeCapViaReflection(policy));

        // Set a concrete size and verify that the field contains the same instance
        FileSize size = new FileSize(2L * 1024L * 1024L); // 2 MiB
        policy.setTotalSizeCap(size);
        assertEquals("totalSizeCap should be the value that was set",
                size, getTotalSizeCapViaReflection(policy));

        // Setting the cap to null should clear the field
        policy.setTotalSizeCap(null);
        assertNull("totalSizeCap should be null after being cleared",
                getTotalSizeCapViaReflection(policy));
    }
}

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTotalSizeCap_15_STest {

    /**
     * Helper that reads the private {@code totalSizeCap} field from a {@link TimeBasedRollingPolicy}
     * instance via reflection.
     */
    private static FileSize getTotalSizeCapViaReflection(TimeBasedRollingPolicy<?> policy) throws Exception {
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        field.setAccessible(true);
        return (FileSize) field.get(policy);
    }

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Create a policy instance (generic type can be Object for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        // Provide a context to make the instance look like a real, initialized policy.
        policy.setContext(new ContextBase());

        // 1. Set a non‑null size cap and verify the internal field stores the same instance.
        FileSize sizeCap = FileSize.valueOf("10MB");
        policy.setTotalSizeCap(sizeCap);
        assertEquals("The totalSizeCap should be stored unchanged",
                sizeCap, getTotalSizeCapViaReflection(policy));

        // 2. Set the cap to null and verify the internal field reflects the null value.
        policy.setTotalSizeCap(null);
        assertNull("Setting a null totalSizeCap should result in a null internal field",
                getTotalSizeCapViaReflection(policy));
    }
}

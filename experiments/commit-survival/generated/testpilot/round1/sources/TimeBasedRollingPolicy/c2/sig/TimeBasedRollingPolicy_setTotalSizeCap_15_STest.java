package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTotalSizeCap_15_STest {

    @Test
    public void testSetTotalSizeCap() {
        // Create a policy instance (generic type can be Object for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        // A context is not strictly required for setTotalSizeCap, but providing one makes the
        // instance look like a real, initialized policy and avoids any lazy‑initialisation side‑effects.
        policy.setContext(new ContextBase());

        // 1. Set a non‑null size cap and verify the getter returns the same instance.
        FileSize sizeCap = FileSize.valueOf("10MB");
        policy.setTotalSizeCap(sizeCap);
        assertEquals("The totalSizeCap should be stored unchanged", sizeCap, policy.getTotalSizeCap());

        // 2. Set the cap to null and verify the getter reflects the null value.
        policy.setTotalSizeCap(null);
        assertNull("Setting a null totalSizeCap should result in a null getter", policy.getTotalSizeCap());
    }
}

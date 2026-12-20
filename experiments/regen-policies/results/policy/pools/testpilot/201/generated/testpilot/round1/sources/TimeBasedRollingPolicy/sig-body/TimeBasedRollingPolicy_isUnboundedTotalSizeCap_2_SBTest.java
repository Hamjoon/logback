package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_2_SBTest {

    @Test
    public void testIsUnboundedTotalSizeCap() throws Exception {
        // Create a raw instance of the policy (generic type is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // --------------------------------------------------------------------
        // Obtain the sentinel value UNBOUNDED_TOTAL_SIZE_CAP via reflection.
        // It is a private static final long in TimeBasedRollingPolicy.
        // --------------------------------------------------------------------
        Field unboundedField = TimeBasedRollingPolicy.class.getDeclaredField("UNBOUNDED_TOTAL_SIZE_CAP");
        unboundedField.setAccessible(true);
        long unboundedCap = (Long) unboundedField.get(null);

        // --------------------------------------------------------------------
        // Access the protected totalSizeCap field so we can inject test values.
        // --------------------------------------------------------------------
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);

        // ------------------------------
        // 1) totalSizeCap == UNBOUNDED
        // ------------------------------
        totalSizeCapField.set(policy, new FileSize(unboundedCap));
        assertTrue("When totalSizeCap equals UNBOUNDED_TOTAL_SIZE_CAP, isUnboundedTotalSizeCap() must return true",
                policy.isUnboundedTotalSizeCap());

        // ------------------------------
        // 2) totalSizeCap is a finite size
        // ------------------------------
        totalSizeCapField.set(policy, new FileSize(1024L)); // 1 KiB
        assertFalse("When totalSizeCap is a finite value, isUnboundedTotalSizeCap() must return false",
                policy.isUnboundedTotalSizeCap());
    }
}

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that {@link TimeBasedRollingPolicy#isUnboundedTotalSizeCap()} correctly
 * reports whether the {@code totalSizeCap} is set to the sentinel value that
 * represents an unbounded cap.
 *
 * <p>The original test tried to obtain the sentinel via reflection on a
 * private field {@code UNBOUNDED_TOTAL_SIZE_CAP}.  In recent Logback versions
 * that field no longer exists, causing a {@code NoSuchFieldException}.  The
 * implementation of {@code isUnboundedTotalSizeCap()} simply checks whether
 * {@code totalSizeCap.getSize()} equals {@code Long.MAX_VALUE}, so we can
 * safely use that constant directly in the test.</p>
 */
public class TimeBasedRollingPolicy_isUnboundedTotalSizeCap_2_SBTest {

    @Test
    public void testIsUnboundedTotalSizeCap() throws Exception {
        // Create a raw instance of the policy (generic type is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // --------------------------------------------------------------------
        // Access the protected totalSizeCap field so we can inject test values.
        // --------------------------------------------------------------------
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);

        // ------------------------------
        // 1) totalSizeCap == UNBOUNDED (Long.MAX_VALUE)
        // ------------------------------
        totalSizeCapField.set(policy, new FileSize(Long.MAX_VALUE));
        assertTrue(
                "When totalSizeCap equals the unbounded sentinel (Long.MAX_VALUE), "
                        + "isUnboundedTotalSizeCap() must return true",
                policy.isUnboundedTotalSizeCap());

        // ------------------------------
        // 2) totalSizeCap is a finite size
        // ------------------------------
        totalSizeCapField.set(policy, new FileSize(1024L)); // 1 KiB
        assertFalse(
                "When totalSizeCap is a finite value, isUnboundedTotalSizeCap() must return false",
                policy.isUnboundedTotalSizeCap());
    }
}

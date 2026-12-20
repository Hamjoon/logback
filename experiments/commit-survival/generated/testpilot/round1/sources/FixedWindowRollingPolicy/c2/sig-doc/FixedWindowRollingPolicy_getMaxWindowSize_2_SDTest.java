package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxWindowSize_2_SDTest {

    /**
     * Exposes the protected {@code getMaxWindowSize()} method of {@link FixedWindowRollingPolicy}
     * via an anonymous subclass. The test verifies the default value (as defined by Logback)
     * and that the value changes when {@code setMaxIndex(int)} is invoked.
     */
    @Test
    public void testGetMaxWindowSize() {
        // Create an anonymous subclass that makes the protected method public
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy() {
            public int publicGetMaxWindowSize() {
                return super.getMaxWindowSize();
            }
        };

        // 1. Verify the default max window size (Logback's default is 7)
        int defaultSize = ((FixedWindowRollingPolicy) policy).publicGetMaxWindowSize();
        assertEquals("Default max window size should be 7", 7, defaultSize);

        // 2. Change the max index and verify the getter reflects the new value
        policy.setMaxIndex(3);
        int updatedSize = ((FixedWindowRollingPolicy) policy).publicGetMaxWindowSize();
        assertEquals("Max window size should reflect the value set via setMaxIndex", 3, updatedSize);

        // 3. Set a larger value to ensure the method works for arbitrary positive numbers
        policy.setMaxIndex(15);
        int largerSize = ((FixedWindowRollingPolicy) policy).publicGetMaxWindowSize();
        assertEquals("Max window size should be updated to the larger value", 15, largerSize);
    }
}

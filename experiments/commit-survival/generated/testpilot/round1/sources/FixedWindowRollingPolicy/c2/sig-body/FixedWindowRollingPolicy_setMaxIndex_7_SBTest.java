package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_setMaxIndex_7_SBTest {

    @Test
    public void testSetMaxIndex() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Access the private 'maxIndex' field via reflection
        Field maxIndexField = FixedWindowRollingPolicy.class.getDeclaredField("maxIndex");
        maxIndexField.setAccessible(true);

        // Verify the default value (as defined in the source, typically 7)
        int defaultValue = (int) maxIndexField.get(policy);
        assertEquals("Default maxIndex should be 7", 7, defaultValue);

        // Set a positive value and verify
        policy.setMaxIndex(15);
        int afterPositiveSet = (int) maxIndexField.get(policy);
        assertEquals("maxIndex should be updated to 15", 15, afterPositiveSet);

        // Set zero and verify
        policy.setMaxIndex(0);
        int afterZeroSet = (int) maxIndexField.get(policy);
        assertEquals("maxIndex should be updated to 0", 0, afterZeroSet);

        // Set a negative value and verify (the method does not guard against it)
        policy.setMaxIndex(-3);
        int afterNegativeSet = (int) maxIndexField.get(policy);
        assertEquals("maxIndex should be updated to -3", -3, afterNegativeSet);
    }
}

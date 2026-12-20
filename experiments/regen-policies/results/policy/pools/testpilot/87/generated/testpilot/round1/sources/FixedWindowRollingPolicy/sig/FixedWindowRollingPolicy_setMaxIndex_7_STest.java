package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class FixedWindowRollingPolicy_setMaxIndex_7_STest {

    @Test
    public void testSetMaxIndex() throws Exception {
        // Create a new instance of the policy
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Access the private 'maxIndex' field via reflection
        Field maxIndexField = FixedWindowRollingPolicy.class.getDeclaredField("maxIndex");
        maxIndexField.setAccessible(true);

        // Capture the original value (the default defined by the class)
        int originalMaxIndex = (int) maxIndexField.get(policy);

        // Set a new max index value
        int newMaxIndex = originalMaxIndex + 5; // ensure a different value
        policy.setMaxIndex(newMaxIndex);

        // Verify that the internal field has been updated accordingly
        int updatedMaxIndex = (int) maxIndexField.get(policy);
        assertNotEquals("maxIndex should have changed after setMaxIndex()", originalMaxIndex, updatedMaxIndex);
        assertEquals("maxIndex should reflect the value passed to setMaxIndex()", newMaxIndex, updatedMaxIndex);
    }
}

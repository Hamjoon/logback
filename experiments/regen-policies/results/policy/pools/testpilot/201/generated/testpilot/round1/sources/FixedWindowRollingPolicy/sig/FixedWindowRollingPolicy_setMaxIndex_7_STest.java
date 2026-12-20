package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FixedWindowRollingPolicy#setMaxIndex(int)}.
 */
public class FixedWindowRollingPolicy_setMaxIndex_7_STest {

    @Test
    public void testSetMaxIndex() throws Exception {
        // Create a new policy instance
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Access the private 'maxIndex' field via reflection
        Field maxIndexField = FixedWindowRollingPolicy.class.getDeclaredField("maxIndex");
        maxIndexField.setAccessible(true);

        // Record the original value (Logback's default is 7)
        int originalMaxIndex = (int) maxIndexField.get(policy);

        // Choose a new value that is different from the default
        int newMaxIndex = originalMaxIndex == 10 ? 20 : 10;

        // Invoke the method under test
        policy.setMaxIndex(newMaxIndex);

        // Verify that the internal field has been updated
        int updatedMaxIndex = (int) maxIndexField.get(policy);
        assertEquals("maxIndex should be updated by setMaxIndex()", newMaxIndex, updatedMaxIndex);
        assertNotEquals("maxIndex should differ from the original value", originalMaxIndex, updatedMaxIndex);
    }
}

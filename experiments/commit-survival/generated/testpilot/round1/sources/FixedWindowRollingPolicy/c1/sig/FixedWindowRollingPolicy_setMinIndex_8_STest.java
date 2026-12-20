package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FixedWindowRollingPolicy#setMinIndex(int)}.
 */
public class FixedWindowRollingPolicy_setMinIndex_8_STest {

    @Test
    public void testSetMinIndex() throws Exception {
        // Arrange: create the policy instance
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Act: set a specific min index
        int expectedMinIndex = 7;
        policy.setMinIndex(expectedMinIndex);

        // Use reflection to read the private field 'minIndex'
        Field minIndexField = FixedWindowRollingPolicy.class.getDeclaredField("minIndex");
        minIndexField.setAccessible(true);
        int actualMinIndex = (int) minIndexField.get(policy);

        // Assert: the internal field reflects the value passed to setMinIndex
        assertEquals("The minIndex field should be set to the value supplied to setMinIndex",
                     expectedMinIndex, actualMinIndex);
    }
}

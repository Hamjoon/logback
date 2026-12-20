package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link FixedWindowRollingPolicy#setMinIndex(int)}.
 */
public class FixedWindowRollingPolicy_setMinIndex_8_SBTest {

    @Test
    public void testSetMinIndex() throws Exception {
        // Arrange: create a fresh policy instance
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Act: set a specific minimum index
        int expectedMinIndex = 7;
        policy.setMinIndex(expectedMinIndex);

        // Assert: the private field 'minIndex' must contain the value we set
        Field minIndexField = FixedWindowRollingPolicy.class.getDeclaredField("minIndex");
        minIndexField.setAccessible(true);
        int actualMinIndex = (int) minIndexField.get(policy);
        assertEquals("The minIndex field should be updated by setMinIndex()", expectedMinIndex, actualMinIndex);
    }
}

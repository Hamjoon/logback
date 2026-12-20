package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_setMinIndex_8_SBTest {

    @Test
    public void testSetMinIndex() throws Exception {
        // Arrange: create a new policy instance
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Act: set the min index to a known value
        int expectedMinIndex = 7;
        policy.setMinIndex(expectedMinIndex);

        // Assert: verify that the private field 'minIndex' was updated accordingly
        Field minIndexField = FixedWindowRollingPolicy.class.getDeclaredField("minIndex");
        minIndexField.setAccessible(true);
        int actualMinIndex = (int) minIndexField.get(policy);
        assertEquals("The minIndex field should be set to the value passed to setMinIndex()", 
                     expectedMinIndex, actualMinIndex);
    }
}

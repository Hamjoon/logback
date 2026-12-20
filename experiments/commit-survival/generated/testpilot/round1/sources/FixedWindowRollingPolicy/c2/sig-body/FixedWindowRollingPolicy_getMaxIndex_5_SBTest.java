package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxIndex_5_SBTest {

    @Test
    public void testGetMaxIndex() {
        // Arrange: create a FixedWindowRollingPolicy instance and configure maxIndex
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        int expectedMaxIndex = 12;
        policy.setMaxIndex(expectedMaxIndex);

        // Act: retrieve the maxIndex via the getter
        int actualMaxIndex = policy.getMaxIndex();

        // Assert: the getter should return the value that was set
        assertEquals("The getMaxIndex() method should return the value set via setMaxIndex()", 
                     expectedMaxIndex, actualMaxIndex);
    }
}

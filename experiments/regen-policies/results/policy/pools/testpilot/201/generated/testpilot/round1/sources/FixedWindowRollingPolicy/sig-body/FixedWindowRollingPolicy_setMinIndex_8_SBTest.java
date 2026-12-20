package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class FixedWindowRollingPolicy_setMinIndex_8_SBTest {

    @Test
    public void testSetMinIndex() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // first assignment
        policy.setMinIndex(3);
        Field minIndexField = FixedWindowRollingPolicy.class.getDeclaredField("minIndex");
        minIndexField.setAccessible(true);
        int storedValue = (int) minIndexField.get(policy);
        assertEquals("minIndex should be set to 3", 3, storedValue);

        // second assignment (edge case: zero)
        policy.setMinIndex(0);
        int storedValueZero = (int) minIndexField.get(policy);
        assertEquals("minIndex should be set to 0", 0, storedValueZero);
    }
}

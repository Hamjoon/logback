package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_setMinIndex_8_STest {

    @Test
    public void testSetMinIndex() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // set a positive index and verify the private field is updated
        policy.setMinIndex(7);
        Field minIndexField = FixedWindowRollingPolicy.class.getDeclaredField("minIndex");
        minIndexField.setAccessible(true);
        assertEquals(7, minIndexField.getInt(policy));

        // set zero (edge case) and verify again
        policy.setMinIndex(0);
        assertEquals(0, minIndexField.getInt(policy));
    }
}

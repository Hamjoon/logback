package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setCleanHistoryOnStart_13_STest {

    @Test
    public void testSetCleanHistoryOnStart() throws Exception {
        // Create a fresh instance of the policy (raw type is sufficient for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Access the private field that stores the flag
        java.lang.reflect.Field cleanHistoryField = TimeBasedRollingPolicy.class.getDeclaredField("cleanHistoryOnStart");
        cleanHistoryField.setAccessible(true);

        // By default the flag should be false
        assertEquals(Boolean.FALSE, cleanHistoryField.get(policy));

        // Set the flag to true and verify the internal state changes accordingly
        policy.setCleanHistoryOnStart(true);
        assertEquals(Boolean.TRUE, cleanHistoryField.get(policy));

        // Set the flag back to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertEquals(Boolean.FALSE, cleanHistoryField.get(policy));
    }
}

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_SBDTest {

    @Test
    public void testSetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (Logback defaults to 0 meaning "no limit")
        assertEquals(0, policy.getMaxHistory());

        // Set a specific max history value
        int expected = 7;
        policy.setMaxHistory(expected);

        // The getter should now return the value we set
        assertEquals(expected, policy.getMaxHistory());

        // Setting to zero should reset to the default "no limit" behavior
        policy.setMaxHistory(0);
        assertEquals(0, policy.getMaxHistory());

        // Negative values are accepted by the setter (they are stored as‑is);
        // this test confirms that the setter does not perform validation.
        int negative = -3;
        policy.setMaxHistory(negative);
        assertEquals(negative, policy.getMaxHistory());
    }
}

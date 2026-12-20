package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getCheckIncrement_5_STest {

    @Test
    public void testGetCheckIncrement() {
        // Create a policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Define a specific check increment
        Duration expected = new Duration(1234L); // 1.234 seconds

        // Apply the check increment to the policy
        policy.setCheckIncrement(expected);

        // Starting the policy is not strictly required for the getter,
        // but it mirrors normal lifecycle usage.
        policy.start();

        // Retrieve the check increment via the method under test
        Duration actual = policy.getCheckIncrement();

        // Verify that the returned value matches what was set
        assertNotNull("Check increment should not be null", actual);
        assertEquals("Check increment should be the value that was set", expected, actual);

        // Change the increment and verify the getter reflects the new value
        Duration newIncrement = new Duration(5678L);
        policy.setCheckIncrement(newIncrement);
        assertEquals("Getter should return the newly set increment", newIncrement, policy.getCheckIncrement());
    }
}

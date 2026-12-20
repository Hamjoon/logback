// Use this package and copy the imports your test needs.
package ch.qos.logback.core.rolling;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;


// ch.qos.logback.core.rolling.TimeBasedRollingPolicy
// public void setMaxHistory(int maxHistory)
public class TimeBasedRollingPolicy_setMaxHistory_12_STest {

    @Test
    public void testSetMaxHistory() {
        // Create a fresh instance of the policy (raw type is acceptable for the test)
        TimeBasedRollingPolicy policy = new TimeBasedRollingPolicy();

        // The default maxHistory defined by Logback is 0
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive value and verify it is stored correctly
        policy.setMaxHistory(7);
        assertEquals("maxHistory should be set to 7", 7, policy.getMaxHistory());

        // Set zero and verify
        policy.setMaxHistory(0);
        assertEquals("maxHistory should be set to 0", 0, policy.getMaxHistory());

        // Set a negative value – Logback stores the value as‑is, so we expect the same negative number
        policy.setMaxHistory(-3);
        assertEquals("maxHistory should accept negative values", -3, policy.getMaxHistory());
    }
}

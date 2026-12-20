package ch.qos.logback.core.rolling;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link TimeBasedRollingPolicy#setCleanHistoryOnStart(boolean)} method.
 * The test verifies that the internal {@code cleanHistoryOnStart} flag is correctly
 * updated when the setter is invoked.
 */
public class TimeBasedRollingPolicy_setCleanHistoryOnStart_14_STest {

    @Test
    public void testSetCleanHistoryOnStart() throws Exception {
        // Create a policy instance (generic type can be Object for the purpose of this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Access the private field that stores the flag
        Field cleanHistoryField = TimeBasedRollingPolicy.class.getDeclaredField("cleanHistoryOnStart");
        cleanHistoryField.setAccessible(true);

        // By default the flag should be false
        assertFalse("Default cleanHistoryOnStart should be false",
                (Boolean) cleanHistoryField.get(policy));

        // Set the flag to true and verify
        policy.setCleanHistoryOnStart(true);
        assertTrue("cleanHistoryOnStart should be true after setting true",
                (Boolean) cleanHistoryField.get(policy));

        // Set the flag back to false and verify again
        policy.setCleanHistoryOnStart(false);
        assertFalse("cleanHistoryOnStart should be false after setting false",
                (Boolean) cleanHistoryField.get(policy));
    }
}

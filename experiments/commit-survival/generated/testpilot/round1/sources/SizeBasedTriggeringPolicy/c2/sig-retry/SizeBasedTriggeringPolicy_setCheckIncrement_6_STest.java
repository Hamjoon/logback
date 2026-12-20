package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SizeBasedTriggeringPolicy#setCheckIncrement(Duration)}.
 */
public class SizeBasedTriggeringPolicy_setCheckIncrement_6_STest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Create a policy instance (type parameter is irrelevant for this test)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Define a new check increment duration
        // In newer Logback versions the factory method is `valueOf` instead of `buildDuration`.
        Duration newIncrement = Duration.valueOf("5 minutes");

        // Apply the new increment
        policy.setCheckIncrement(newIncrement);

        // Use reflection to read the private 'checkIncrement' field
        Field checkIncrementField = SizeBasedTriggeringPolicy.class.getDeclaredField("checkIncrement");
        checkIncrementField.setAccessible(true);
        Duration actualIncrement = (Duration) checkIncrementField.get(policy);

        // Verify that the field was updated correctly
        assertEquals("The checkIncrement field should be updated to the value passed to setCheckIncrement",
                     newIncrement, actualIncrement);
    }
}

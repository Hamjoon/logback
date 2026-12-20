package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setCheckIncrement_6_SBTest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Arrange: create a policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Act: set a specific check increment
        Duration expected = new Duration(5, TimeUnit.MINUTES);
        policy.setCheckIncrement(expected);

        // Use reflection to read the private field 'checkIncrement'
        Field checkIncrementField = SizeBasedTriggeringPolicy.class.getDeclaredField("checkIncrement");
        checkIncrementField.setAccessible(true);
        Duration actual = (Duration) checkIncrementField.get(policy);

        // Assert: the field value matches the value we set
        assertEquals("The checkIncrement field should be set to the provided Duration",
                expected, actual);
    }
}

package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setCheckIncrement_6_SBTest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Arrange: create the policy and a Duration instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // Duration constructor in this version accepts a single long (milliseconds)
        Duration expected = new Duration(TimeUnit.SECONDS.toMillis(5));

        // Act: set the check increment
        policy.setCheckIncrement(expected);

        // Assert: use reflection to verify the private field was updated
        Field checkIncrementField = SizeBasedTriggeringPolicy.class.getDeclaredField("checkIncrement");
        checkIncrementField.setAccessible(true);
        Object actual = checkIncrementField.get(policy);

        assertNotNull("checkIncrement should not be null after setting", actual);
        assertTrue("checkIncrement should be an instance of Duration", actual instanceof Duration);
        assertEquals("checkIncrement field should match the value set via setCheckIncrement",
                expected, actual);
    }
}

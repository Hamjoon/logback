package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#setCheckIncrement(Duration)}.
 */
public class SizeAndTimeBasedFNATP_setCheckIncrement_6_STest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Create the policy instance (generic type is irrelevant for this test)
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // Define a non‑default check increment (30 seconds)
        Duration newIncrement = new Duration(TimeUnit.SECONDS.toMillis(30));

        // Invoke the method under test
        policy.setCheckIncrement(newIncrement);

        // Use reflection to read the private field "checkIncrement"
        Field checkIncrementField = SizeAndTimeBasedFNATP.class.getDeclaredField("checkIncrement");
        checkIncrementField.setAccessible(true);
        Object fieldValue = checkIncrementField.get(policy);

        // Verify that the field now holds the Duration we set
        assertNotNull("checkIncrement field should not be null after setting", fieldValue);
        assertTrue("checkIncrement field should be of type Duration", fieldValue instanceof Duration);
        assertEquals("checkIncrement field should match the value passed to setCheckIncrement",
                newIncrement, fieldValue);
    }
}

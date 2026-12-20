package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#setCheckIncrement(Duration)}.
 */
public class SizeAndTimeBasedFNATP_setCheckIncrement_6_STest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Create the policy instance (generic type is irrelevant for this test)
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // Access the private 'checkIncrement' field via reflection
        Field checkIncField = SizeAndTimeBasedFNATP.class.getDeclaredField("checkIncrement");
        checkIncField.setAccessible(true);

        // Verify the default value is non‑null (Logback defines a default of 1 hour)
        Duration defaultDuration = (Duration) checkIncField.get(fnatp);
        assertNotNull("Default checkIncrement should not be null", defaultDuration);

        // Set a new check increment and verify the field is updated
        Duration newIncrement = Duration.buildDuration("5 minutes");
        fnatp.setCheckIncrement(newIncrement);
        Duration afterSet = (Duration) checkIncField.get(fnatp);
        assertEquals("checkIncrement should be updated to the new value", newIncrement, afterSet);

        // Passing null must result in an IllegalArgumentException
        try {
            fnatp.setCheckIncrement(null);
            fail("Expected IllegalArgumentException when passing null to setCheckIncrement");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}

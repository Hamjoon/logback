package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#getCheckIncrement()}.
 */
public class SizeAndTimeBasedFNATP_getCheckIncrement_5_SBTest {

    @Test
    public void testGetCheckIncrement() throws Exception {
        // Create a raw instance of the policy
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // By default the checkIncrement field should be null
        assertNull("checkIncrement should be null before any configuration", fnatp.getCheckIncrement());

        // Use reflection to set the private checkIncrement field to a known value
        Field checkIncField = SizeAndTimeBasedFNATP.class.getDeclaredField("checkIncrement");
        checkIncField.setAccessible(true);
        Duration expected = new Duration(5_000L); // 5 seconds
        checkIncField.set(fnatp, expected);

        // The getter must now return the value we injected
        assertEquals("getCheckIncrement should return the value set via reflection",
                expected, fnatp.getCheckIncrement());
    }
}

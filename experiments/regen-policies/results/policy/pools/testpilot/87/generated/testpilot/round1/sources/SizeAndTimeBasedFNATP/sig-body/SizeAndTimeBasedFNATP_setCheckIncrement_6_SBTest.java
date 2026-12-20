package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setCheckIncrement_6_SBTest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Create an instance of the class under test
        SizeAndTimeBasedFNATP<?> fnatp = new SizeAndTimeBasedFNATP<>();

        // Define a non‑default Duration
        Duration expected = Duration.buildBySeconds(5);

        // Invoke the method under test
        fnatp.setCheckIncrement(expected);

        // Use reflection to read the private field 'checkIncrement'
        Field checkIncrementField = SizeAndTimeBasedFNATP.class.getDeclaredField("checkIncrement");
        checkIncrementField.setAccessible(true);
        Duration actual = (Duration) checkIncrementField.get(fnatp);

        // Verify that the field was set correctly
        assertEquals("checkIncrement should be set to the value passed to setCheckIncrement",
                expected, actual);
    }
}

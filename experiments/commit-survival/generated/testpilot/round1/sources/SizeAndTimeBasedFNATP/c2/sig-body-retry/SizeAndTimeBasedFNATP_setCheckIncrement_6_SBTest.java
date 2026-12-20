package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setCheckIncrement_6_SBTest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Create an instance of the policy (raw type is sufficient for this test)
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // Define a Duration to set (5 minutes)
        Duration expected = new Duration(5, TimeUnit.MINUTES);

        // Invoke the method under test
        fnatp.setCheckIncrement(expected);

        // Use reflection to read the private field 'checkIncrement'
        Field checkIncrementField = SizeAndTimeBasedFNATP.class.getDeclaredField("checkIncrement");
        checkIncrementField.setAccessible(true);
        Duration actual = (Duration) checkIncrementField.get(fnatp);

        // Verify that the field was correctly updated
        assertEquals("checkIncrement should be set to the provided Duration", expected, actual);

        // Also verify that setting a null value works (the field should become null)
        fnatp.setCheckIncrement(null);
        Duration actualAfterNull = (Duration) checkIncrementField.get(fnatp);
        assertNull("checkIncrement should be null after setting null", actualAfterNull);
    }
}

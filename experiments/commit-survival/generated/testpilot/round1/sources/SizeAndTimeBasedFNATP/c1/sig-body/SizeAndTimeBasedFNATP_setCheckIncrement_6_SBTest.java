package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setCheckIncrement_6_SBTest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Create an instance of the class under test (raw type is sufficient for this test)
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // Define a distinct Duration value
        Duration expected = Duration.buildByMilliseconds(12345L);

        // Invoke the method under test
        fnatp.setCheckIncrement(expected);

        // Use reflection to read the private 'checkIncrement' field
        Field checkIncrementField = SizeAndTimeBasedFNATP.class.getDeclaredField("checkIncrement");
        checkIncrementField.setAccessible(true);
        Duration actual = (Duration) checkIncrementField.get(fnatp);

        // Verify that the field was set correctly
        assertEquals("The checkIncrement field should be set to the value passed to setCheckIncrement",
                     expected, actual);
    }
}

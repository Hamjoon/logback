package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_getCheckIncrement_5_SBTest {

    @Test
    public void testGetCheckIncrement() {
        // Create an instance of the class under test (raw type is sufficient for this test)
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // By default the check increment should be null
        assertNull("checkIncrement should be null before it is set", fnatp.getCheckIncrement());

        // Define a Duration and set it via the public setter
        Duration expected = Duration.buildDuration("5 minutes");
        fnatp.setCheckIncrement(expected);

        // Verify that the getter returns the same Duration instance (or an equal one)
        assertEquals("getCheckIncrement should return the Duration that was set", expected, fnatp.getCheckIncrement());
    }
}

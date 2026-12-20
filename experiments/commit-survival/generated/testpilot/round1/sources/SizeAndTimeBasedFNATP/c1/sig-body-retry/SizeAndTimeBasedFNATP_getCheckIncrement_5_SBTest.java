package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_getCheckIncrement_5_SBTest {

    @Test
    public void testGetCheckIncrement() {
        // Create the policy instance (raw type is sufficient for this test)
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // 1. Verify the default value is null
        assertNull("Default checkIncrement should be null", fnatp.getCheckIncrement());

        // 2. Set a specific Duration and verify the getter returns the same instance
        Duration expected = new Duration(5, TimeUnit.MINUTES);
        fnatp.setCheckIncrement(expected);
        assertEquals("checkIncrement should be the value that was set", expected, fnatp.getCheckIncrement());
    }
}

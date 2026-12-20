package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_getCheckIncrement_5_STest {

    @Test
    public void testGetCheckIncrement() {
        // Create the policy instance (raw type is sufficient for the test)
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // Provide a minimal context required for start()
        ContextBase context = new ContextBase();
        policy.setContext(context);

        // Use a daily rolling pattern – the check increment should be 1 day (86 400 000 ms)
        policy.setFileNamePattern(new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context));

        // Initialise the policy so that it parses the pattern and computes the check period
        policy.start();

        // Retrieve the computed check increment
        Duration checkIncrement = policy.getCheckIncrement();

        // Verify that a non‑null Duration is returned and that it corresponds to one day
        assertNotNull("Check increment should not be null", checkIncrement);
        assertEquals("Check increment should be one day (86_400_000 ms)",
                86_400_000L, checkIncrement.getMilliseconds());

        // Clean up
        policy.stop();
    }
}

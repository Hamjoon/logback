package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_STest {

    @Test
    public void testNextDelay() {
        // Test with a positive fixed delay
        long positiveDelay = 12345L;
        FixedDelay positiveFixedDelay = new FixedDelay(positiveDelay);
        for (int i = 0; i < 5; i++) {
            long actual = positiveFixedDelay.nextDelay();
            assertEquals("nextDelay should consistently return the configured positive delay",
                    positiveDelay, actual);
        }

        // Test with a zero delay (edge case)
        long zeroDelay = 0L;
        FixedDelay zeroFixedDelay = new FixedDelay(zeroDelay);
        for (int i = 0; i < 5; i++) {
            long actual = zeroFixedDelay.nextDelay();
            assertEquals("nextDelay should consistently return zero when configured with zero",
                    zeroDelay, actual);
        }
    }
}

package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_STest {

    @Test
    public void testNextDelay() {
        // Test with a positive fixed delay
        int positiveDelay = 12345;
        FixedDelay positiveFixedDelay = new FixedDelay(positiveDelay);
        for (int i = 0; i < 5; i++) {
            long actual = positiveFixedDelay.nextDelay();
            assertEquals("nextDelay should consistently return the configured positive delay",
                    (long) positiveDelay, actual);
        }

        // Test with a zero delay (edge case)
        int zeroDelay = 0;
        FixedDelay zeroFixedDelay = new FixedDelay(zeroDelay);
        for (int i = 0; i < 5; i++) {
            long actual = zeroFixedDelay.nextDelay();
            assertEquals("nextDelay should consistently return zero when configured with zero",
                    (long) zeroDelay, actual);
        }
    }
}

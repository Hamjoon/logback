package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByMilliseconds_1_SBTest {

    @Test
    public void testBuildByMilliseconds() {
        // Test a variety of double values, including zero, positive, fractional and negative numbers.
        double[] testValues = {0.0, 1.2, 123456.789, -5.5};

        for (double value : testValues) {
            Duration duration = Duration.buildByMilliseconds(value);
            assertNotNull("Duration should not be null for input: " + value, duration);
            // The implementation casts the double to long, truncating toward zero.
            long expected = (long) value;
            assertEquals("Incorrect milliseconds for input: " + value,
                         expected, duration.getMilliseconds());
        }
    }
}

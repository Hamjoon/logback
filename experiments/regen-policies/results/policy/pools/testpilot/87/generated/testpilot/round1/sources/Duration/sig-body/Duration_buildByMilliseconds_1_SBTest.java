package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Duration_buildByMilliseconds_1_SBTest {

    @Test
    public void testBuildByMilliseconds() {
        // Positive value with fractional part – should be truncated toward zero
        Duration pos = Duration.buildByMilliseconds(1234.56);
        assertNotNull("Duration should not be null for positive input", pos);
        assertEquals("Milliseconds should be truncated to 1234", 1234L, pos.getMilliseconds());

        // Negative value with fractional part – should be truncated toward zero
        Duration neg = Duration.buildByMilliseconds(-987.65);
        assertNotNull("Duration should not be null for negative input", neg);
        assertEquals("Milliseconds should be truncated to -987", -987L, neg.getMilliseconds());

        // Zero value – should yield zero milliseconds
        Duration zero = Duration.buildByMilliseconds(0.0);
        assertNotNull("Duration should not be null for zero input", zero);
        assertEquals("Milliseconds should be zero", 0L, zero.getMilliseconds());

        // Very large double that fits in long – ensure proper casting
        double largeDouble = Long.MAX_VALUE - 0.9;
        Duration large = Duration.buildByMilliseconds(largeDouble);
        assertNotNull("Duration should not be null for large input", large);
        assertEquals("Milliseconds should match casted long value",
                (long) largeDouble, large.getMilliseconds());
    }
}

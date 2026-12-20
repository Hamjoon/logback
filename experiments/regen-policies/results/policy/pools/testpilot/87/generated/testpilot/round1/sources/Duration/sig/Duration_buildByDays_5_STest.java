package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Duration#buildByDays(double)}.
 */
public class Duration_buildByDays_5_STest {

    @Test
    public void testBuildByDays() {
        // 1.5 days = 1.5 * 24 * 60 * 60 * 1000 milliseconds
        double days = 1.5;
        long expectedMillis = (long) (days * 24 * 60 * 60 * 1000);

        Duration duration = Duration.buildByDays(days);

        // Verify the internal millisecond representation
        assertThat("Duration in milliseconds should match the expected value",
                duration.getMilliseconds(), Matchers.equalTo(expectedMillis));

        // Also verify that the toString contains the original day value (optional sanity check)
        assertThat("String representation should contain the original day value",
                duration.toString(), Matchers.containsString("1.5"));
    }
}

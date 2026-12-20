package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#getEventDelayLimit()}.
 */
public class AbstractSocketAppender_getEventDelayLimit_16_SBDTest {

    @Test
    public void testGetEventDelayLimit() {
        // Create a mock of the abstract class that calls real methods.
        AbstractSocketAppender<Object> appender = Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Define a specific Duration instance.
        Duration expected = Duration.buildByMilliseconds(500L);

        // Set the eventDelayLimit via the public setter.
        appender.setEventDelayLimit(expected);

        // Retrieve the value using the method under test.
        Duration actual = appender.getEventDelayLimit();

        // Verify that the returned Duration is exactly the one we set.
        assertThat(actual, Matchers.sameInstance(expected));
    }
}

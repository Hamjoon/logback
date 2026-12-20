package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#getEventDelayLimit()}.
 */
public class AbstractSocketAppender_getEventDelayLimit_16_SBTest {

    @Test
    public void testGetEventDelayLimit() {
        // Create a mock that calls real methods for the abstract class
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>)
                Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Define a specific Duration instance
        Duration expected = new Duration(1234L); // 1234 milliseconds

        // Use the public setter to assign the value
        appender.setEventDelayLimit(expected);

        // Verify that the getter returns the same instance
        Duration actual = appender.getEventDelayLimit();
        assertSame("The getter should return the exact Duration instance set via the setter",
                expected, actual);
    }
}

package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#getEventDelayLimit()}.
 */
public class AbstractSocketAppender_getEventDelayLimit_16_SDTest {

    @Test
    public void testGetEventDelayLimit() {
        // Create a mock that calls real methods for non‑abstract members.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Define a custom Duration and set it via the public setter.
        Duration expected = Duration.buildDuration("5 seconds");
        appender.setEventDelayLimit(expected);

        // Verify that the getter returns the same instance that was set.
        Duration actual = appender.getEventDelayLimit();
        assertSame("The returned Duration should be the same instance that was set", expected, actual);
    }
}

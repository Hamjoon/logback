package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#getEventDelayLimit()}.
 */
public class AbstractSocketAppender_getEventDelayLimit_16_STest {

    @Test
    public void testGetEventDelayLimit() {
        // Create a mock that calls real methods so that the real field handling works.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>) Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default is null (no limit set yet).
        assertNull("Default eventDelayLimit should be null", appender.getEventDelayLimit());

        // Set a specific Duration and verify the getter returns the same instance.
        Duration limit = Duration.buildByMilliseconds(1234);
        appender.setEventDelayLimit(limit);
        assertSame("Getter should return the exact Duration instance that was set",
                limit, appender.getEventDelayLimit());

        // Change the limit to another value and verify again.
        Duration anotherLimit = Duration.buildByMilliseconds(5678);
        appender.setEventDelayLimit(anotherLimit);
        assertSame("Getter should reflect the most recently set Duration",
                anotherLimit, appender.getEventDelayLimit());
    }
}

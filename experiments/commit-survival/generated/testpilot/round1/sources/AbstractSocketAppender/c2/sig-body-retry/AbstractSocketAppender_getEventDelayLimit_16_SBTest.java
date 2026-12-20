package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Test for {@link AbstractSocketAppender#getEventDelayLimit()}.
 */
public class AbstractSocketAppender_getEventDelayLimit_16_SBTest {

    @Test
    public void testGetEventDelayLimit() {
        // Use the concrete SocketAppender (a concrete subclass of AbstractSocketAppender)
        // to avoid having to implement all abstract methods ourselves.
        AbstractSocketAppender<?> appender = new SocketAppender();

        // Define the expected Duration and set it via the public setter.
        Duration expected = Duration.buildByMilliseconds(1234);
        appender.setEventDelayLimit(expected);

        // Retrieve the value using the method under test.
        Duration actual = appender.getEventDelayLimit();

        // Verify that the getter returns the same instance that was set.
        assertEquals(
                "The eventDelayLimit returned by getEventDelayLimit() should match the value set via setEventDelayLimit()",
                expected,
                actual);
    }
}

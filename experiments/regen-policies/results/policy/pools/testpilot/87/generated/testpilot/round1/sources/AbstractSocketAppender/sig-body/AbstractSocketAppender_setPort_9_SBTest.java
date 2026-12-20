package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#setPort(int)}.
 */
public class AbstractSocketAppender_setPort_9_SBTest {

    @Test
    public void testSetPort() {
        // Create a real‑method mock of the abstract class so that the actual
        // implementation of setPort (and getPort) is exercised.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class,
                                                             Mockito.CALLS_REAL_METHODS);

        // Verify the default port (should be 0 before we set it)
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a specific port and verify that the getter returns the same value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("Port should be set to the value passed to setPort()", expectedPort, appender.getPort());

        // Change the port again to ensure the setter updates the field each time.
        int newPort = 54321;
        appender.setPort(newPort);
        assertEquals("Port should reflect the most recent setPort() call", newPort, appender.getPort());
    }
}

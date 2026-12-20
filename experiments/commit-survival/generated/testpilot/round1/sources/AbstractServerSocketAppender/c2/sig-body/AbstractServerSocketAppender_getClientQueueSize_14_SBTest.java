package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_SBTest {

    @Test
    public void testGetClientQueueSize() {
        // Create a real‑method mock of the abstract class so that we can call the
        // concrete getter/setter while the abstract methods remain stubbed.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Set a known value using the public setter (present in the real class).
        int expectedSize = 57;
        appender.setClientQueueSize(expectedSize);

        // Verify that the getter returns the same value.
        assertEquals("The client queue size returned by getClientQueueSize() should match the value set via setClientQueueSize().",
                     expectedSize, appender.getClientQueueSize());
    }
}

package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_SBTest {

    @Test
    public void testGetClientQueueSize() {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (including the getter and setter) behave as in the original class.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        int expectedSize = 42;
        // Use the public setter to configure the internal field.
        appender.setClientQueueSize(expectedSize);

        // Verify that the getter returns the value that was set.
        assertEquals("The client queue size returned by getClientQueueSize() should match the value set via setClientQueueSize().",
                expectedSize, appender.getClientQueueSize());
    }
}

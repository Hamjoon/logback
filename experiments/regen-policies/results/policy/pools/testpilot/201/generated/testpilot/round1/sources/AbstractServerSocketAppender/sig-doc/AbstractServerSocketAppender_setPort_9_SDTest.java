package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_SDTest {

    @Test
    public void testSetPort() {
        // Create a partial mock that calls real methods for a concrete instance of the abstract class.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // The default port (as defined in the class) should be 0.
        assertEquals("Default port should be 0 before any call to setPort()", 0, appender.getPort());

        // Set a new port and verify that the getter reflects the change.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("Port should be updated after setPort()", expectedPort, appender.getPort());

        // Setting another value should overwrite the previous one.
        int anotherPort = 54321;
        appender.setPort(anotherPort);
        assertEquals("Port should be overwritten by a subsequent setPort()", anotherPort, appender.getPort());
    }
}

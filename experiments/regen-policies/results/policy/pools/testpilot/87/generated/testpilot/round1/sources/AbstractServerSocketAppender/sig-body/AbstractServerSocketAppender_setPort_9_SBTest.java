package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_SBTest {

    @Test
    public void testSetPort() throws Exception {
        // Create a mock that calls real methods for concrete implementations.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Use reflection to read the private/protected 'port' field.
        Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}

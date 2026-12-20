package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_STest {

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void startServer() {
                // no‑op for test
            }

            @Override
            protected void stopServer() {
                // no‑op for test
            }

            @Override
            protected String getRemoteHost(Object eventObject) {
                return null;
            }

            @Override
            protected int getRemotePort(Object eventObject) {
                return 0;
            }

            @Override
            protected java.net.InetAddress getRemoteAddress(Object eventObject) {
                return null;
            }

            @Override
            protected java.net.SocketAddress getRemoteSocketAddress(Object eventObject) {
                return null;
            }
        };

        // Verify that the setter correctly updates the internal field.
        int expectedSize = 42;
        appender.setClientQueueSize(expectedSize);

        // Use reflection to read the private field 'clientQueueSize'.
        Field clientQueueSizeField = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        clientQueueSizeField.setAccessible(true);
        int actualSize = (int) clientQueueSizeField.get(appender);

        assertEquals("clientQueueSize should be updated by setClientQueueSize()", expectedSize, actualSize);
    }
}

package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractServerSocketAppender#getPort()}.
 */
public class AbstractServerSocketAppender_getPort_8_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that does nothing in the abstract lifecycle methods.
     */
    private static class DummyAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetPort() throws Exception {
        DummyAppender appender = new DummyAppender();

        // -----------------------------------------------------------------
        // Scenario 1: serverSocket is null – getPort() should return the
        // configured 'port' field value.
        // -----------------------------------------------------------------
        // set the protected 'port' field to a known value (e.g., 12345)
        Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        portField.setInt(appender, 12345);

        // ensure serverSocket is null
        Field ssField = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(appender, null);

        assertEquals("When serverSocket is null, getPort() must return the configured port",
                12345, appender.getPort());

        // -----------------------------------------------------------------
        // Scenario 2: serverSocket is non‑null – getPort() should delegate to
        // ServerSocket#getLocalPort().
        // -----------------------------------------------------------------
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        Mockito.when(mockSocket.getLocalPort()).thenReturn(54321);
        ssField.set(appender, mockSocket);

        assertEquals("When serverSocket is set, getPort() must return the socket's local port",
                54321, appender.getPort());
    }
}

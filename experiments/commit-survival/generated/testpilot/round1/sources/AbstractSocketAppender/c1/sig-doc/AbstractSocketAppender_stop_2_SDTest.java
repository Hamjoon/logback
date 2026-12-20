package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Test for {@link AbstractSocketAppender#stop()}.
 */
public class AbstractSocketAppender_stop_2_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} required for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected String getRemoteAddress() {
            return null;
        }

        @Override
        protected int getRemotePort() {
            return 0;
        }

        @Override
        protected java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        protected String getRemoteSocketAddressString() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        @Override
        protected void start() {
            // Override to avoid real socket creation.
            // We only need the object to be in a started state.
            super.start();
        }
    }

    @Test
    public void testStop() throws Exception {
        // Create the appender instance.
        TestAppender appender = new TestAppender();

        // Mock the socket and connector.
        Socket mockSocket = mock(Socket.class);
        AbstractSocketAppender.SocketConnector mockConnector = mock(AbstractSocketAppender.SocketConnector.class);

        // Inject mocks via reflection.
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);

        Field connectorField = AbstractSocketAppender.class.getDeclaredField("connector");
        connectorField.setAccessible(true);
        connectorField.set(appender, mockConnector);

        // Force the appender into a started state.
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);

        // Call stop().
        appender.stop();

        // Verify that the socket was closed via CloseUtil.
        verify(mockSocket, times(1)).close();

        // Verify that the connector was stopped.
        verify(mockConnector, times(1)).stop();

        // Verify the order: socket closed before connector stopped (the actual implementation does this).
        InOrder inOrder = inOrder(mockSocket, mockConnector);
        inOrder.verify(mockSocket).close();
        inOrder.verify(mockConnector).stop();

        // After stop the appender must report not started.
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}

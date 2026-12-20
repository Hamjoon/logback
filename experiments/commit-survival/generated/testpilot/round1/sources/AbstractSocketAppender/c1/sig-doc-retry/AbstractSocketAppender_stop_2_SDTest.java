package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.spi.LifeCycle;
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
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public String getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public String getRemoteSocketAddressString() {
            return null;
        }

        @Override
        public void append(Object eventObject) {
            // no‑op for test
        }

        /**
         * AbstractSocketAppender has an additional abstract method {@code getPST()}.
         * For the purpose of this test we can simply return {@code null}.
         */
        @Override
        public PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testStop() throws Exception {
        // Create the appender instance.
        TestAppender appender = new TestAppender();

        // Mock the socket.
        Socket mockSocket = mock(Socket.class);

        // Mock the (private) SocketConnector via reflection.
        Class<?> connectorClass = Class.forName(
                "ch.qos.logback.core.net.AbstractSocketAppender$SocketConnector");
        Object mockConnector = mock(connectorClass);
        // Cast to LifeCycle so we can verify the stop() call.
        LifeCycle mockConnectorLifeCycle = (LifeCycle) mockConnector;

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
        verify(mockConnectorLifeCycle, times(1)).stop();

        // Verify the order: socket closed before connector stopped.
        InOrder inOrder = inOrder(mockSocket, mockConnectorLifeCycle);
        inOrder.verify(mockSocket).close();
        inOrder.verify(mockConnectorLifeCycle).stop();

        // After stop the appender must report not started.
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}

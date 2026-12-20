package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;
import java.net.SocketFactory;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link AbstractSocketAppender#stop()} method.
 */
public class AbstractSocketAppender_stop_2_STest {

    /**
     * Verifies that {@code stop()} closes the underlying socket and marks the appender as stopped.
     */
    @Test
    public void testStop() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a mock socket whose close() we can verify
        Socket mockSocket = mock(Socket.class);
        OutputStream mockOs = mock(OutputStream.class);

        // a concrete subclass that does nothing in startInternal/start/stopInternal
        TestAppender appender = new TestAppender();

        // inject the mock socket and output stream via reflection (they are private in AbstractSocketAppender)
        setPrivateField(appender, "socket", mockSocket);
        setPrivateField(appender, "outputStream", mockOs);

        // make the appender think it has been started
        appender.start();

        // ----- act -----------------------------------------------------------
        appender.stop();

        // ----- assert ---------------------------------------------------------
        // the socket's close method must have been called exactly once
        verify(mockSocket, times(1)).close();
        // the output stream should also be closed (CloseUtil closes both)
        verify(mockOs, times(1)).close();
        // after stop the appender must report not started
        assertFalse(appender.isStarted());
    }

    /**
     * Helper that uses reflection to set a private field on an object.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for the test. All abstract methods return dummy values.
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
        public Duration getConnectionTimeout() {
            // Not used because startInternal is overridden to do nothing.
            return null;
        }

        @Override
        public SocketFactory getSocketFactory() {
            // Default factory – never called because startInternal is a no‑op.
            return SocketFactory.getDefault();
        }

        @Override
        protected void startInternal() {
            // Prevent the real start logic (which would try to open a socket).
            // The test injects a mock socket directly.
        }

        @Override
        protected void stopInternal() {
            // No special stop logic needed for the test.
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            // Not used in this test.
            return null;
        }
    }
}

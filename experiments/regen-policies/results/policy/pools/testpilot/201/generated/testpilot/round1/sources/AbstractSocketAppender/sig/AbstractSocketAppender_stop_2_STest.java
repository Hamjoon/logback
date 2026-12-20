package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.net.Socket;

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
        // inject the mock socket (field is protected in AbstractSocketAppender)
        appender.socket = mockSocket;
        appender.outputStream = mockOs;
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
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for the test. All abstract methods return dummy values.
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
        protected Duration getConnectionTimeout() {
            return Duration.buildDuration("0 ms");
        }

        @Override
        protected SocketFactory getSocketFactory() {
            // Use the default socket factory – it will never be called because we
            // override startInternal to avoid real socket creation.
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
            // No-op – not needed for this test.
        }

        @Override
        protected PreSerializationTransformer<Object> getEncoder() {
            // Not used in this test.
            return null;
        }
    }
}

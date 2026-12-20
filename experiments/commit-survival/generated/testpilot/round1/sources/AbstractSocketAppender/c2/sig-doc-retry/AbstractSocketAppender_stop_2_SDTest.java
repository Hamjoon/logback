package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link AbstractSocketAppender#stop()}.
 */
public class AbstractSocketAppender_stop_2_SDTest {

    /**
     * Verifies that {@code stop()} closes the underlying socket and marks the appender as not started.
     */
    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a concrete appender and inject a mocked Socket.
        // -----------------------------------------------------------------
        TestSocketAppender appender = new TestSocketAppender();

        // Mock the Socket that the appender will try to close.
        Socket mockSocket = Mockito.mock(Socket.class);

        // Use reflection to set the private 'socket' field of AbstractSocketAppender.
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);

        // Force the appender into the "started" state without invoking the real start()
        // logic (which would try to open a real network connection).
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);

        // -----------------------------------------------------------------
        // Act – call stop().
        // -----------------------------------------------------------------
        appender.stop();

        // -----------------------------------------------------------------
        // Assert – the socket should be closed and the appender not started.
        // -----------------------------------------------------------------
        verify(mockSocket, times(1)).close();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the protected {@code stop()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        /**
         * The abstract {@code getPST()} method from {@link AbstractSocketAppender}
         * is not needed for this test, so we provide a simple stub implementation.
         */
        @Override
        protected String getPST() {
            // Return a dummy protocol string; the value is irrelevant for the stop() test.
            return "dummy-protocol";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }
    }
}

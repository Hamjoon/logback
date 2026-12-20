package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the {@link AbstractSocketAppender#stop()} method.
 */
public class AbstractSocketAppender_stop_2_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation in the test.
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
            // The timeout is irrelevant for this test; returning {@code null} is acceptable.
            return null;
        }

        @Override
        public SocketFactory getSocketFactory() {
            // Not used in this test – a mock socket will be injected via reflection.
            return null;
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            // Simple transformer that returns the string representation of the event as bytes.
            return event -> event.toString().getBytes();
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        public void start() {
            // Override to avoid the real start logic (which would try to open a socket).
            // The started flag will be set manually in the test.
        }
    }

    @Test
    public void testStop() throws Exception {
        // Create the appender instance.
        TestAppender appender = new TestAppender();

        // Mock the underlying socket and output stream.
        Socket mockSocket = Mockito.mock(Socket.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // Inject the mocks into the private fields of AbstractSocketAppender.
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);

        Field outField = AbstractSocketAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        outField.set(appender, mockOut);

        // Mark the appender as started (normally done by start()).
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);

        // Invoke the method under test.
        appender.stop();

        // Verify that the socket and output stream are closed exactly once.
        verify(mockSocket, times(1)).close();
        verify(mockOut, times(1)).close();

        // The appender should no longer be marked as started.
        assertFalse(appender.isStarted());
    }
}

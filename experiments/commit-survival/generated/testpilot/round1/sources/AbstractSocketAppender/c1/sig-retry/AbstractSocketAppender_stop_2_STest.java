package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.mockito.Mockito.*;

public class AbstractSocketAppender_stop_2_STest {

    /**
     * Verify that {@link AbstractSocketAppender#stop()} closes the underlying
     * {@link Socket} and {@link OutputStream}. The concrete appender used for the
     * test is a minimal subclass that provides the required abstract methods.
     */
    @Test
    public void testStop() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock socket and output stream
        Socket mockSocket = mock(Socket.class);
        OutputStream mockOut = mock(OutputStream.class);

        // concrete appender with trivial host/port implementation
        TestAppender appender = new TestAppender();

        // inject the mocked resources via reflection (the fields are private in
        // the current Logback version)
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);

        Field outField = AbstractSocketAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        outField.set(appender, mockOut);

        // ----- act -----------------------------------------------------------
        appender.stop();

        // ----- assert ---------------------------------------------------------
        // both resources must be closed exactly once
        verify(mockSocket, times(1)).close();
        verify(mockOut, times(1)).close();

        // no further interactions
        verifyNoMoreInteractions(mockSocket, mockOut);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that allows us to inject mocked resources.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        // -----------------------------------------------------------------
        // Abstract methods required by AbstractSocketAppender
        // -----------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 12345;
        }

        /**
         * In newer Logback versions {@code AbstractSocketAppender} declares an
         * abstract {@code getPST()} method that returns a {@code PostProcessor}.
         * For the purpose of this test we can safely return {@code null}.
         */
        @Override
        protected PostProcessor<Object> getPST() {
            return null;
        }

        // No transformation needed for the test
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }
}

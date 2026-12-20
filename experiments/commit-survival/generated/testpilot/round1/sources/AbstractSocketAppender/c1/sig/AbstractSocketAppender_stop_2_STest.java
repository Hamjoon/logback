package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.OutputStream;
import java.net.Socket;
import static org.mockito.Mockito.*;

public class AbstractSocketAppender_stop_2_STest {

    /**
     * Verify that {@link AbstractSocketAppender#stop()} closes the underlying
     * {@link Socket} and {@link OutputStream}. The concrete appender used for the
     * test is a minimal subclass that exposes setters for the protected fields.
     */
    @Test
    public void testStop() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock socket and output stream
        Socket mockSocket = mock(Socket.class);
        OutputStream mockOut = mock(OutputStream.class);

        // concrete appender with trivial host/port implementation
        TestAppender appender = new TestAppender();
        appender.setSocket(mockSocket);
        appender.setOutputStream(mockOut);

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

        // expose setters for the protected fields used by stop()
        void setSocket(Socket s) {
            this.socket = s;
        }

        void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }

        // Abstract methods required by AbstractSocketAppender
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 12345;
        }

        // No transformation needed for the test
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }
}

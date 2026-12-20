package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.net.Socket;

/**
 * Tests the protected {@code append(E)} method of {@link AbstractSocketAppender}.
 */
public class AbstractSocketAppender_append_3_SDTest {

    @Test
    public void testAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a transformer that converts the event string into a known byte array
        PreSerializationTransformer<String> transformer = Mockito.mock(PreSerializationTransformer.class);
        final byte[] expectedBytes = "hello".getBytes("UTF-8");
        Mockito.when(transformer.transform("hello")).thenReturn(expectedBytes);

        // a mock socket that appears to be open and connected
        Socket socket = Mockito.mock(Socket.class);
        Mockito.when(socket.isClosed()).thenReturn(false);
        Mockito.when(socket.isConnected()).thenReturn(true);

        // a mock output stream that will receive the bytes
        OutputStream os = Mockito.mock(OutputStream.class);

        // concrete appender that exposes the protected append method
        TestAppender appender = new TestAppender();
        appender.setLayout(transformer);
        appender.setSocket(socket);
        appender.setOutputStream(os);
        appender.start();                     // mark the appender as started

        // ----- act -----------------------------------------------------------
        appender.doAppend("hello");           // invokes AbstractSocketAppender.append(E)

        // ----- assert --------------------------------------------------------
        // the transformer must have been called with the original event
        Mockito.verify(transformer).transform("hello");
        // the output stream must have received the transformed bytes and been flushed
        Mockito.verify(os).write(expectedBytes);
        Mockito.verify(os).flush();
    }

    /**
     * Minimal concrete subclass of {@link AbstractSocketAppender} that
     * makes the protected {@code append(E)} method accessible for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        /** expose the protected {@code layout} field */
        void setLayout(PreSerializationTransformer<String> layout) {
            this.layout = layout;
        }

        /** expose the protected {@code socket} field */
        void setSocket(Socket socket) {
            this.socket = socket;
        }

        /** expose the protected {@code outputStream} field */
        void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }

        /** public wrapper that forwards to the protected {@code append} method */
        public void doAppend(String event) {
            super.append(event);
        }

        /** No‑op connect – the test supplies its own socket and stream */
        @Override
        protected void connect() {
            // intentionally left blank for the test
        }
    }
}

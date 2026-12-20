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
        TestAppender appender = new TestAppender(transformer, socket, os);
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
     * makes the protected {@code append(E)} method accessible for testing
     * and supplies the required abstract members.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final PreSerializationTransformer<String> pst;
        private final Socket socket;
        private final OutputStream os;

        TestAppender(PreSerializationTransformer<String> pst, Socket socket, OutputStream os) {
            this.pst = pst;
            this.socket = socket;
            this.os = os;
            // inject the mocks into the private fields of AbstractSocketAppender
            try {
                java.lang.reflect.Field layoutField = AbstractSocketAppender.class.getDeclaredField("layout");
                layoutField.setAccessible(true);
                layoutField.set(this, pst);

                java.lang.reflect.Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
                socketField.setAccessible(true);
                socketField.set(this, socket);

                java.lang.reflect.Field osField = AbstractSocketAppender.class.getDeclaredField("outputStream");
                osField.setAccessible(true);
                osField.set(this, os);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Provide the transformer required by AbstractSocketAppender */
        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        /** No‑op connect – the test supplies its own socket and stream */
        @Override
        protected void connect() {
            // intentionally left blank for the test
        }

        /** Public wrapper that forwards to the protected {@code append} method */
        public void doAppend(String event) {
            super.append(event);
        }
    }
}

package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.net.Socket;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code append(E)} method of {@link AbstractSocketAppender}.
 */
public class AbstractSocketAppender_append_3_STest {

    @Test
    public void testAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock a socket and its output stream.
        Socket mockSocket = Mockito.mock(Socket.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(mockOut);

        // Mock a transformer that converts the event to a known byte array.
        @SuppressWarnings("unchecked")
        PreSerializationTransformer<String> transformer = Mockito.mock(PreSerializationTransformer.class);
        byte[] expectedBytes = "payload".getBytes("UTF-8");
        Mockito.when(transformer.transform("event")).thenReturn(expectedBytes);

        // Create a concrete appender that uses the mocked socket/out.
        TestSocketAppender appender = new TestSocketAppender(mockSocket);
        appender.setTransformer(transformer);
        appender.start();                     // initialise the protected fields

        // ----- act -----------------------------------------------------------
        appender.append("event");             // invoke the method under test

        // ----- assert --------------------------------------------------------
        // Verify that the transformed bytes were written and flushed.
        Mockito.verify(mockOut).write(expectedBytes);
        Mockito.verify(mockOut).flush();
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that allows injection of a mocked {@link Socket} and a {@link PreSerializationTransformer}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {
        private final Socket injectedSocket;
        private PreSerializationTransformer<String> transformer;

        TestSocketAppender(Socket socket) {
            this.injectedSocket = socket;
        }

        /** Allows the test to inject a transformer. */
        void setTransformer(PreSerializationTransformer<String> transformer) {
            this.transformer = transformer;
        }

        /** Returns the transformer supplied by the test. */
        @Override
        protected PreSerializationTransformer<String> getPST() {
            return transformer;
        }

        /** Returns the mocked socket instead of creating a real one. */
        @Override
        protected Socket createSocket() {
            return injectedSocket;
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }
    }
}

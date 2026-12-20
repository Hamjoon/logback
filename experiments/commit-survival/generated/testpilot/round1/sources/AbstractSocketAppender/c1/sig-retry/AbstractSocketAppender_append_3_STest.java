package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class AbstractSocketAppender_append_3_STest {

    /**
     * Concrete subclass that supplies the missing abstract members of
     * {@link AbstractSocketAppender}.  The transformer is stored locally and
     * returned via {@code getPST()}.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final PreSerializationTransformer<String> transformer;

        TestAppender(PreSerializationTransformer<String> transformer) {
            this.transformer = transformer;
        }

        /** The abstract method that supplies the transformer. */
        @Override
        protected PreSerializationTransformer<String> getPST() {
            return transformer;
        }

        /** Suppress the real connection logic – we will inject a mock socket. */
        @Override
        protected void startInternal() {
            // no‑op
        }

        /** Expose the protected {@code append} method for the test. */
        void publicAppend(String event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() throws Exception {
        // --- arrange ---------------------------------------------------------
        byte[] expectedBytes = "test-message".getBytes(StandardCharsets.UTF_8);

        @SuppressWarnings("unchecked")
        PreSerializationTransformer<String> mockTransformer =
                (PreSerializationTransformer<String>) Mockito.mock(PreSerializationTransformer.class);
        Mockito.when(mockTransformer.transform(Mockito.anyString())).thenReturn(expectedBytes);

        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(mockOut);

        TestAppender appender = new TestAppender(mockTransformer);

        // The socket field in AbstractSocketAppender is private, so we set it via reflection.
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);

        // start the appender (calls the overridden startInternal which does nothing)
        appender.start();

        // --- act -------------------------------------------------------------
        appender.publicAppend("any-event");

        // --- assert ----------------------------------------------------------
        // verify that the transformed bytes were written and flushed
        Mockito.verify(mockOut).write(expectedBytes);
        Mockito.verify(mockOut).flush();
    }
}

package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractServerSocketAppender_append_5_STest {

    @Test
    public void testAppend() throws Exception {
        // Arrange – mock the transformer to return a known byte array
        PreSerializationTransformer<String> transformer = mock(PreSerializationTransformer.class);
        final byte[] expectedBytes = "hello".getBytes(StandardCharsets.UTF_8);
        when(transformer.transform("event")).thenReturn(expectedBytes);

        // Arrange – mock the output stream and socket
        OutputStream mockOut = mock(OutputStream.class);
        Socket mockSocket = mock(Socket.class);
        when(mockSocket.isClosed()).thenReturn(false);

        // Create a concrete appender that supplies the required PST
        TestAppender appender = new TestAppender(transformer);

        // Inject the mocked collaborators into the private fields of the superclass
        setPrivateField(appender, "layout", transformer);
        setPrivateField(appender, "outputStream", mockOut);
        setPrivateField(appender, "clientSocket", mockSocket);

        // Mark the appender as started (bypassing the real socket creation)
        appender.start();

        // Act – invoke the protected append via the public wrapper
        appender.publicAppend("event");

        // Assert – verify that the transformed bytes were written and flushed
        verify(mockOut, times(1)).write(expectedBytes);
        verify(mockOut, times(1)).flush();
    }

    /**
     * Helper that uses reflection to set a private (or protected) field.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Minimal concrete subclass of {@link AbstractServerSocketAppender}
     * that supplies a {@link PreSerializationTransformer} and exposes the
     * protected {@code append} method for testing.
     */
    static class TestAppender extends AbstractServerSocketAppender<String> {

        private final PreSerializationTransformer<String> pst;

        TestAppender(PreSerializationTransformer<String> pst) {
            this.pst = pst;
        }

        /** Required abstract method – simply return the transformer supplied in the constructor. */
        @Override
        public PreSerializationTransformer<String> getPST() {
            return pst;
        }

        /** Override start to avoid real socket creation; just mark the appender as started. */
        @Override
        public void start() {
            this.started = true;
        }

        /** Public wrapper that delegates to the protected {@code append} implementation. */
        public void publicAppend(String event) {
            super.append(event);
        }
    }
}

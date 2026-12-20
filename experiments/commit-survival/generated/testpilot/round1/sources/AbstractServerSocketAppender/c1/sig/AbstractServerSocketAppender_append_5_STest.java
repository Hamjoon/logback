package ch.qos.logback.core.net.server;

// ch.qos.logback.core.net.server.AbstractServerSocketAppender
// protected void append(E event)

import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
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

        // Create a concrete appender that exposes the protected append method
        TestAppender appender = new TestAppender(transformer, mockOut, mockSocket);
        appender.start(); // mark the appender as started

        // Act – invoke the protected append via the public wrapper
        appender.publicAppend("event");

        // Assert – verify that the transformed bytes were written and flushed
        verify(mockOut, times(1)).write(expectedBytes);
        verify(mockOut, times(1)).flush();
    }

    /**
     * Minimal concrete subclass of {@link AbstractServerSocketAppender}
     * that allows us to inject mocks and expose the protected {@code append}
     * method for testing.
     */
    static class TestAppender extends AbstractServerSocketAppender<String> {

        TestAppender(PreSerializationTransformer<String> transformer,
                     OutputStream out,
                     Socket socket) {
            // inject the mocked collaborators
            this.layout = transformer;
            this.outputStream = out;
            this.clientSocket = socket;
        }

        // Override lifecycle methods to avoid real socket creation
        @Override
        public void start() {
            this.started = true;
        }

        @Override
        public void stop() {
            this.started = false;
        }

        // Public wrapper that simply delegates to the protected method
        public void publicAppend(String event) {
            super.append(event);
        }
    }
}

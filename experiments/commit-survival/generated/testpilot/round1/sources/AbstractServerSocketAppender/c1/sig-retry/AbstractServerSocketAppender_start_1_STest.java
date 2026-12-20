package ch.qos.logback.core.net.server;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;

/**
 * Tests the {@code start()} method of {@link AbstractServerSocketAppender}.
 */
public class AbstractServerSocketAppender_start_1_STest {

    /**
     * Concrete implementation of {@link AbstractServerSocketAppender} that
     * supplies a mocked {@link ServerSocket} and exposes the private fields
     * for verification via reflection.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        private final ServerSocket mockedSocket;

        TestAppender(ServerSocket mockedSocket) {
            this.mockedSocket = mockedSocket;
        }

        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // Return the mock supplied by the test.
            return mockedSocket;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // The transformer is not used in this test; a mock is sufficient.
            @SuppressWarnings("unchecked")
            PreSerializationTransformer<Object> mock = (PreSerializationTransformer<Object>)
                    Mockito.mock(PreSerializationTransformer.class);
            return mock;
        }

        // AbstractServerSocketAppender is abstract; we need to implement the
        // abstract {@code append} method, but it is never used in this test.
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        // Helper getters that use reflection to read the private fields
        // defined in AbstractServerSocketAppender.
        ServerSocket getServerSocketField() {
            try {
                Field f = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
                f.setAccessible(true);
                return (ServerSocket) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        ExecutorService getExecutorField() {
            try {
                Field f = AbstractServerSocketAppender.class.getDeclaredField("executor");
                f.setAccessible(true);
                return (ExecutorService) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange: create a mock ServerSocket and a concrete appender instance.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        TestAppender appender = new TestAppender(mockSocket);
        appender.setContext(new ContextBase());

        // Act: invoke the method under test.
        appender.start();

        // Assert: the appender should be marked as started.
        assertTrue("Appender should be started", appender.isStarted());

        // The server socket field must be the mock we supplied.
        assertSame("ServerSocket field should be the mock instance",
                mockSocket, appender.getServerSocketField());

        // An executor must have been created.
        assertNotNull("ExecutorService should have been created", appender.getExecutorField());

        // Clean‑up: stop the appender to shut down the executor and avoid thread leaks.
        appender.stop();
        assertTrue("ExecutorService should be shut down after stop",
                appender.getExecutorField().isShutdown());
    }
}

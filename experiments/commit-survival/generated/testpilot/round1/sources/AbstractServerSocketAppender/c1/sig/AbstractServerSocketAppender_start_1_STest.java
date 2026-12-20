package ch.qos.logback.core.net.server;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;

/**
 * Tests the {@code start()} method of {@link AbstractServerSocketAppender}.
 */
public class AbstractServerSocketAppender_start_1_STest {

    /**
     * Concrete implementation of {@link AbstractServerSocketAppender} that
     * supplies a mocked {@link ServerSocket} and exposes the protected fields
     * for verification.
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

        // AbstractServerSocketAppender is abstract; we need to implement the
        // abstract {@code append} method, but it is never used in this test.
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        // Helper getters to inspect the protected state after start().
        ServerSocket getServerSocketField() {
            return this.serverSocket;
        }

        ExecutorService getExecutorField() {
            return this.executor;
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

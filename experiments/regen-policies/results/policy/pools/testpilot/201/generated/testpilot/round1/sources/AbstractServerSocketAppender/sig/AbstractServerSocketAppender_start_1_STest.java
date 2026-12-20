package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_start_1_STest {

    /**
     * Verify that {@link AbstractServerSocketAppender#start()} creates a server socket,
     * configures it (e.g. {@code setReuseAddress}) and marks the appender as started.
     */
    @Test
    public void testStart() throws Exception {
        // arrange – a mock ServerSocket that we can inspect
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // a concrete subclass that injects the mock socket via createServerSocket()
        TestAppender appender = new TestAppender(mockSocket);
        appender.setPort(12345);               // any non‑zero port
        appender.setReuseAddress(true);        // we want the reuse flag to be applied
        appender.setBacklog(10);                // arbitrary backlog value

        // act
        appender.start();

        // assert – the appender reports being started
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        // assert – the internal serverSocket field is the mock we supplied
        assertSame("Internal serverSocket should be the mock instance", mockSocket, appender.getServerSocket());

        // assert – the reuse flag was applied to the mock socket
        Mockito.verify(mockSocket).setReuseAddress(true);
    }

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that injects a pre‑created {@link ServerSocket} and provides a no‑op
     * {@code append} implementation.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        private final ServerSocket injectedSocket;

        TestAppender(ServerSocket injectedSocket) {
            this.injectedSocket = injectedSocket;
        }

        /** expose the protected {@code serverSocket} field for assertions */
        ServerSocket getServerSocket() {
            return this.serverSocket;
        }

        /** No‑op – we are not testing event handling here */
        @Override
        protected void append(Object eventObject) {
            // intentionally empty
        }

        /** Return the mock socket instead of creating a real one */
        @Override
        protected ServerSocket createServerSocket() throws IOException {
            return injectedSocket;
        }
    }
}

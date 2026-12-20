package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@code stop()} method of {@link AbstractServerSocketAppender}.
 * The test creates a concrete subclass that exposes the protected fields
 * via reflection, starts a dummy thread and a real {@link ServerSocket},
 * invokes {@code stop()}, and then verifies that the socket is closed,
 * the thread has terminated and the appender is no longer started.
 */
public class AbstractServerSocketAppender_stop_4_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that provides no‑op implementations for the abstract methods and
     * adds helpers to inject test fixtures via reflection.
     */
    static class TestAppender extends AbstractServerSocketAppender<String> {

        // ----- abstract methods (no‑op) ------------------------------------
        @Override
        protected void startServer() {
            // No server loop needed for this test.
        }

        @Override
        protected void acceptConnection(Socket socket) {
            // No handling required.
        }

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public int getLocalPort() {
            return 0;
        }

        // The abstract method required by AbstractServerSocketAppender.
        // The concrete appender does not use it in this test, so we return null.
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }

        // ----- helpers to inject test fixtures via reflection -------------
        void setServerSocket(ServerSocket ss) {
            try {
                Field f = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
                f.setAccessible(true);
                f.set(this, ss);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        void setThread(Thread t) {
            try {
                Field f = AbstractServerSocketAppender.class.getDeclaredField("thread");
                f.setAccessible(true);
                f.set(this, t);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // expose the protected started flag for the test
        @Override
        public void start() {
            // Mark the appender as started without creating a real server.
            this.started = true;
        }
    }

    @Test
    public void testStop() throws IOException, InterruptedException {
        // Arrange: create a real ServerSocket bound to an arbitrary free port.
        ServerSocket serverSocket = new ServerSocket(0);

        // Dummy thread that simply waits until it is interrupted.
        Thread dummyThread = new Thread(() -> {
            try {
                // Loop until interrupted.
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(100);
                }
            } catch (InterruptedException ignored) {
                // Exit when interrupted.
            }
        });
        dummyThread.start();

        // Initialise the concrete appender with the fixtures.
        TestAppender appender = new TestAppender();
        appender.setServerSocket(serverSocket);
        appender.setThread(dummyThread);
        appender.start(); // marks the appender as started.

        // Pre‑conditions: socket open, thread alive, appender started.
        assertFalse("ServerSocket should be open before stop()", serverSocket.isClosed());
        assertTrue("Thread should be alive before stop()", dummyThread.isAlive());
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Act: invoke the method under test.
        appender.stop();

        // Assert: socket must be closed.
        assertTrue("ServerSocket should be closed after stop()", serverSocket.isClosed());

        // The thread should have been interrupted and terminated.
        dummyThread.join(1000); // wait a short time for termination.
        assertFalse("Thread should have terminated after stop()", dummyThread.isAlive());

        // The appender must report that it is no longer started.
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}

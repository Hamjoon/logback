package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.ServerSocket;

/**
 * Tests the {@code start()} method of {@link AbstractServerSocketAppender}.
 * The test creates a concrete subclass, configures it to bind to an
 * automatically‑assigned port (port 0), starts it and then verifies that
 * the appender reports itself as started, that a {@link ServerSocket}
 * has been created and that the internal acceptor thread is alive.
 */
public class AbstractServerSocketAppender_start_1_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that supplies the required abstract method and allows the test to
     * inspect the protected fields via reflection.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the start() lifecycle.
        }

        /**
         * The abstract {@code getPST()} method is used by the base class to
         * obtain a name for the internal acceptor thread.  For the purpose
         * of the test any non‑null string is sufficient.
         */
        @Override
        protected String getPST() {
            return "TestAppenderAcceptorThread";
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange: create the concrete appender and configure it.
        TestAppender appender = new TestAppender();
        // Port 0 tells the OS to pick a free ephemeral port.
        appender.setPort(0);
        // The daemon flag is optional for the test; the default (false) works.
        // appender.setDaemon(true);   // removed – method not present in this version

        // Act: start the appender.
        appender.start();

        // Assert: the appender reports it is started.
        assertTrue("Appender should be started", appender.isStarted());

        // Use reflection to obtain the protected ServerSocket field.
        Field ssField = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ServerSocket serverSocket = (ServerSocket) ssField.get(appender);
        assertNotNull("ServerSocket should have been created", serverSocket);
        assertFalse("ServerSocket should be bound to a port", serverSocket.isClosed());

        // Use reflection to obtain the protected Thread field.
        Field threadField = AbstractServerSocketAppender.class.getDeclaredField("thread");
        threadField.setAccessible(true);
        Thread acceptorThread = (Thread) threadField.get(appender);
        assertNotNull("Acceptor thread should have been created", acceptorThread);
        assertTrue("Acceptor thread should be alive after start()", acceptorThread.isAlive());

        // Clean‑up: stop the appender to close the socket and terminate the thread.
        appender.stop();

        // Verify that resources have been released.
        assertTrue("ServerSocket should be closed after stop()", serverSocket.isClosed());
        // The thread may have terminated; give it a moment.
        acceptorThread.join(1000);
        assertFalse("Acceptor thread should no longer be alive after stop()", acceptorThread.isAlive());
    }
}

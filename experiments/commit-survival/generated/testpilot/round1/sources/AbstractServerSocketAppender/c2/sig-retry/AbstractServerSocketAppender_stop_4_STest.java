package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_stop_4_STest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that does nothing in {@link #append(Object)} and provides a dummy
     * implementation of the abstract {@code getPST()} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – we only need the stop() logic, not the actual appending.
        }

        /**
         * {@code getPST()} is required by {@link AbstractServerSocketAppender}.
         * For the purpose of this test the encoder is never used, so we can
         * safely return {@code null}.
         */
        @Override
        protected LayoutWrappingEncoder<Object> getPST() {
            return null;
        }
    }

    @Test
    public void testStop() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a real ServerSocket and a dummy Thread,
        // then inject them (and the internal running flag) into the
        // AbstractServerSocketAppender instance via reflection.
        // ------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // a real ServerSocket bound to an arbitrary free port
        ServerSocket serverSocket = new ServerSocket(0);

        // a thread that simply sleeps; we will interrupt it later
        Thread dummyThread = new Thread(() -> {
            try {
                Thread.sleep(10_000L);
            } catch (InterruptedException ignored) {
                // expected when stop() interrupts the thread
            }
        });
        dummyThread.start();

        // inject the private fields
        Field ssField = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(appender, serverSocket);

        Field threadField = AbstractServerSocketAppender.class.getDeclaredField("thread");
        threadField.setAccessible(true);
        threadField.set(appender, dummyThread);

        Field runningField = AbstractServerSocketAppender.class.getDeclaredField("isRunning");
        runningField.setAccessible(true);
        runningField.setBoolean(appender, true);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        appender.stop();

        // ------------------------------------------------------------
        // Assert – verify that resources have been released correctly
        // ------------------------------------------------------------
        // the ServerSocket must be closed
        assertTrue("ServerSocket should be closed after stop()", serverSocket.isClosed());

        // the thread must have been interrupted (or terminated)
        assertTrue("Thread should be interrupted after stop()", dummyThread.isInterrupted() || !dummyThread.isAlive());

        // the appender itself must report that it is no longer started
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}

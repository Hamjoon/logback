package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

/**
 * Fixed version of {@code AbstractServerSocketAppender_stop_4_STest}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@link AbstractServerSocketAppender} declares an additional abstract method
 *       {@code getPST()} that was not implemented.</li>
 *   <li>The fields {@code serverSocket} and {@code thread} are private in the
 *       superclass, therefore they cannot be accessed directly from the test.</li>
 * </ul>
 *
 * <p>This version implements the missing abstract method (returning {@code null}
 * because the protocol server is irrelevant for the {@code stop()} behaviour) and
 * uses reflection to inject the mocked {@link ServerSocket} and the test thread.
 */
public class AbstractServerSocketAppender_stop_4_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that does not try to open a real server socket.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the stop() behaviour.
        }

        /**
         * The original abstract class defines {@code getPST()} (protocol server).
         * For the purpose of this test the protocol server is not needed, so we
         * simply return {@code null}.
         */
        @Override
        protected ProtocolServer getPST() {
            return null;
        }

        /**
         * Override {@code start()} so that the superclass start‑up logic that would
         * create a real {@link java.net.ServerSocket} is not executed.
         */
        @Override
        public void start() {
            // Directly mark the appender as started without invoking the
            // AbstractServerSocketAppender start‑up sequence.
            try {
                Field startedField = AppenderBase.class.getDeclaredField("started");
                startedField.setAccessible(true);
                startedField.set(this, true);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testStop() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create the appender and inject mocks
        // ------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Mock ServerSocket – we only want to verify that close() is called.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        // The field is private in the superclass, so we set it via reflection.
        Field socketField = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);

        // A thread that we can inspect after stop().
        Thread testThread = new Thread(() -> {
            try {
                // Keep the thread alive long enough for the test.
                Thread.sleep(10_000);
            } catch (InterruptedException ignored) {
                // Expected when stop() interrupts the thread.
            }
        });
        testThread.start();

        // The thread field is also private – set it via reflection.
        Field threadField = AbstractServerSocketAppender.class.getDeclaredField("thread");
        threadField.setAccessible(true);
        threadField.set(appender, testThread);

        // Mark the appender as started (the overridden start() does this).
        appender.start();
        assertTrue("Appender should be reported as started before stop()", appender.isStarted());

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        appender.stop();

        // ------------------------------------------------------------
        // Assert – verify the expected side‑effects
        // ------------------------------------------------------------
        // 1. The appender must report that it is no longer started.
        assertFalse("Appender should report not started after stop()", appender.isStarted());

        // 2. The mocked ServerSocket must have been closed exactly once.
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // 3. The thread used by the appender must have been interrupted.
        //    (interrupt flag is set even if the thread has already terminated)
        assertTrue("Appender thread should be interrupted after stop()", testThread.isInterrupted());

        // Clean‑up the test thread in case it is still alive.
        testThread.join(100);
    }
}

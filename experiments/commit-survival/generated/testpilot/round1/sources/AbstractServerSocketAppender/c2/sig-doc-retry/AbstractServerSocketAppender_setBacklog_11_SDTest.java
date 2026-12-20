package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setBacklog_11_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the protected {@code backlog} field.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // No‑op for test
        }

        @Override
        protected void stopServer() {
            // No‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        /**
         * The original {@code AbstractServerSocketAppender} declares an additional
         * abstract method {@code getPST()} (returning the underlying {@link ServerSocket}).
         * For the purpose of this unit test we can simply return {@code null} because the
         * socket is never used.
         */
        @Override
        protected ServerSocket getPST() {
            return null;
        }
    }

    @Test
    public void testSetBacklog() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();
        int expectedBacklog = 123;

        // Act
        appender.setBacklog(expectedBacklog);

        // Assert – use reflection to read the private/protected field
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);

        assertEquals("Backlog should be set to the value passed to setBacklog()", expectedBacklog, actualBacklog);
    }
}

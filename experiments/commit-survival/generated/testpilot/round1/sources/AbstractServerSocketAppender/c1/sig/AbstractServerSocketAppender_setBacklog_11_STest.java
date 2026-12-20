package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.io.IOException;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setBacklog_11_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // No real server socket is needed for this test.
            return null;
        }

        @Override
        public void start() {
            // No‑op for testing.
        }

        @Override
        public void stop() {
            // No‑op for testing.
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing.
        }
    }

    @Test
    public void testSetBacklog() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();
        int expectedBacklog = 42;

        // Act
        appender.setBacklog(expectedBacklog);

        // Assert – use reflection to verify the private field was updated
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);
        assertEquals("Backlog should be set to the value passed to setBacklog()", expectedBacklog, actualBacklog);
    }
}

package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link AbstractServerSocketAppender#setBacklog(int)}.
 * <p>
 * The original test failed because {@link AbstractServerSocketAppender}
 * declares an additional abstract method {@code getPST()} that was not
 * implemented in the test's concrete subclass.  The stub implementation
 * below satisfies the compiler while keeping the test logic unchanged.
 */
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

        /**
         * Stub implementation of the abstract {@code getPST()} method.
         * The concrete return type is {@link ch.qos.logback.classic.encoder.PatternLayoutEncoder},
         * but the test does not use it, so returning {@code null} is sufficient.
         */
        @Override
        protected ch.qos.logback.classic.encoder.PatternLayoutEncoder getPST() {
            return null;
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

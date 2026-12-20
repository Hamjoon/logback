package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setBacklog(int)}.
 */
public class AbstractServerSocketAppender_setBacklog_11_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the protected {@code backlog} field.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void start() {
            // No‑op for test
        }

        @Override
        protected void stop() {
            // No‑op for test
        }

        @Override
        protected java.net.ServerSocket createServerSocket() {
            // Return null because we never actually open a socket in this test.
            return null;
        }
    }

    @Test
    public void testSetBacklog() throws Exception {
        TestServerSocketAppender appender = new TestServerSocketAppender();

        // Verify the default value (should be 0 as per the field's initialization)
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        assertEquals("Default backlog should be 0", 0, backlogField.getInt(appender));

        // Set a new backlog value
        int newBacklog = 123;
        appender.setBacklog(newBacklog);

        // Verify that the internal field was updated
        assertEquals("Backlog should be updated to the value passed to setBacklog",
                newBacklog, backlogField.getInt(appender));
    }
}

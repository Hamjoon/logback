package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Test that {@link AbstractServerSocketAppender#setBacklog(int)} correctly stores the
 * supplied value in the private {@code backlog} field.
 */
public class AbstractServerSocketAppender_setBacklog_11_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that provides the required abstract methods.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Simple transformer that returns an empty byte array.
            return event -> new byte[0];
        }
    }

    @Test
    public void testSetBacklog() throws Exception {
        TestAppender appender = new TestAppender();

        // Choose a non‑default value to ensure the setter really changes the field.
        int expectedBacklog = 256;
        appender.setBacklog(expectedBacklog);

        // Access the private 'backlog' field via reflection.
        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        int actualBacklog = (int) backlogField.get(appender);

        assertEquals(
                "setBacklog should store the supplied value in the backlog field",
                expectedBacklog,
                actualBacklog
        );
    }
}

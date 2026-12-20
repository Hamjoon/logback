package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.protocol.Protocol;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setQueueSize_13_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that avoids any network activity. Only the abstract methods required
     * for instantiation are overridden.
     */
    private static class DummyAppender extends AbstractSocketAppender<Object> {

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
            // No‑op – we never actually log anything in this test.
        }

        @Override
        protected Protocol<Object> getPST() {
            // No protocol is needed for this test.
            return null;
        }
    }

    @Test
    public void testSetQueueSize() throws Exception {
        DummyAppender appender = new DummyAppender();

        // Verify the default value (as defined in AbstractSocketAppender) is 0.
        int defaultQueueSize = (int) getDeclaredField(appender, "queueSize");
        assertEquals("Default queueSize should be 0", 0, defaultQueueSize);

        // Set a positive queue size and verify the field is updated.
        appender.setQueueSize(10);
        int positiveQueueSize = (int) getDeclaredField(appender, "queueSize");
        assertEquals("queueSize should be updated to 10", 10, positiveQueueSize);

        // Set the queue size back to zero and verify.
        appender.setQueueSize(0);
        int zeroQueueSize = (int) getDeclaredField(appender, "queueSize");
        assertEquals("queueSize should be updated to 0", 0, zeroQueueSize);

        // According to the Javadoc, a negative value is illegal.
        // Verify that an IllegalArgumentException is thrown.
        try {
            appender.setQueueSize(-5);
            fail("Expected IllegalArgumentException for negative queueSize");
        } catch (IllegalArgumentException ignored) {
            // Expected path.
        }
    }

    /**
     * Helper that uses reflection to read a private/protected field from
     * {@link AbstractSocketAppender}. The field is declared in the superclass,
     * so we obtain it from the superclass of the concrete instance.
     */
    private static Object getDeclaredField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field field = target.getClass()
                .getSuperclass()
                .getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}

package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_SBDTest {

    /**
     * Simple concrete subclass of {@link AbstractSocketAppender} so that we can
     * instantiate it and inspect the {@code queueSize} field via reflection.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        /* --------------------------------------------------------------------
         * The abstract methods defined in {@link AbstractSocketAppender} must be
         * implemented with the same (public) visibility and exact signatures.
         * -------------------------------------------------------------------- */

        @Override
        public String getRemoteHost() {
            // Not used in this test
            return "localhost";
        }

        @Override
        public int getPort() {
            // Not used in this test
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            // Not used in this test
            return null;
        }

        @Override
        public int getRemotePort() {
            // Not used in this test
            return 0;
        }

        /**
         * In the version of Logback used for the kata the {@code AbstractSocketAppender}
         * declares an additional abstract method {@code getPST()} that returns a
         * {@link PatternLayoutEncoderBase}.  The concrete implementation is not
         * required for the queue‑size test, so we simply return {@code null}.
         */
        @Override
        public PatternLayoutEncoderBase<Object> getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for the queueSize test
        }
    }

    /**
     * Verifies that {@code setQueueSize(int)} correctly updates the internal
     * {@code queueSize} field. The test uses reflection to read the private field
     * because the class does not expose a public accessor.
     */
    @Test
    public void testSetQueueSize() throws Exception {
        TestAppender appender = new TestAppender();

        // 1. Verify the default value (should be 0 as per Logback source)
        int defaultSize = (int) getPrivateField(appender, "queueSize");
        assertEquals("Default queueSize should be 0", 0, defaultSize);

        // 2. Set a positive queue size and verify the field is updated
        int newSize = 7;
        appender.setQueueSize(newSize);
        int afterSetSize = (int) getPrivateField(appender, "queueSize");
        assertEquals("queueSize should be updated to the value passed to setQueueSize",
                newSize, afterSetSize);

        // 3. Set the queue size back to zero (synchronous mode) and verify
        appender.setQueueSize(0);
        int zeroSize = (int) getPrivateField(appender, "queueSize");
        assertEquals("queueSize should be 0 after setting it to zero", 0, zeroSize);
    }

    /**
     * Utility method that makes a private field accessible and returns its value.
     *
     * @param target    the object whose field should be read
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}

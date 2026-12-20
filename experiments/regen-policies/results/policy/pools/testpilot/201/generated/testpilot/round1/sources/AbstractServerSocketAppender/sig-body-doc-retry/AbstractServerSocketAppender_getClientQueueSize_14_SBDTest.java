package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_SBDTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} used for testing.
     */
    private static class DummyAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for test
        }

        @Override
        protected void stopServer() {
            // no‑op for test
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op for test
        }

        @Override
        protected void preProcessEvent(Object event) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutEncoder getPST() {
            // no‑op for test – returning null is acceptable for this unit test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }
    }

    @Test
    public void testGetClientQueueSize() throws Exception {
        DummyAppender appender = new DummyAppender();

        // Use reflection to set the protected field 'clientQueueSize' to a known value.
        int expectedSize = 42;
        Field clientQueueSizeField = AbstractServerSocketAppender.class
                .getDeclaredField("clientQueueSize");
        clientQueueSizeField.setAccessible(true);
        clientQueueSizeField.setInt(appender, expectedSize);

        // Verify that the getter returns the value we set.
        int actualSize = appender.getClientQueueSize();
        assertEquals(
                "The client queue size returned by getClientQueueSize() should match the value set via reflection.",
                expectedSize,
                actualSize);
    }
}

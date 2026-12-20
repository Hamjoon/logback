package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 * The test creates a minimal concrete subclass of {@link AbstractServerSocketAppender}
 * and verifies that the internal {@code clientQueueSize} field is updated
 * when the setter is invoked.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiation in the test.
     */
    private static class DummyServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // No‑op for testing
        }

        @Override
        protected void stopServer() {
            // No‑op for testing
        }

        @Override
        protected void postProcessEvent(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No‑op for testing – the transformer is not needed for this test
            return null;
        }

        @Override
        public void start() {
            // No‑op for testing
        }

        @Override
        public void stop() {
            // No‑op for testing
        }
    }

    @Test
    public void testSetClientQueueSize() throws Exception {
        DummyServerSocketAppender appender = new DummyServerSocketAppender();

        // Verify default value (should be 0 as per source)
        Field field = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        field.setAccessible(true);
        assertEquals("Default clientQueueSize should be 0", 0, field.getInt(appender));

        // Set a new queue size
        int newSize = 42;
        appender.setClientQueueSize(newSize);

        // Verify that the internal field reflects the new value
        assertEquals("clientQueueSize should be updated by setter", newSize, field.getInt(appender));
    }
}

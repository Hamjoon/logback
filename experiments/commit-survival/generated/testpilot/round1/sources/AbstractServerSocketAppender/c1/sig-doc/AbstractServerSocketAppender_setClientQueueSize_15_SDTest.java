package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 * The test creates a concrete subclass of the abstract class, invokes the
 * setter and verifies (via reflection) that the internal {@code clientQueueSize}
 * field is updated accordingly.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiation in the test.
     */
    private static class DummyServerAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // No‑op for test
        }

        @Override
        protected void stopServer() {
            // No‑op for test
        }

        @Override
        public int getServerPort() {
            return 0;
        }

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public String getRemoteAddress() {
            return null;
        }

        @Override
        protected AppenderBase<Object> createClientAppender() {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testSetClientQueueSize() throws Exception {
        DummyServerAppender appender = new DummyServerAppender();

        // Access the (protected) clientQueueSize field via reflection
        Field queueSizeField = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);

        // Verify the default value (logback's default is 256)
        int defaultSize = (int) queueSizeField.get(appender);
        assertEquals("Default clientQueueSize should be 256", 256, defaultSize);

        // Change the queue size using the public setter
        int newSize = 123;
        appender.setClientQueueSize(newSize);

        // Verify that the field now holds the new value
        int actualSize = (int) queueSizeField.get(appender);
        assertEquals("clientQueueSize should be updated by setClientQueueSize", newSize, actualSize);
    }
}

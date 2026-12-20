package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected String getRemoteHost(Object event) {
            // Simple stub – not used in this test.
            return "localhost";
        }

        @Override
        protected ServerSocketAcceptor getPST() {
            // Stub implementation – not needed for this test.
            return null;
        }
    }

    @Test
    public void testSetClientQueueSize() throws Exception {
        // Arrange: create the concrete appender instance.
        TestAppender appender = new TestAppender();

        // Verify the default value (as defined in the source, typically 0).
        Field queueSizeField = AbstractServerSocketAppender.class.getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        int defaultSize = (int) queueSizeField.get(appender);
        assertEquals("Default clientQueueSize should be 0", 0, defaultSize);

        // Act: set a new queue size.
        int newSize = 42;
        appender.setClientQueueSize(newSize);

        // Assert: the internal field reflects the new value.
        int actualSize = (int) queueSizeField.get(appender);
        assertEquals("clientQueueSize should be updated by setClientQueueSize", newSize, actualSize);
    }
}

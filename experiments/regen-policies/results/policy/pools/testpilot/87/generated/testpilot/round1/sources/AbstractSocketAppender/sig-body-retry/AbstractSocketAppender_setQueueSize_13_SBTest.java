package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import java.lang.reflect.Field;
import java.net.InetAddress;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setQueueSize_13_SBTest {

    /**
     * Verifies that {@link AbstractSocketAppender#setQueueSize(int)} correctly
     * updates the internal {@code queueSize} field.
     */
    @Test
    public void testSetQueueSize() throws Exception {
        // Arrange: create a concrete instance of the abstract class
        TestAppender appender = new TestAppender();

        // Act: set a specific queue size
        int expectedQueueSize = 256;
        appender.setQueueSize(expectedQueueSize);

        // Assert: the private field "queueSize" now holds the expected value
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        int actualQueueSize = (int) queueSizeField.get(appender);
        assertEquals("queueSize should be updated by setQueueSize()", expectedQueueSize, actualQueueSize);
    }

    /**
     * Minimal concrete subclass of {@link AbstractSocketAppender} required for testing.
     * Only the abstract methods are implemented; all other behaviour is irrelevant
     * for the {@code setQueueSize} test.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: not needed for this test
        }
    }
}

package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_SBDTest {

    @Test
    public void testGetQueueSize() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing.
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
            protected OutputStream getPST() {
                // Return a dummy output stream; the actual content is irrelevant for this test.
                return new ByteArrayOutputStream();
            }
        };

        // Verify the default queue size (implementation‑defined, but we capture it).
        int defaultQueueSize = appender.getQueueSize();

        // Change the queue size via the public setter.
        int newQueueSize = 123;
        appender.setQueueSize(newQueueSize);

        // The getter must return the value that was set.
        assertEquals("getQueueSize should return the value set by setQueueSize",
                newQueueSize, appender.getQueueSize());

        // Ensure the value actually changed from the default.
        assertNotEquals("Queue size should differ from the default after setting a new value",
                defaultQueueSize, appender.getQueueSize());
    }
}

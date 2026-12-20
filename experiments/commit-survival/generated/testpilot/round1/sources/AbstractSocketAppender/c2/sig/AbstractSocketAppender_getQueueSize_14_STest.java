package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractSocketAppender#getQueueSize()}.
 */
public class AbstractSocketAppender_getQueueSize_14_STest {

    @Test
    public void testGetQueueSize() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing.
            }

            @Override
            protected void connect() throws java.io.IOException {
                // No‑op for testing.
            }

            @Override
            protected void closeOutputStream() {
                // No‑op for testing.
            }

            @Override
            protected void writeOut(Object eventObject) throws java.io.IOException {
                // No‑op for testing.
            }

            @Override
            protected void postProcess(Object eventObject) {
                // No‑op for testing.
            }
        };

        // Verify the default queue size is a positive integer (the default in Logback is 256).
        int defaultSize = appender.getQueueSize();
        assertThat("Default queue size should be > 0", defaultSize, Matchers.greaterThan(0));

        // Change the queue size using the public setter (if present) and verify the getter reflects it.
        int newSize = 512;
        // The AbstractSocketAppender class provides a public setQueueSize(int) method.
        appender.setQueueSize(newSize);

        // Assert that the getter now returns the value we set.
        assertEquals("Queue size should reflect the value set via setQueueSize()", newSize, appender.getQueueSize());
    }
}

package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.OutputStream;
import java.io.IOException;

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
            protected void connect() throws IOException {
                // No‑op for testing.
            }

            @Override
            protected void closeOutputStream() {
                // No‑op for testing.
            }

            @Override
            protected void writeOut(Object eventObject) throws IOException {
                // No‑op for testing.
            }

            @Override
            protected void postProcess(Object eventObject) {
                // No‑op for testing.
            }

            // The abstract method getPST() must be implemented; returning null is sufficient for the test.
            @Override
            protected OutputStream getPST() {
                return null;
            }
        };

        // Verify the default queue size is a positive integer (the default in Logback is 256).
        int defaultSize = appender.getQueueSize();
        assertThat("Default queue size should be > 0", defaultSize, Matchers.greaterThan(0));

        // Change the queue size using the public setter and verify the getter reflects it.
        int newSize = 512;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should reflect the value set via setQueueSize()", newSize, appender.getQueueSize());
    }
}

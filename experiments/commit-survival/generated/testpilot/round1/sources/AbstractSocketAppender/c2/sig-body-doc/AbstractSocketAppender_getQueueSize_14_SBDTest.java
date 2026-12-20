package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code getQueueSize()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            // Dummy host – not used in this test
            return "localhost";
        }

        @Override
        public int getPort() {
            // Dummy port – not used in this test
            return 0;
        }

        // The abstract class already provides a functional start/stop,
        // but we expose them to keep the class concrete.
        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testGetQueueSize() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default (if any) is not the test value
        int defaultSize = appender.getQueueSize();
        assertNotEquals("Pre‑condition: default queue size should differ from test value",
                42, defaultSize);

        // Set a specific queue size and verify the getter returns it
        int expectedQueueSize = 42;
        appender.setQueueSize(expectedQueueSize);
        assertEquals("getQueueSize() should return the value set via setQueueSize()",
                expectedQueueSize, appender.getQueueSize());
    }
}

package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class AbstractSocketAppender_append_3_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * exposes the internal event queue for verification.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private BlockingQueue<String> testQueue;

        TestAppender(int queueSize) {
            setQueueSize(queueSize);
        }

        @Override
        public String getRemoteHost() {
            // Not used in this test – return a dummy value.
            return "localhost";
        }

        @Override
        public int getPort() {
            // Not used in this test – return a dummy value.
            return 0;
        }

        @Override
        public Duration getReconnectionDelay() {
            // No reconnection needed for the test.
            // In recent Logback versions the factory method is {@code Duration.buildDuration(String)}.
            // If that method is not available, {@code Duration.valueOf(String)} can be used.
            // Here we use {@code Duration.buildDuration("0")} which is present in the version
            // bundled with the test harness.
            return Duration.buildDuration("0");
        }

        @Override
        protected void startInternal() {
            // Initialise a bounded queue that the AbstractSocketAppender will use.
            testQueue = new LinkedBlockingQueue<>(getQueueSize());
            // The protected method {@code setQueue} is the official way to inject a queue.
            setQueue(testQueue);
        }

        @Override
        protected void stopInternal() {
            // No resources to release for the test implementation.
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing required for the test.
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // No layout transformation needed – return null.
            return null;
        }

        BlockingQueue<String> getQueue() {
            return testQueue;
        }
    }

    @Test
    public void testAppend() {
        // Create an appender with a small queue.
        TestAppender appender = new TestAppender(5);
        appender.setName("TEST_APPENDER");

        // Start the appender – this will initialise the internal queue.
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // Append a single event and verify it is queued.
        String firstEvent = "first-event";
        appender.append(firstEvent);
        assertEquals("Queue should contain exactly one element after first append", 1, appender.getQueue().size());
        assertEquals("Queued element should be the first event", firstEvent, appender.getQueue().peek());

        // Stop the appender – further appends must be ignored.
        appender.stop();
        assertFalse("Appender should be stopped", appender.isStarted());

        // Attempt to append another event after stop.
        appender.append("second-event");
        // Queue size must remain unchanged.
        assertEquals("Queue size must remain unchanged after append on stopped appender", 1, appender.getQueue().size());
        assertEquals("The original event must still be present", firstEvent, appender.getQueue().peek());
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Tests the protected {@code append(E)} method of {@link AsyncAppenderBase}.
 */
public class AsyncAppenderBase_append_5_STest {

    /**
     * A concrete subclass that exposes the protected {@code append} method.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        void publicAppend(String event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() throws Exception {
        // Create the async appender and configure a small queue.
        TestAsyncAppender async = new TestAsyncAppender();
        async.setQueueSize(10);
        async.setDiscardingThreshold(0);
        async.setMaxFlushTime(100);

        // Mock an appender that will receive the event.
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = Mockito.mock(Appender.class);
        CountDownLatch latch = new CountDownLatch(1);
        Mockito.doAnswer(invocation -> {
            String received = invocation.getArgument(0);
            assertEquals("test-event", received);
            latch.countDown();
            return null;
        }).when(mockAppender).doAppend(Mockito.anyString());

        // Attach the mock appender and start the async appender.
        async.addAppender(mockAppender);
        async.start();

        // Invoke the protected append method via the public wrapper.
        async.publicAppend("test-event");

        // Verify that the mock appender received the event within a reasonable time.
        assertTrue("The event was not processed by the attached appender",
                latch.await(2, TimeUnit.SECONDS));

        // Clean up.
        async.stop();
    }
}

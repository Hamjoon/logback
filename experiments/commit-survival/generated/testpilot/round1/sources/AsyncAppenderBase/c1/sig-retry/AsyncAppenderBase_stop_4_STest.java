package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code stop()} method of {@link AsyncAppenderBase}.
 */
public class AsyncAppenderBase_stop_4_STest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that simply
     * returns a {@link Delayable} wrapping the event object unchanged.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected Delayable buildEventDelayable(Object eventObject) {
            // Use the protected inner class Delayable provided by AsyncAppenderBase.
            return new Delayable(eventObject);
        }
    }

    @Test
    public void testStop() throws Exception {
        // Create the async appender and a mock attached appender.
        TestAsyncAppender async = new TestAsyncAppender();

        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        async.addAppender(mockAppender);

        // Start the async appender – this creates and starts the worker thread.
        async.start();
        assertTrue("AsyncAppenderBase should be started", async.isStarted());

        // Invoke stop().
        async.stop();

        // Verify that the attached appender was stopped.
        Mockito.verify(mockAppender, Mockito.times(1)).stop();

        // The async appender itself must report not started.
        assertFalse("AsyncAppenderBase should be stopped", async.isStarted());

        // Using reflection, check that the internal worker thread is no longer alive.
        Field workerField = AsyncAppenderBase.class.getDeclaredField("worker");
        workerField.setAccessible(true);
        Thread worker = (Thread) workerField.get(async);
        if (worker != null) {
            assertThat("Worker thread must be terminated", worker.isAlive(), Matchers.is(false));
        }
    }
}

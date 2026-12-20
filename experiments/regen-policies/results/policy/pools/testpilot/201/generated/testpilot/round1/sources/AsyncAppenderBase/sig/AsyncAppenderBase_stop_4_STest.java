package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.InOrder;
import ch.qos.logback.core.Appender;

import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#stop()}.
 */
public class AsyncAppenderBase_stop_4_STest {

    @Test
    public void testStop() throws Exception {
        // Create a mock appender that will be attached to the async appender.
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.isStarted()).thenReturn(true);

        // Instantiate the async appender with a small queue to keep the test fast.
        AsyncAppenderBase<Object> async = new AsyncAppenderBase<>();
        async.setQueueSize(2);               // small queue
        async.setDiscardingThreshold(0);     // do not discard
        async.addAppender(mockAppender);
        async.start();

        // Ensure the worker thread has started.
        Field workerField = AsyncAppenderBase.class.getDeclaredField("worker");
        workerField.setAccessible(true);
        Thread workerThread = (Thread) workerField.get(async);
        assertNotNull("Worker thread should be created after start()", workerThread);
        // Give the worker a moment to become alive.
        Thread.sleep(50);
        assertTrue("Worker thread should be alive after start()", workerThread.isAlive());

        // Append a couple of events so the worker has something to process.
        async.doAppend(new Object());
        async.doAppend(new Object());

        // Now stop the async appender.
        async.stop();

        // Verify that the async appender reports stopped.
        assertFalse("AsyncAppenderBase should report not started after stop()", async.isStarted());

        // Verify that the worker thread has terminated.
        // The stop method joins the worker thread, so it should be dead now.
        assertFalse("Worker thread should be terminated after stop()", workerThread.isAlive());

        // Verify that the attached appender's stop() method was invoked.
        Mockito.verify(mockAppender, Mockito.times(1)).stop();

        // Verify that the attached appender's start() method was NOT called by stop().
        // (Only stop should be called.) This also ensures no extra interactions.
        InOrder inOrder = Mockito.inOrder(mockAppender);
        inOrder.verify(mockAppender).stop();
        inOrder.verifyNoMoreInteractions();
    }
}

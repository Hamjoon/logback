package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code configureClient} method of {@link RemoteReceiverServerRunner}.
 */
public class RemoteReceiverServerRunner_configureClient_1_SBTest {

    @Test
    public void testConfigureClient() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a runner with a known context and queue size
        // -----------------------------------------------------------------
        final Context mockContext = Mockito.mock(Context.class);

        // mock the required constructor arguments
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> mockListener = Mockito.mock(ServerListener.class);
        Executor mockExecutor = Mockito.mock(Executor.class);

        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(mockListener, mockExecutor, 0) {
            @Override
            public Context getContext() {
                return mockContext;
            }
        };

        // the field clientQueueSize is protected in the real class; set it via reflection
        java.lang.reflect.Field sizeField = RemoteReceiverServerRunner.class
                .getDeclaredField("clientQueueSize");
        sizeField.setAccessible(true);
        sizeField.setInt(runner, 7); // arbitrary positive size

        // -----------------------------------------------------------------
        // Arrange – mock a client that will receive the configuration
        // -----------------------------------------------------------------
        RemoteReceiverClient mockClient = Mockito.mock(RemoteReceiverClient.class);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        boolean result = runner.configureClient(mockClient);

        // -----------------------------------------------------------------
        // Assert – verify behaviour and state
        // -----------------------------------------------------------------
        assertTrue("configureClient should return true", result);

        // verify that the context was set on the client
        Mockito.verify(mockClient).setContext(mockContext);

        // capture the queue that was passed to the client
        ArgumentCaptor<ArrayBlockingQueue> queueCaptor =
                ArgumentCaptor.forClass(ArrayBlockingQueue.class);
        Mockito.verify(mockClient).setQueue(queueCaptor.capture());

        ArrayBlockingQueue<?> capturedQueue = queueCaptor.getValue();
        assertNotNull("Queue should not be null", capturedQueue);
        // the queue must be an ArrayBlockingQueue with the size we configured
        assertThat(capturedQueue, instanceOf(ArrayBlockingQueue.class));
        assertEquals("Queue capacity should match clientQueueSize",
                7, capturedQueue.remainingCapacity() + capturedQueue.size());

        // the queue should be able to hold Serializable objects (type erasure prevents a
        // direct generic check, but we can at least ensure it accepts a Serializable)
        Serializable dummy = Mockito.mock(Serializable.class);
        @SuppressWarnings("unchecked")
        boolean offered = ((ArrayBlockingQueue) capturedQueue).offer(dummy);
        assertTrue("Queue should accept Serializable elements", offered);
    }
}

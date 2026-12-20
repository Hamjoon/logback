package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class RemoteReceiverServerRunner_configureClient_1_SBDTest {

    /**
     * Concrete subclass that exposes the protected {@code configureClient} method
     * and allows us to set the {@code clientQueueSize} field.
     */
    private static class TestRunner extends RemoteReceiverServerRunner {
        // RemoteReceiverServerRunner is abstract; we provide a no‑op implementation.
        @Override
        protected void startServer() {
            // no operation needed for this test
        }

        /** Expose the protected method for testing. */
        boolean callConfigureClient(RemoteReceiverClient client) {
            return configureClient(client);
        }

        /** Helper to change the queue size used by the runner. */
        void setClientQueueSize(int size) {
            this.clientQueueSize = size;
        }
    }

    @Test
    public void testConfigureClient() {
        // Mocks
        RemoteReceiverClient client = mock(RemoteReceiverClient.class);
        Context context = mock(Context.class);

        // Runner under test
        TestRunner runner = new TestRunner();
        runner.setContext(context);
        runner.setClientQueueSize(7); // arbitrary non‑default size to verify the queue capacity

        // Exercise
        boolean result = runner.callConfigureClient(client);

        // Verify return value
        assertTrue("configureClient should return true", result);

        // Verify that the client received the correct context
        verify(client, times(1)).setContext(context);

        // Capture the queue that was set on the client
        ArgumentCaptor<BlockingQueue<Serializable>> queueCaptor =
                ArgumentCaptor.forClass(BlockingQueue.class);
        verify(client, times(1)).setQueue(queueCaptor.capture());

        BlockingQueue<Serializable> capturedQueue = queueCaptor.getValue();
        assertThat("Queue should be an ArrayBlockingQueue", capturedQueue, instanceOf(ArrayBlockingQueue.class));

        // Verify the capacity of the created ArrayBlockingQueue
        if (capturedQueue instanceof ArrayBlockingQueue) {
            // The capacity is not directly accessible, but we can infer it by trying to add
            // more elements than the expected size and expecting a failure.
            int capacity = 7;
            for (int i = 0; i < capacity; i++) {
                assertTrue(capturedQueue.offer(i));
            }
            // The next offer should fail because the queue is full
            assertFalse("Queue should be full after reaching its capacity", capturedQueue.offer(999));
        }
    }
}

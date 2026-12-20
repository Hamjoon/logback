package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class RemoteReceiverServerRunner_configureClient_1_SBDTest {

    /**
     * Concrete subclass that exposes the protected {@code configureClient} method.
     * The constructor forwards the required arguments to the superclass.
     */
    private static class TestRunner extends RemoteReceiverServerRunner {

        TestRunner(ServerListener<RemoteReceiverClient> listener,
                   Executor executor,
                   int clientQueueSize) {
            super(listener, executor, clientQueueSize);
        }

        @Override
        protected void startServer() {
            // No‑op – we do not need a real server for this unit test.
        }

        /** Expose the protected method for testing. */
        boolean callConfigureClient(RemoteReceiverClient client) {
            return configureClient(client);
        }
    }

    @Test
    public void testConfigureClient() {
        // ----- Mocks ---------------------------------------------------------
        RemoteReceiverClient client = mock(RemoteReceiverClient.class);
        Context context = mock(Context.class);
        ServerListener<RemoteReceiverClient> listener = mock(ServerListener.class);
        Executor executor = mock(Executor.class);

        // ----- Runner under test ---------------------------------------------
        // we pass the desired queue size (7) via the constructor
        TestRunner runner = new TestRunner(listener, executor, 7);
        runner.setContext(context);

        // ----- Exercise -------------------------------------------------------
        boolean result = runner.callConfigureClient(client);

        // ----- Verify return value --------------------------------------------
        assertTrue("configureClient should return true", result);

        // ----- Verify that the client received the correct context -------------
        verify(client, times(1)).setContext(context);

        // ----- Capture the queue that was set on the client --------------------
        @SuppressWarnings("unchecked")
        ArgumentCaptor<BlockingQueue<Serializable>> queueCaptor =
                ArgumentCaptor.forClass((Class) BlockingQueue.class);
        verify(client, times(1)).setQueue(queueCaptor.capture());

        BlockingQueue<Serializable> capturedQueue = queueCaptor.getValue();
        assertThat("Queue should be an ArrayBlockingQueue", capturedQueue, instanceOf(ArrayBlockingQueue.class));

        // ----- Verify the capacity of the created ArrayBlockingQueue -----------
        if (capturedQueue instanceof ArrayBlockingQueue) {
            int capacity = 7;
            // fill the queue up to its capacity
            for (int i = 0; i < capacity; i++) {
                assertTrue("Queue should accept element " + i, capturedQueue.offer(i));
            }
            // the next offer must fail because the queue is full
            assertFalse("Queue should be full after reaching its capacity", capturedQueue.offer(999));
        }
    }
}

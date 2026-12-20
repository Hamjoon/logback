package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class RemoteReceiverServerRunner_configureClient_1_SBTest {

    @Test
    public void testConfigureClient() throws Exception {
        // Mock the Context that the runner will provide
        Context mockContext = Mockito.mock(Context.class);

        // Mock the required constructor arguments
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> mockListener = Mockito.mock(ServerListener.class);
        Executor mockExecutor = Mockito.mock(Executor.class);

        // Create a concrete instance of RemoteReceiverServerRunner that returns our mock Context
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(mockListener, mockExecutor, 0) {
            @Override
            public Context getContext() {
                return mockContext;
            }
        };

        // Set the clientQueueSize field to a known value (e.g., 7)
        int expectedQueueSize = 7;
        Field queueSizeField = RemoteReceiverServerRunner.class.getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        queueSizeField.setInt(runner, expectedQueueSize);

        // Mock the RemoteReceiverClient
        RemoteReceiverClient client = Mockito.mock(RemoteReceiverClient.class);

        // Invoke the method under test
        boolean result = runner.configureClient(client);

        // Verify the method returns true
        assertTrue("configureClient should return true", result);

        // Verify that setContext was called with the mock Context
        Mockito.verify(client, Mockito.times(1)).setContext(mockContext);

        // Capture the queue that was set on the client
        ArgumentCaptor<ArrayBlockingQueue> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
        Mockito.verify(client, Mockito.times(1)).setQueue(queueCaptor.capture());

        // Verify the captured queue is an ArrayBlockingQueue of the expected size and holds Serializable elements
        ArrayBlockingQueue<?> capturedQueue = queueCaptor.getValue();
        assertThat(capturedQueue, instanceOf(ArrayBlockingQueue.class));
        assertThat(capturedQueue.remainingCapacity() + capturedQueue.size(), is(expectedQueueSize));

        // Runtime check that the queue can accept Serializable elements
        @SuppressWarnings("unchecked")
        ArrayBlockingQueue<Serializable> serializableQueue = (ArrayBlockingQueue<Serializable>) capturedQueue;
        assertTrue("Queue should accept Serializable elements", serializableQueue.offer(Mockito.mock(Serializable.class)));
    }
}

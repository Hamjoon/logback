package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class RemoteReceiverServerRunner_configureClient_1_SBDTest {

    @Test
    public void testConfigureClient() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a mock Context that the runner will return
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // Arrange – mocks required by the RemoteReceiverServerRunner constructor
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> mockListener = Mockito.mock(ServerListener.class);
        Executor mockExecutor = Mockito.mock(Executor.class);
        int dummyPort = 0; // value is irrelevant for this test

        // -----------------------------------------------------------------
        // Arrange – a concrete runner that returns the mock Context
        // -----------------------------------------------------------------
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(mockListener, mockExecutor, dummyPort) {
            @Override
            public Context getContext() {
                return mockContext;
            }
        };

        // -----------------------------------------------------------------
        // Arrange – set the protected field clientQueueSize to a known value
        // -----------------------------------------------------------------
        java.lang.reflect.Field queueSizeField = RemoteReceiverServerRunner.class
                .getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        queueSizeField.setInt(runner, 4); // any positive number works

        // -----------------------------------------------------------------
        // Arrange – a mock client that will receive the configuration
        // -----------------------------------------------------------------
        RemoteReceiverClient mockClient = Mockito.mock(RemoteReceiverClient.class);

        // -----------------------------------------------------------------
        // Act – invoke the protected method (accessible because we are in the same
        // package) and capture the result
        // -----------------------------------------------------------------
        boolean configured = runner.configureClient(mockClient);

        // -----------------------------------------------------------------
        // Assert – the method must return true
        // -----------------------------------------------------------------
        assertTrue("configureClient should return true", configured);

        // -----------------------------------------------------------------
        // Assert – the client must have received the correct Context
        // -----------------------------------------------------------------
        Mockito.verify(mockClient).setContext(mockContext);

        // -----------------------------------------------------------------
        // Assert – the client must have received a queue of the expected size
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor =
                ArgumentCaptor.forClass((Class) ArrayBlockingQueue.class);
        Mockito.verify(mockClient).setQueue(queueCaptor.capture());

        ArrayBlockingQueue<Serializable> queue = queueCaptor.getValue();
        assertNotNull("Queue must not be null", queue);
        // The capacity of the queue equals the size we set via the reflection field.
        assertEquals("Queue capacity must match clientQueueSize", 4,
                queue.remainingCapacity() + queue.size());
    }
}

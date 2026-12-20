package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}. The test verifies that the method
 * correctly sets the {@link Context} and a queue of the expected size on the
 * supplied {@link RemoteReceiverClient}.
 */
public class RemoteReceiverServerRunner_configureClient_1_SBTest {

    @Test
    public void testConfigureClient() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Context that the runner will provide to the client
        Context mockContext = Mockito.mock(Context.class);

        // mock the client that will receive the configuration
        RemoteReceiverClient mockClient = Mockito.mock(RemoteReceiverClient.class);

        // mock the dependencies required by the RemoteReceiverServerRunner constructor
        ServerListener<RemoteReceiverClient> mockListener = Mockito.mock(ServerListener.class);
        Executor mockExecutor = Mockito.mock(Executor.class);

        // create a concrete instance of RemoteReceiverServerRunner that returns
        // the mocked Context. The class is abstract only because of the
        // protected method we want to test, so an anonymous subclass is fine.
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                mockListener, mockExecutor, 0) {
            @Override
            public Context getContext() {
                return mockContext;
            }
        };

        // the size of the queue that the runner should create; the field is
        // protected, so we set it via reflection.
        int expectedQueueSize = 7;
        java.lang.reflect.Field queueSizeField =
                RemoteReceiverServerRunner.class.getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        queueSizeField.setInt(runner, expectedQueueSize);

        // obtain a reference to the protected method and make it accessible
        java.lang.reflect.Method configureMethod =
                RemoteReceiverServerRunner.class.getDeclaredMethod(
                        "configureClient", RemoteReceiverClient.class);
        configureMethod.setAccessible(true);

        // ----- act -----------------------------------------------------------
        boolean result = (Boolean) configureMethod.invoke(runner, mockClient);

        // ----- assert --------------------------------------------------------
        // the method should return true
        assertTrue("configureClient should return true", result);

        // the client must receive the same Context instance
        Mockito.verify(mockClient).setContext(mockContext);

        // capture the queue that was set on the client
        ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor =
                ArgumentCaptor.forClass(ArrayBlockingQueue.class);
        Mockito.verify(mockClient).setQueue(queueCaptor.capture());

        ArrayBlockingQueue<Serializable> actualQueue = queueCaptor.getValue();
        assertNotNull("Queue should not be null", actualQueue);
        // the queue must be empty initially
        assertEquals("Queue should be empty after creation", 0, actualQueue.size());
        // and its capacity must match the configured size
        assertEquals("Queue capacity should match clientQueueSize",
                expectedQueueSize, actualQueue.remainingCapacity());
    }
}

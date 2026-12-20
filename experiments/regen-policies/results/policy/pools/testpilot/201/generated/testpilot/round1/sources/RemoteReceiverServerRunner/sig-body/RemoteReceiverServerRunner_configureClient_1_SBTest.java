package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.Serializable;
import java.util.concurrent.ArrayBlockingQueue;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}. The test verifies that the method
 * correctly sets the {@link Context} and a newly created {@link ArrayBlockingQueue}
 * on the supplied {@link RemoteReceiverClient}, and that it returns {@code true}.
 */
public class RemoteReceiverServerRunner_configureClient_1_SBTest {

    @Test
    public void testConfigureClient() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Context that the runner will provide to the client
        Context mockContext = Mockito.mock(Context.class);

        // mock the client that will receive the configuration
        RemoteReceiverClient mockClient = Mockito.mock(RemoteReceiverClient.class);

        // create a concrete runner that returns the mocked Context
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner() {
            @Override
            public Context getContext() {
                return mockContext;
            }
        };

        // set a deterministic queue size (the field is protected in the real class)
        int expectedQueueSize = 7;
        java.lang.reflect.Field queueSizeField = RemoteReceiverServerRunner.class
                .getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        queueSizeField.setInt(runner, expectedQueueSize);

        // ----- act -----------------------------------------------------------
        boolean result = runner.configureClient(mockClient);

        // ----- assert --------------------------------------------------------
        // the method should return true
        assertTrue("configureClient should return true", result);

        // the client must receive the same Context instance
        Mockito.verify(mockClient).setContext(mockContext);

        // capture the queue that was set on the client
        ArgumentCaptor<ArrayBlockingQueue<Serializable>> queueCaptor =
                ArgumentCaptor.forClass((Class<ArrayBlockingQueue<Serializable>>)(Class<?>)ArrayBlockingQueue.class);
        Mockito.verify(mockClient).setQueue(queueCaptor.capture());

        ArrayBlockingQueue<Serializable> actualQueue = queueCaptor.getValue();
        assertNotNull("Queue passed to client must not be null", actualQueue);
        // verify that the queue is an ArrayBlockingQueue with the expected capacity
        assertThat(actualQueue, instanceOf(ArrayBlockingQueue.class));
        assertEquals("Queue capacity should match clientQueueSize",
                expectedQueueSize, actualQueue.remainingCapacity() + actualQueue.size());
    }
}

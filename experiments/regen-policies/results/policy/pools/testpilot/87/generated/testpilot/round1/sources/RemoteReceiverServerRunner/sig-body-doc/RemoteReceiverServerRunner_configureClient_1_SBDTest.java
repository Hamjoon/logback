package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.ArrayBlockingQueue;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RemoteReceiverServerRunner_configureClient_1_SBDTest {

    /**
     * Subclass that exposes the protected {@code configureClient} method as public.
     */
    private static class TestRunner extends RemoteReceiverServerRunner {
        public boolean callConfigureClient(RemoteReceiverClient client) {
            return super.configureClient(client);
        }
    }

    @Test
    public void testConfigureClient() throws Exception {
        // Arrange
        Context mockContext = mock(Context.class);
        RemoteReceiverClient mockClient = mock(RemoteReceiverClient.class);

        TestRunner runner = new TestRunner();
        // set the Context (inherited from ContextAwareBase)
        runner.setContext(mockContext);

        // set the clientQueueSize field (protected int clientQueueSize)
        Field queueSizeField = RemoteReceiverServerRunner.class.getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        int expectedQueueSize = 10;
        queueSizeField.setInt(runner, expectedQueueSize);

        // Act
        boolean result = runner.callConfigureClient(mockClient);

        // Assert
        assertTrue("configureClient should return true", result);

        // Verify that the client received the same Context instance
        verify(mockClient, times(1)).setContext(mockContext);

        // Capture the queue that was set on the client
        ArgumentCaptor<ArrayBlockingQueue> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
        verify(mockClient, times(1)).setQueue(queueCaptor.capture());

        ArrayBlockingQueue<?> actualQueue = queueCaptor.getValue();
        assertNotNull("Queue should not be null", actualQueue);
        assertEquals("Queue capacity should match clientQueueSize",
                expectedQueueSize, actualQueue.remainingCapacity() + actualQueue.size());
    }
}

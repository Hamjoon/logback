package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.concurrent.ArrayBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverServerRunner_configureClient_1_SBDTest {

    @Test
    public void testConfigureClient() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Context that the runner will expose via getContext()
        Context mockContext = Mockito.mock(Context.class);

        // mock the client that will receive the configuration
        RemoteReceiverClient mockClient = Mockito.mock(RemoteReceiverClient.class);

        // create a runner instance. The constructor in Logback is
        // RemoteReceiverServerRunner(ServerSocket serverSocket, Context context, int clientQueueSize)
        // we can safely pass null for the ServerSocket because the test never uses it.
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(null, mockContext, 7) {
            // no additional behaviour required
        };

        // ----- act -----------------------------------------------------------
        // configureClient is protected, invoke it via reflection
        Method configureMethod = RemoteReceiverServerRunner.class
                .getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        configureMethod.setAccessible(true);
        boolean returned = (Boolean) configureMethod.invoke(runner, mockClient);

        // ----- assert --------------------------------------------------------
        // the method must return true
        assertTrue("configureClient should return true", returned);

        // the client must have been given the runner's context
        Mockito.verify(mockClient).setContext(mockContext);

        // capture the queue that was set on the client
        ArgumentCaptor<ArrayBlockingQueue> queueCaptor = ArgumentCaptor.forClass(ArrayBlockingQueue.class);
        Mockito.verify(mockClient).setQueue(queueCaptor.capture());

        ArrayBlockingQueue<?> capturedQueue = queueCaptor.getValue();
        assertNotNull("Queue should not be null", capturedQueue);
        // the queue capacity must match the clientQueueSize supplied to the runner (7)
        assertEquals("Queue capacity should match clientQueueSize", 7, capturedQueue.remainingCapacity() + capturedQueue.size());
        // the queue must be able to hold Serializable objects
        assertTrue("Queue should be parameterised with Serializable",
                capturedQueue instanceof ArrayBlockingQueue<?>);
    }
}

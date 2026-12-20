package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tests for {@link RemoteReceiverStreamClient#setQueue(java.util.concurrent.BlockingQueue)}.
 */
public class RemoteReceiverStreamClient_setQueue_1_SDTest {

    @Test
    public void testSetQueue() throws Exception {
        // Create a real instance of RemoteReceiverStreamClient using a CALLS_REAL_METHODS mock.
        // This avoids having to satisfy any constructor arguments while still exercising the real method.
        RemoteReceiverStreamClient client = Mockito.mock(RemoteReceiverStreamClient.class, Mockito.CALLS_REAL_METHODS);

        // Prepare two distinct queues.
        BlockingQueue<Serializable> firstQueue = new LinkedBlockingQueue<>();
        BlockingQueue<Serializable> secondQueue = new LinkedBlockingQueue<>();

        // Set the first queue and verify the internal field is updated.
        client.setQueue(firstQueue);
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object internalQueue = queueField.get(client);
        assertSame("The internal queue should reference the first queue after first setQueue call", firstQueue, internalQueue);

        // Set a second queue and verify the internal field now references the new queue.
        client.setQueue(secondQueue);
        Object internalQueueAfterSecondSet = queueField.get(client);
        assertSame("The internal queue should be replaced by the second queue after second setQueue call",
                secondQueue, internalQueueAfterSecondSet);
    }
}

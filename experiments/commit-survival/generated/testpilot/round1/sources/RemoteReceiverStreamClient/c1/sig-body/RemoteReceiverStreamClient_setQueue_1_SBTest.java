package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tests for {@link RemoteReceiverStreamClient#setQueue(java.util.concurrent.BlockingQueue)}.
 */
public class RemoteReceiverStreamClient_setQueue_1_SBTest {

    @Test
    public void testSetQueue() throws Exception {
        // Create a mock that calls real methods (no constructor execution needed for this test)
        RemoteReceiverStreamClient client = Mockito.mock(RemoteReceiverStreamClient.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a concrete queue instance
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();

        // Invoke the method under test
        client.setQueue(queue);

        // Use reflection to read the private 'queue' field
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        Object fieldValue = queueField.get(client);

        // Verify that the field now references the same queue instance we passed
        assertSame("The internal queue should be the same instance supplied to setQueue()", queue, fieldValue);

        // Also verify that setting a null queue works as expected
        client.setQueue(null);
        Object nullFieldValue = queueField.get(client);
        assertNull("The internal queue should be null after setting null", nullFieldValue);
    }
}

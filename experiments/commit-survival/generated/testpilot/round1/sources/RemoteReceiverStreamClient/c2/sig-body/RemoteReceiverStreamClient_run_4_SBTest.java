package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link RemoteReceiverStreamClient#run()} method.
 * <p>
 * The test creates a spy of {@code RemoteReceiverStreamClient} and injects a mock
 * {@link ObjectOutputStream}. A queue containing {@code CoreConstants.OOS_RESET_FREQUENCY}
 * serializable events is supplied. The client is executed in a separate thread,
 * then interrupted. The test verifies that:
 * <ul>
 *   <li>each event is written to the stream and flushed,</li>
 *   <li>the stream is reset exactly once after the configured number of events,</li>
 *   <li>the stream is closed and the client finishes without throwing.</li>
 * </ul>
 */
public class RemoteReceiverStreamClient_run_4_SBTest {

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a queue with exactly OOS_RESET_FREQUENCY events.
        // -----------------------------------------------------------------
        final int resetFreq = CoreConstants.OOS_RESET_FREQUENCY; // usually 16
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        List<Serializable> payload = new ArrayList<>();
        for (int i = 0; i < resetFreq; i++) {
            Serializable obj = mock(Serializable.class);
            payload.add(obj);
            queue.add(obj);
        }

        // -----------------------------------------------------------------
        // 2. Create a mock ObjectOutputStream that records interactions.
        // -----------------------------------------------------------------
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);

        // -----------------------------------------------------------------
        // 3. Spy on RemoteReceiverStreamClient and inject the queue, clientId,
        //    and the mocked OOS.  Also suppress the real close() method.
        // -----------------------------------------------------------------
        RemoteReceiverStreamClient client = Mockito.spy(new RemoteReceiverStreamClient());

        // clientId field (protected in the original class)
        Field clientIdField = RemoteReceiverStreamClient.class.getDeclaredField("clientId");
        clientIdField.setAccessible(true);
        clientIdField.set(client, "testClient");

        // queue field (protected in the original class)
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, queue);

        // stub createObjectOutputStream() to return our mock
        doReturn(mockOos).when(client).createObjectOutputStream();

        // suppress the real close() – we only want to verify that the OOS is closed
        doNothing().when(client).close();

        // -----------------------------------------------------------------
        // 4. Run the client in its own thread.
        // -----------------------------------------------------------------
        Thread t = new Thread(() -> client.run(), "RemoteReceiverStreamClient-test-thread");
        t.start();

        // Give the thread a moment to process all queued events.
        // The loop will block on queue.take() after the last element,
        // so we interrupt it shortly afterwards.
        Thread.sleep(200);
        t.interrupt();
        t.join(2000); // wait for graceful termination

        // -----------------------------------------------------------------
        // 5. Verify interactions with the mock ObjectOutputStream.
        // -----------------------------------------------------------------
        // a) writeObject and flush must be called once per payload element.
        for (Serializable obj : payload) {
            verify(mockOos, times(1)).writeObject(obj);
            verify(mockOos, times(1)).flush();
        }

        // b) reset must be called exactly once after resetFreq events.
        verify(mockOos, times(1)).reset();

        // c) the stream must be closed quietly in the finally block.
        verify(mockOos, atLeastOnce()).close(); // closeQuietly delegates to close()
        // Since CloseUtil.closeQuietly catches exceptions, we only need to ensure
        // that close() was attempted.

        // -----------------------------------------------------------------
        // 6. Ensure the thread has indeed terminated.
        // -----------------------------------------------------------------
        assertFalse("Thread should have terminated after interruption", t.isAlive());
    }
}

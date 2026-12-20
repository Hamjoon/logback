package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.SocketException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link RemoteReceiverStreamClient#run()} method.
 * The test creates a concrete subclass that overrides the creation of the
 * {@link ObjectOutputStream} and the {@code close()} method so that no real
 * network resources are used. A queue with a known number of events is fed to
 * the client, the client is run in a separate thread and then interrupted.
 * The test verifies that the client writes each event, flushes after each
 * write and resets the stream after {@link CoreConstants#OOS_RESET_FREQUENCY}
 * objects have been written.
 */
public class RemoteReceiverStreamClient_run_4_SBTest {

    @Test
    public void testRun() throws Exception {
        // ---- 1. Prepare a mock ObjectOutputStream ----
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);

        // ---- 2. Prepare a queue with exactly OOS_RESET_FREQUENCY events ----
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        int resetFreq = CoreConstants.OOS_RESET_FREQUENCY; // usually 16
        for (int i = 0; i < resetFreq; i++) {
            queue.add("msg-" + i);
        }

        // ---- 3. Create a concrete test client that uses the mock OOS ----
        RemoteReceiverStreamClient testClient = new RemoteReceiverStreamClient() {
            @Override
            protected ObjectOutputStream createObjectOutputStream() throws IOException {
                return mockOos;
            }

            @Override
            protected void close() {
                // suppress real socket close
            }
        };

        // ---- 4. Inject the queue and a clientId via reflection ----
        java.lang.reflect.Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(testClient, queue);

        java.lang.reflect.Field clientIdField = RemoteReceiverStreamClient.class.getDeclaredField("clientId");
        clientIdField.setAccessible(true);
        clientIdField.set(testClient, "testClient-");

        // ---- 5. Run the client in its own thread ----
        Thread t = new Thread(testClient);
        t.start();

        // Give the thread a little time to process all queued events.
        // The thread will block on queue.take() after the last element.
        Thread.sleep(200);

        // Interrupt the thread so that it exits the loop and reaches the finally block.
        t.interrupt();
        t.join(2000); // ensure it finishes

        // ---- 6. Verify interactions with the mock OOS ----
        // writeObject and flush must be called exactly resetFreq times.
        for (int i = 0; i < resetFreq; i++) {
            verify(mockOos).writeObject("msg-" + i);
        }
        verify(mockOos, times(resetFreq)).flush();

        // reset must be called once after the counter reaches the reset frequency.
        verify(mockOos, atLeastOnce()).reset();

        // The stream must be closed quietly in the finally block.
        verify(mockOos, never()).close(); // CloseUtil.closeQuietly is used, not OOS.close()
        // Ensure CloseUtil was asked to close the stream (cannot verify static call directly,
        // but we can assert that no exception was thrown and the thread terminated cleanly).

        // ---- 7. Verify that the client logged the expected lifecycle messages ----
        // Since RemoteReceiverStreamClient extends ContextAwareBase, addInfo/addError delegate to the
        // internal context. We can spy on the client to capture those calls.
        RemoteReceiverStreamClient spyClient = Mockito.spy(testClient);
        // Re‑run with the spy to capture logging (using a fresh queue).
        BlockingQueue<Serializable> freshQueue = new LinkedBlockingQueue<>();
        freshQueue.add("dummy");
        queueField.set(spyClient, freshQueue);
        Thread t2 = new Thread(spyClient);
        t2.start();
        Thread.sleep(100);
        t2.interrupt();
        t2.join(2000);

        // Verify that lifecycle info messages were emitted.
        verify(spyClient, atLeastOnce()).addInfo(startsWith("testClient-"));
        // No error should have been logged for the happy path.
        verify(spyClient, never()).addError(anyString());
    }
}

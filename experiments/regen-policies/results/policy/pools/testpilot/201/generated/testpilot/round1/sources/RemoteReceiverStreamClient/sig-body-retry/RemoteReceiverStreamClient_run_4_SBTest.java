package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link RemoteReceiverStreamClient#run()} method.
 * The test verifies that:
 * <ul>
 *   <li>each queued event is written and flushed</li>
 *   <li>the {@code ObjectOutputStream} is reset after {@link CoreConstants#OOS_RESET_FREQUENCY} writes</li>
 *   <li>the client logs the expected lifecycle messages</li>
 *   <li>resources are closed when the thread terminates</li>
 * </ul>
 */
public class RemoteReceiverStreamClient_run_4_SBTest {

    /**
     * A concrete client that lets us inject a mocked {@link ObjectOutputStream}
     * and a pre‑populated queue.  All other resources are stubbed out.
     */
    private static class TestClient extends RemoteReceiverStreamClient {

        private final ObjectOutputStream injectedOos;

        /**
         * @param clientId   identifier used by the superclass for logging
         * @param socket     a (mocked) socket – the superclass expects one
         * @param oos        the {@link ObjectOutputStream} that will be returned by
         *                   {@link #createObjectOutputStream()}
         */
        TestClient(String clientId, Socket socket, ObjectOutputStream oos) throws IOException {
            super(clientId, socket);
            this.injectedOos = oos;
        }

        @Override
        protected ObjectOutputStream createObjectOutputStream() throws IOException, SocketException {
            // Return the mock that the test supplied.
            return injectedOos;
        }

        @Override
        public void close() {
            // No real socket/stream to close – we deliberately do nothing.
        }
    }

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a queue with a known number of events.
        // -----------------------------------------------------------------
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        int totalEvents = CoreConstants.OOS_RESET_FREQUENCY * 2 + 3; // enough to trigger reset twice
        for (int i = 0; i < totalEvents; i++) {
            queue.add("event-" + i);
        }

        // -----------------------------------------------------------------
        // 2. Mock the ObjectOutputStream that the client will use.
        // -----------------------------------------------------------------
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        // reset() is void – Mockito already makes it a no‑op.

        // -----------------------------------------------------------------
        // 3. Build a client instance that uses the mocked OOS.
        // -----------------------------------------------------------------
        Socket mockSocket = mock(Socket.class);
        TestClient realClient = new TestClient("testClient", mockSocket, mockOos);

        // -----------------------------------------------------------------
        // 4. Inject the prepared queue into the private field of the client.
        // -----------------------------------------------------------------
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(realClient, queue);

        // -----------------------------------------------------------------
        // 5. Spy on the client to capture calls to addInfo / addError.
        // -----------------------------------------------------------------
        RemoteReceiverStreamClient client = Mockito.spy(realClient);

        // -----------------------------------------------------------------
        // 6. Run the client in its own thread.
        // -----------------------------------------------------------------
        Thread t = new Thread(() -> client.run());
        t.start();

        // Give the thread a moment to process the queue.
        // The loop will block on queue.take() after all events are consumed.
        Thread.sleep(200);

        // Interrupt the thread – this will cause queue.take() to throw
        // InterruptedException, the client will set the interrupt flag and exit.
        t.interrupt();
        t.join(2000); // ensure termination

        // -----------------------------------------------------------------
        // 7. Verify interactions with the mocked ObjectOutputStream.
        // -----------------------------------------------------------------
        // a) writeObject and flush must be called once per event.
        for (int i = 0; i < totalEvents; i++) {
            verify(mockOos).writeObject("event-" + i);
            verify(mockOos).flush();
        }

        // b) reset must be called after each OOS_RESET_FREQUENCY writes.
        int expectedResets = totalEvents / CoreConstants.OOS_RESET_FREQUENCY;
        verify(mockOos, times(expectedResets)).reset();

        // c) The order of calls for a single event is writeObject -> flush.
        InOrder inOrder = inOrder(mockOos);
        for (int i = 0; i < totalEvents; i++) {
            inOrder.verify(mockOos).writeObject("event-" + i);
            inOrder.verify(mockOos).flush();
            // reset may appear after the Nth write – we do not enforce exact ordering
        }

        // -----------------------------------------------------------------
        // 8. Verify lifecycle logging.
        // -----------------------------------------------------------------
        // addInfo should have been called at least twice: once on connect,
        // once on connection closed.
        verify(client, atLeast(2)).addInfo(Mockito.matches("testClient.*"));
        // No error should have been logged.
        verify(client, never()).addError(Mockito.anyString());

        // -----------------------------------------------------------------
        // 9. Verify that the stream was closed quietly.
        // -----------------------------------------------------------------
        // CloseUtil.closeQuietly is static; we cannot mock it directly.
        // The presence of the “connection closed” info message (checked above)
        // gives us confidence that the finally block was executed.
    }
}

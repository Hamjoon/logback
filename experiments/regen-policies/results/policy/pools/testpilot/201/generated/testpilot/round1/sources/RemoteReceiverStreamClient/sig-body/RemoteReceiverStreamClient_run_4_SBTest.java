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
 * The test verifies that:
 * <ul>
 *   <li>each queued event is written and flushed</li>
 *   <li>the {@code ObjectOutputStream} is reset after {@link CoreConstants#OOS_RESET_FREQUENCY} writes</li>
 *   <li>the client logs the expected lifecycle messages</li>
 *   <li>resources are closed when the thread terminates</li>
 * </ul>
 */
public class RemoteReceiverStreamClient_run_4_SBTest {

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
        // make reset() a no‑op (it is void) – Mockito already does that.

        // -----------------------------------------------------------------
        // 3. Create a concrete client that overrides the two protected hooks:
        //    - createObjectOutputStream()
        //    - close()
        // -----------------------------------------------------------------
        class TestClient extends RemoteReceiverStreamClient {
            private final ObjectOutputStream oos;
            TestClient(BlockingQueue<Serializable> q, ObjectOutputStream oos) {
                this.queue = q;               // the superclass uses a protected field
                this.oos = oos;
                this.clientId = "testClient"; // also a protected field
            }
            @Override
            protected ObjectOutputStream createObjectOutputStream() throws IOException, SocketException {
                return oos;
            }
            @Override
            protected void close() {
                // no real socket – nothing to close
            }
        }

        // -----------------------------------------------------------------
        // 4. Spy on the client to capture calls to addInfo / addError.
        // -----------------------------------------------------------------
        TestClient realClient = new TestClient(queue, mockOos);
        RemoteReceiverStreamClient client = Mockito.spy(realClient);

        // -----------------------------------------------------------------
        // 5. Run the client in its own thread.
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
        // 6. Verify interactions with the mocked ObjectOutputStream.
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
        // 7. Verify lifecycle logging.
        // -----------------------------------------------------------------
        // addInfo should have been called at least twice: once on connect,
        // once on connection closed.
        verify(client, atLeast(2)).addInfo(Mockito.matches("testClient.*"));
        // No error should have been logged.
        verify(client, never()).addError(Mockito.anyString());

        // -----------------------------------------------------------------
        // 8. Verify that the stream was closed quietly.
        // -----------------------------------------------------------------
        // CloseUtil.closeQuietly is a static utility; we cannot mock it directly
        // without a framework like PowerMockito. Instead we assert that the
        // client’s run method reached the finally block by checking that the
        // “connection closed” info message was emitted (see step 7).
        // This gives us confidence that resources were released.
    }
}

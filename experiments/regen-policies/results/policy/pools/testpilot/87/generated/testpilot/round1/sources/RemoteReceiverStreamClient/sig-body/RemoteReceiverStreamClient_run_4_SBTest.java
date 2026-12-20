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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.fail;

/**
 * Tests the {@link RemoteReceiverStreamClient#run()} method.
 *
 * The test creates a concrete subclass that overrides the
 * {@code createObjectOutputStream()}, {@code close()}, {@code addInfo()}
 * and {@code addError()} methods so that we can inject a mock
 * {@link ObjectOutputStream} and capture log messages.
 *
 * Two serializable events are placed on the queue. The client is run
 * in a separate thread, allowed to process the events and then
 * interrupted. Afterwards we verify:
 *
 * <ul>
 *   <li>The two events were written to the stream.</li>
 *   <li>{@code flush()} was called after each write.</li>
 *   <li>{@code reset()} is *not* called because the number of events
 *       is below {@link CoreConstants#OOS_RESET_FREQUENCY}.</li>
 *   <li>The stream was closed via {@link CloseUtil#closeQuietly(Object)}.</li>
 *   <li>Informational messages about connection and disconnection were
 *       recorded.</li>
 * </ul>
 */
public class RemoteReceiverStreamClient_run_4_SBTest {

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a queue with two simple serializable events.
        // -----------------------------------------------------------------
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        queue.add("event-1");
        queue.add("event-2");

        // -----------------------------------------------------------------
        // 2. Mock the ObjectOutputStream that the client will use.
        // -----------------------------------------------------------------
        ObjectOutputStream mockOos = Mockito.mock(ObjectOutputStream.class);

        // -----------------------------------------------------------------
        // 3. Create a concrete test client that overrides the necessary
        //    hooks so we can inject the mock OOS and capture log messages.
        // -----------------------------------------------------------------
        TestClient client = new TestClient(queue, mockOos);
        client.setClientId("test-client-");

        // -----------------------------------------------------------------
        // 4. Run the client in its own thread.
        // -----------------------------------------------------------------
        Thread t = new Thread(client);
        t.start();

        // Give the client a little time to process the two events.
        Thread.sleep(200);

        // -----------------------------------------------------------------
        // 5. Interrupt the thread – this will cause the run‑loop to exit.
        // -----------------------------------------------------------------
        t.interrupt();
        t.join(1000); // wait for clean termination

        // -----------------------------------------------------------------
        // 6. Verify interactions with the mock ObjectOutputStream.
        // -----------------------------------------------------------------
        InOrder inOrder = Mockito.inOrder(mockOos);
        // two writes in order
        inOrder.verify(mockOos).writeObject("event-1");
        inOrder.verify(mockOos).writeObject("event-2");
        // a flush after each write (order not important)
        Mockito.verify(mockOos, Mockito.times(2)).flush();
        // reset must NOT be called because we only wrote two events
        Mockito.verify(mockOos, Mockito.never()).reset();
        // close must be called (CloseUtil.closeQuietly delegates to close())
        Mockito.verify(mockOos).close();

        // -----------------------------------------------------------------
        // 7. Verify that the client logged the expected informational messages.
        // -----------------------------------------------------------------
        List<String> infos = client.getInfos();
        assertThat(infos, hasSize(greaterThanOrEqualTo(2)));
        // first info: connection established
        assertThat(infos.get(0), containsString("test-client-"));
        assertThat(infos.get(0), containsString("connected"));
        // last info: connection closed
        assertThat(infos.get(infos.size() - 1), containsString("test-client-"));
        assertThat(infos.get(infos.size() - 1), containsString("connection closed"));

        // -----------------------------------------------------------------
        // 8. No error messages should have been recorded.
        // -----------------------------------------------------------------
        assertThat(client.getErrors(), is(empty()));
    }

    /**
     * A concrete subclass of {@link RemoteReceiverStreamClient} that
     * allows us to inject a mock {@link ObjectOutputStream} and capture
     * log messages.
     */
    private static class TestClient extends RemoteReceiverStreamClient {

        private final BlockingQueue<Serializable> testQueue;
        private final ObjectOutputStream testOos;
        private final List<String> infos = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        TestClient(BlockingQueue<Serializable> queue, ObjectOutputStream oos) {
            this.testQueue = queue;
            this.testOos = oos;
        }

        // -----------------------------------------------------------------
        // Hook points that the original class uses.
        // -----------------------------------------------------------------
        @Override
        protected ObjectOutputStream createObjectOutputStream() throws IOException {
            return testOos;
        }

        @Override
        protected void close() {
            // No real socket to close – nothing to do.
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        // -----------------------------------------------------------------
        // Expose the captured messages for assertions.
        // -----------------------------------------------------------------
        List<String> getInfos() {
            return infos;
        }

        List<String> getErrors() {
            return errors;
        }

        // -----------------------------------------------------------------
        // The original implementation expects a field named 'queue'.
        // We provide it via reflection because the field is package‑private
        // in the real class.  If the field is protected we could assign it
        // directly, but using reflection works for both cases.
        // -----------------------------------------------------------------
        @Override
        public void run() {
            try {
                // inject the test queue into the superclass field
                java.lang.reflect.Field qField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
                qField.setAccessible(true);
                qField.set(this, testQueue);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            super.run();
        }
    }
}

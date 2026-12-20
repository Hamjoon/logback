package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tests the {@link RemoteReceiverStreamClient#run()} method.
 */
public class RemoteReceiverStreamClient_run_4_SBDTest {

    @Test
    public void testRun() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a queue that will supply a single serializable event
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        String testEvent = "test-event";
        queue.add(testEvent);

        // a mock ObjectOutputStream that records interactions
        ObjectOutputStream mockOos = Mockito.mock(ObjectOutputStream.class);

        // a concrete client that overrides the parts we need to control
        TestClient client = new TestClient(mockOos);

        // inject the required fields (clientId and queue) via reflection
        Field clientIdField = RemoteReceiverStreamClient.class.getDeclaredField("clientId");
        clientIdField.setAccessible(true);
        clientIdField.set(client, "client-1");

        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, queue);

        // ----- act -----------------------------------------------------------
        Thread t = new Thread(client);
        t.start();

        // give the thread a moment to process the single event
        Thread.sleep(200);

        // stop the run‑loop
        t.interrupt();
        t.join(1000);

        // ----- assert --------------------------------------------------------
        // verify that the event was written and flushed
        Mockito.verify(mockOos).writeObject(testEvent);
        Mockito.verify(mockOos).flush();

        // verify that the stream was closed (CloseUtil uses closeQuietly)
        Mockito.verify(mockOos).close();

        // verify that the expected log messages were recorded
        assertThat(client.infos, Matchers.hasItem("client-1connected"));
        assertThat(client.infos, Matchers.hasItem("client-1connection closed"));
    }

    /**
     * Minimal concrete subclass that lets us control the ObjectOutputStream
     * and capture log messages.
     */
    static class TestClient extends RemoteReceiverStreamClient {
        private final ObjectOutputStream mockOos;
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        TestClient(ObjectOutputStream mockOos) throws IOException {
            // RemoteReceiverStreamClient does not have a no‑arg constructor.
            // We pass dummy values; the real clientId and socket are set later via reflection.
            super("dummy-client", (Socket) null);
            this.mockOos = mockOos;
        }

        @Override
        protected ObjectOutputStream createObjectOutputStream() throws IOException {
            return mockOos;
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        // RemoteReceiverStreamClient implements Client which declares a public close().
        // The overridden method must therefore be public.
        @Override
        public void close() {
            // no‑op – we only care about the OOS being closed via CloseUtil
        }
    }
}

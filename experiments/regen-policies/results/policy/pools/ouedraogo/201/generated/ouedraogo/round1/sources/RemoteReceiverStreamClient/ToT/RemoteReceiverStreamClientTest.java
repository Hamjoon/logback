package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClientTest {

    /**
     * A test‑friendly subclass that captures the messages sent to {@link ContextAwareBase}
     * via {@code addInfo}/{@code addError}.  All other behaviour is inherited unchanged.
     */
    private static class TestableRemoteReceiverStreamClient extends RemoteReceiverStreamClient {
        final List<String> infos = new CopyOnWriteArrayList<>();
        final List<String> errors = new CopyOnWriteArrayList<>();

        TestableRemoteReceiverStreamClient(String id, OutputStream os) {
            super(id, os);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        // expose the protected method for the test that forces an IOException
        @Override
        protected ObjectOutputStream createObjectOutputStream() throws IOException {
            return super.createObjectOutputStream();
        }
    }

    /**
     * Subclass that forces {@code createObjectOutputStream()} to throw an {@link IOException}
     * to test the error handling path inside {@code run()}.
     */
    private static class IOExceptionThrowingClient extends TestableRemoteReceiverStreamClient {
        IOExceptionThrowingClient(String id, OutputStream os) {
            super(id, os);
        }

        @Override
        protected ObjectOutputStream createObjectOutputStream() throws IOException {
            throw new IOException("forced I/O failure");
        }
    }

    /**
     * Subclass that forces {@code createObjectOutputStream()} to throw a {@link RuntimeException}
     * to test the generic runtime‑exception handling path.
     */
    private static class RuntimeExceptionThrowingClient extends TestableRemoteReceiverStreamClient {
        RuntimeExceptionThrowingClient(String id, OutputStream os) {
            super(id, os);
        }

        @Override
        protected ObjectOutputStream createObjectOutputStream() {
            throw new RuntimeException("forced runtime failure");
        }
    }

    private ByteArrayOutputStream baos;
    private TestableRemoteReceiverStreamClient client;
    private BlockingQueue<Serializable> queue;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        client = new TestableRemoteReceiverStreamClient("test", baos);
        queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);
    }

    @After
    public void tearDown() throws IOException {
        client.close();
        baos.close();
    }

    /**
     * Verify that {@code offer()} throws an {@link IllegalStateException}
     * when no queue has been supplied.
     */
    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrowsException() {
        RemoteReceiverStreamClient clientWithoutQueue = new RemoteReceiverStreamClient("noQueue", new ByteArrayOutputStream());
        clientWithoutQueue.offer("event");
    }

    /**
     * Verify that {@code offer()} forwards the call to the underlying queue
     * and returns the same boolean result.
     */
    @Test
    public void testOfferWithQueueReturnsValue() {
        BlockingQueue<Serializable> mockQueue = new LinkedBlockingQueue<>();
        client.setQueue(mockQueue);
        boolean result = client.offer("myEvent");
        assertTrue("offer should return true for a LinkedBlockingQueue", result);
        assertEquals("event should be present in the queue", "myEvent", mockQueue.peek());
    }

    /**
     * When the client is constructed with a {@code null} socket, {@code close()}
     * must be a no‑op and must not throw.
     */
    @Test
    public void testCloseWhenSocketNullDoesNothing() {
        // client was built with an OutputStream, therefore socket == null
        client.close(); // should simply return
        // No exception = success
    }

    /**
     * The main execution path: events are taken from the queue, serialized
     * to the output stream and the stream is reset after {@link CoreConstants#OOS_RESET_FREQUENCY}
     * objects.
     */
    @Test
    public void testRunWritesObjectsAndResets() throws Exception {
        final int totalEvents = CoreConstants.OOS_RESET_FREQUENCY + 2;
        ExecutorService exec = Executors.newSingleThreadExecutor();

        // start the client in its own thread
        Future<?> future = exec.submit(() -> client.run());

        // feed the required number of events
        for (int i = 0; i < totalEvents; i++) {
            queue.put("msg-" + i);
        }

        // give the client a moment to process everything
        Thread.sleep(200);

        // stop the client
        future.cancel(true); // will interrupt the thread
        exec.shutdownNow();
        exec.awaitTermination(1, TimeUnit.SECONDS);

        // deserialize what has been written
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        List<String> read = new ArrayList<>();
        for (int i = 0; i < totalEvents; i++) {
            Object obj = ois.readObject();
            assertTrue("All objects must be Strings", obj instanceof String);
            read.add((String) obj);
        }
        ois.close();

        // verify ordering & content
        for (int i = 0; i < totalEvents; i++) {
            assertEquals("msg-" + i, read.get(i));
        }

        // verify that the client logged the expected lifecycle messages
        assertTrue("Info log should contain connection message",
                client.infos.stream().anyMatch(s -> s.contains("connected")));
        assertTrue("Info log should contain connection closed message",
                client.infos.stream().anyMatch(s -> s.contains("connection closed")));
    }

    /**
     * When {@code queue.take()} throws {@link InterruptedException}, the thread
     * should restore the interrupt status and exit the loop gracefully.
     */
    @Test
    public void testRunHandlesInterruptedExceptionAndStops() throws Exception {
        // a queue that blocks forever (no elements) – the thread will be interrupted
        BlockingQueue<Serializable> emptyQueue = new LinkedBlockingQueue<>();
        client.setQueue(emptyQueue);

        Thread t = new Thread(client);
        t.start();

        // give it a moment to start and block on take()
        Thread.sleep(100);
        t.interrupt(); // cause InterruptedException inside run()
        t.join(1000); // wait for termination

        assertFalse("Thread should have terminated after interrupt", t.isAlive());

        // The client should have logged the connection closed info
        assertTrue("Info log should contain connection closed message after interrupt",
                client.infos.stream().anyMatch(s -> s.contains("connection closed")));
    }

    /**
     * Simulate an {@link IOException} during stream creation – the client must
     * log an error message via {@code addError}.
     */
    @Test
    public void testRunHandlesIOExceptionAddsError() throws Exception {
        IOExceptionThrowingClient badClient = new IOExceptionThrowingClient("bad", new ByteArrayOutputStream());
        badClient.setQueue(new LinkedBlockingQueue<>());

        Thread t = new Thread(badClient);
        t.start();
        t.join(1000); // the run method finishes quickly because of the exception

        assertTrue("Error log must contain the forced I/O failure message",
                badClient.errors.stream().anyMatch(s -> s.contains("forced I/O failure")));
        // also ensure the info about connection closed is still present
        assertTrue("Info log should contain connection closed message",
                badClient.infos.stream().anyMatch(s -> s.contains("connection closed")));
    }

    /**
     * Simulate a generic {@link RuntimeException} during stream creation – the client
     * must log an error message via {@code addError}.
     */
    @Test
    public void testRunHandlesRuntimeExceptionAddsError() throws Exception {
        RuntimeExceptionThrowingClient badClient = new RuntimeExceptionThrowingClient("badRuntime", new ByteArrayOutputStream());
        badClient.setQueue(new LinkedBlockingQueue<>());

        Thread t = new Thread(badClient);
        t.start();
        t.join(1000);

        assertTrue("Error log must contain the forced runtime failure message",
                badClient.errors.stream().anyMatch(s -> s.contains("forced runtime failure")));
        assertTrue("Info log should contain connection closed message",
                badClient.infos.stream().anyMatch(s -> s.contains("connection closed")));
    }
}

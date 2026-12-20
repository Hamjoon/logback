package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RemoteReceiverStreamClient}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public constructors.</li>
 *   <li>setQueue / offer contract, including the IllegalStateException when no queue is set.</li>
 *   <li>close() behaviour with and without an underlying socket.</li>
 *   <li>run() normal operation – object serialization, stream reset and graceful termination.</li>
 *   <li>run() error handling – IOException during write.</li>
 * </ul>
 *
 * <p>To capture the messages that the client writes via {@code addInfo}/{@code addError},
 * a small test‑specific subclass overrides those methods and stores the messages in a list.
 */
public class RemoteReceiverStreamClientTest {

    /** Helper subclass that records info / error messages instead of delegating to the real logger. */
    private static class TestableRemoteReceiverStreamClient extends RemoteReceiverStreamClient {
        private final List<String> infos = new CopyOnWriteArrayList<>();
        private final List<String> errors = new CopyOnWriteArrayList<>();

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

        List<String> getInfos() {
            return infos;
        }

        List<String> getErrors() {
            return errors;
        }
    }

    /** A simple {@link OutputStream} that throws an {@link IOException} after a configurable number of writes. */
    private static class FlakyOutputStream extends OutputStream {
        private final OutputStream delegate;
        private final int failAfter;
        private int writeCount = 0;

        FlakyOutputStream(OutputStream delegate, int failAfter) {
            this.delegate = delegate;
            this.failAfter = failAfter;
        }

        @Override
        public void write(int b) throws IOException {
            if (writeCount++ >= failAfter) {
                throw new IOException("simulated write failure");
            }
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (writeCount++ >= failAfter) {
                throw new IOException("simulated write failure");
            }
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }
    }

    private ExecutorService executor;

    @Before
    public void setUp() {
        executor = Executors.newSingleThreadExecutor();
    }

    @After
    public void tearDown() {
        executor.shutdownNow();
    }

    /**
     * 1. Verify that the public socket‑based constructor can be called without throwing
     *    (the socket itself is not used in the tests that follow).
     */
    @Test
    public void testPublicSocketConstructor() throws Exception {
        ServerSocket serverSocket = new ServerSocket(0); // any free port
        Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort());
        try {
            RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("A", clientSocket);
            assertNotNull(client);
        } finally {
            clientSocket.close();
            serverSocket.close();
        }
    }

    /**
     * 2. Verify that the package‑private OutputStream constructor works and does not
     *    require a real socket.
     */
    @Test
    public void testOutputStreamConstructor() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("B", baos);
        assertNotNull(client);
    }

    /**
     * 3. setQueue() followed by a successful offer().
     */
    @Test
    public void testSetQueueAndOfferSuccess() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("C", new ByteArrayOutputStream());
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        assertTrue(client.offer("test-event"));
        assertEquals("test-event", q.peek());
    }

    /**
     * 4. Calling {@code offer(..)} without a queue must raise {@link IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("D", new ByteArrayOutputStream());
        // No queue set
        client.offer("should-fail");
    }

    /**
     * 5. close() on a client that was built with the OutputStream constructor
     *    (i.e. {@code socket == null}) must be a no‑op and must not throw.
     */
    @Test
    public void testCloseWhenSocketIsNull() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("E", new ByteArrayOutputStream());
        // Should simply return without exception
        client.close();
    }

    /**
     * 6. Normal execution of {@code run()}:
     *    <ul>
     *      <li>client receives an event from the queue, writes it to the underlying stream,</li>
     *      <li>flushes, and finally terminates when the thread is interrupted.</li>
     *    </ul>
     *    After termination we check that the serialized form of the event is present in the
     *    underlying {@link ByteArrayOutputStream}.
     */
    @Test
    public void testRunWritesObjectAndTerminatesGracefully() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestableRemoteReceiverStreamClient client = new TestableRemoteReceiverStreamClient("F", baos);
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);

        Future<?> future = executor.submit(client); // runs in background

        // give the thread a moment to start and register the "connected" info message
        Thread.sleep(50);
        assertTrue(client.getInfos().stream().anyMatch(s -> s.contains("connected")));

        // put a single event and then interrupt the thread
        q.offer("payload");
        Thread.sleep(50); // let the client take the event
        future.cancel(true); // interrupts the thread

        // wait for termination
        future.get(2, TimeUnit.SECONDS);

        // verify that something was written (ObjectOutputStream writes a header + object)
        assertTrue("No bytes written to the output stream", baos.size() > 0);

        // deserialize to ensure the object is exactly what we sent
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            // first read the stream header (already consumed by constructor)
            Object obj = ois.readObject();
            assertEquals("payload", obj);
        }

        // verify that the client logged the closing message
        assertTrue(client.getInfos().stream().anyMatch(s -> s.contains("connection closed")));
    }

    /**
     * 7. Error handling – simulate an {@link IOException} during writeObject().
     *    The client should catch the exception and invoke {@code addError(...)}.
     */
    @Test
    public void testRunHandlesIOExceptionDuringWrite() throws Exception {
        // The FlakyOutputStream will throw after the first write (the stream header)
        ByteArrayOutputStream realBaos = new ByteArrayOutputStream();
        FlakyOutputStream flaky = new FlakyOutputStream(realBaos, 1);
        TestableRemoteReceiverStreamClient client = new TestableRemoteReceiverStreamClient("G", flaky);
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);

        Future<?> future = executor.submit(client);
        Thread.sleep(50); // let the client start

        // Put an event – the write will trigger the simulated IOException
        q.offer("will-fail");
        Thread.sleep(100); // give time for the exception handling

        // Cancel the thread to finish the test cleanly
        future.cancel(true);
        try {
            future.get(2, TimeUnit.SECONDS);
        } catch (CancellationException | ExecutionException ignored) {
            // expected because we cancelled the thread
        }

        // The client should have recorded an error message containing the simulated exception text
        assertTrue("Expected an error message about IOException",
                client.getErrors().stream().anyMatch(msg -> msg.contains("simulated write failure")));
    }
}

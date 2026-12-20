package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Unit tests for {@link RemoteReceiverStreamClient}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal behaviour of {@code setQueue}, {@code offer}, {@code close} and {@code run}</li>
 *   <li>Edge‑cases such as calling {@code offer} before a queue is set,
 *       handling of a {@code null} socket and proper thread interruption.</li>
 * </ul>
 *
 * No external mocking frameworks are used – real objects are created
 * (e.g. {@link java.net.Socket}, {@link java.io.ByteArrayOutputStream},
 * {@link java.util.concurrent.LinkedBlockingQueue}) as permitted by the
 * assignment constraints.
 */
public class RemoteReceiverStreamClientTest {

    private static final String CLIENT_ID = "test";

    // ---------------------------------------------------------------------
    // 1.  Public method signatures (extracted from the class)
    // ---------------------------------------------------------------------
    // public RemoteReceiverStreamClient(String id, Socket socket)
    // RemoteReceiverStreamClient(String id, OutputStream outputStream)   // package‑private
    // public void setQueue(BlockingQueue<Serializable> queue)
    // public boolean offer(Serializable event)
    // public void close()
    // public void run()
    // ---------------------------------------------------------------------

    private BlockingQueue<Serializable> queue;
    private RemoteReceiverStreamClient client;

    @Before
    public void setUp() {
        queue = new LinkedBlockingQueue<>();
    }

    // ---------------------------------------------------------------------
    // Basic functionality tests
    // ---------------------------------------------------------------------

    @Test
    public void testSetQueueAndOfferSuccess() {
        client = new RemoteReceiverStreamClient(CLIENT_ID, new ByteArrayOutputStream());
        client.setQueue(queue);

        String payload = "hello";
        boolean offered = client.offer(payload);
        assertTrue("offer should return true when the underlying queue accepts the element", offered);
        assertEquals("queue should contain the offered element", payload, queue.peek());
    }

    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        client = new RemoteReceiverStreamClient(CLIENT_ID, new ByteArrayOutputStream());
        // deliberately not calling setQueue(...)
        client.offer("boom");
    }

    @Test
    public void testCloseWithNullSocketDoesNothing() throws IOException {
        // Use the constructor that receives an OutputStream → socket field is null
        client = new RemoteReceiverStreamClient(CLIENT_ID, new ByteArrayOutputStream());
        // No exception should be thrown
        client.close();
    }

    @Test
    public void testCloseWithRealSocketClosesIt() throws IOException {
        // Create a server socket and connect a client socket to it.
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();

        Socket socket = new Socket("localhost", port);
        // Accept the connection so the server side is not left hanging.
        serverSocket.accept();

        client = new RemoteReceiverStreamClient(CLIENT_ID, socket);
        client.close();   // should close the socket quietly

        assertTrue("socket should be closed after client.close()", socket.isClosed());

        serverSocket.close();
    }

    @Test
    public void testRunWritesObjectsToOutputStream() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        client = new RemoteReceiverStreamClient(CLIENT_ID, baos);
        client.setQueue(queue);

        // Prepare two distinct serializable payloads
        String first = "firstEvent";
        String second = "secondEvent";
        queue.put(first);
        queue.put(second);

        Thread t = new Thread(client);
        t.start();

        // Give the thread a little time to process the two events
        TimeUnit.MILLISECONDS.sleep(200);

        // Interrupt the thread – the run() method catches InterruptedException
        // and then terminates the loop.
        t.interrupt();
        t.join(1000); // wait for termination

        // Verify that the two objects were written in order.
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object readFirst = ois.readObject();
        Object readSecond = ois.readObject();

        assertEquals("first object written should match", first, readFirst);
        assertEquals("second object written should match", second, readSecond);
        ois.close();
    }

    @Test
    public void testRunHandlesInterruptedDuringQueueTake() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        client = new RemoteReceiverStreamClient(CLIENT_ID, baos);
        client.setQueue(queue); // queue is empty – take() will block

        Thread t = new Thread(client);
        t.start();

        // Give the thread a moment to enter the blocking take()
        TimeUnit.MILLISECONDS.sleep(100);

        // Interrupt the thread while it is blocked on queue.take()
        t.interrupt();
        t.join(1000); // should finish quickly

        // No objects should have been written because the queue was empty
        assertEquals("no data should have been written when interrupted before any event",
                     0, baos.size());
    }

    // ---------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // ---------------------------------------------------------------------

    @Test
    public void testRunCatchesIOExceptionWhenSocketIsClosedPrematurely() throws Exception {
        // Create a real socket pair, then close the socket before the client runs.
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();

        Socket socket = new Socket("localhost", port);
        // Accept the connection on the server side and immediately close it.
        Socket serverSide = serverSocket.accept();
        serverSide.close();   // will cause a SocketException on write

        client = new RemoteReceiverStreamClient(CLIENT_ID, socket);
        client.setQueue(queue);
        queue.put("event");

        Thread t = new Thread(client);
        t.start();

        // Allow some time for the client to attempt the write and hit the IOException.
        TimeUnit.MILLISECONDS.sleep(200);

        // Interrupt to make sure the thread exits if it hasn't already.
        t.interrupt();
        t.join(1000);

        // The client should have closed the socket quietly.
        assertTrue("socket should be closed after IOException handling", socket.isClosed());

        serverSocket.close();
    }

    @Test
    public void testOfferNullEventPropagatesQueueBehavior() {
        client = new RemoteReceiverStreamClient(CLIENT_ID, new ByteArrayOutputStream());
        client.setQueue(queue);

        try {
            client.offer(null);
            fail("Offering a null element to a LinkedBlockingQueue should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected – the client simply forwards to queue.offer(...)
        }
    }
}

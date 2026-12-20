package ch.qos.logback.core.net.server;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link RemoteReceiverStreamClient}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction and basic behaviour</li>
 *   <li>Normal operation (offer, run, close)</li>
 *   <li>Edge cases and exceptional paths (no queue, socket handling, thread interruption)</li>
 * </ul>
 *
 * The test class lives in the same package as {@link RemoteReceiverStreamClient}
 * so that the package‑private constructor can be used.
 */
public class RemoteReceiverStreamClientTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  setQueue()  &  offer() – normal path                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetQueueAndOfferSucceeds() {
        // use the package‑private constructor that accepts an OutputStream
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("A",
                new ByteArrayOutputStream());

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        // the queue is empty initially
        assertThat(queue, hasSize(0));

        // offer should delegate to the queue and return true
        assertTrue(client.offer("test-event"));
        assertThat(queue, hasSize(1));
        assertEquals("test-event", queue.peek());
    }

    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("B",
                new ByteArrayOutputStream());

        // No call to setQueue – queue is still null.
        client.offer("should-fail");
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  close() – socket == null                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCloseWhenSocketIsNullDoesNothing() {
        // The constructor that receives an OutputStream sets socket to null.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("C",
                new ByteArrayOutputStream());

        // Should simply return without throwing.
        client.close();
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  close() – real socket                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCloseClosesUnderlyingSocket() throws IOException, InterruptedException {
        // Create a server socket listening on an arbitrary free port.
        try (ServerSocket server = new ServerSocket(0)) {
            // Connect a client socket to the server.
            Socket clientSocket = new Socket("localhost", server.getLocalPort());

            // Ensure the socket is open before calling close().
            assertFalse(clientSocket.isClosed());

            RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("D", clientSocket);
            client.close();

            // The client socket should now be closed.
            assertTrue(clientSocket.isClosed());

            // Accept the server side connection to avoid resource leak.
            // (The server side is not used in the test.)
            server.accept().close();
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  run() – normal operation (writes a serializable object)           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRunWritesSerializableObject() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("E", baos);

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // Give the thread a moment to initialise the ObjectOutputStream.
        Thread.sleep(50);

        // Submit a single event.
        String event = "hello-world";
        queue.offer(event);

        // Allow the client a short time to process the event.
        Thread.sleep(200);

        // Stop the client thread.
        t.interrupt();
        t.join(1000);
        assertFalse(t.isAlive());

        // Verify that the event was actually written to the output stream.
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        Object read = ois.readObject();
        assertEquals(event, read);
    }

    /* ---------------------------------------------------------------------- */
    /*  5.  run() – thread interruption while waiting on queue.take()          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRunInterruptsWhileWaitingOnQueue() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("F", baos);

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // Give the thread time to enter the blocking queue.take()
        Thread.sleep(50);
        // Interrupt the thread – it should exit cleanly.
        t.interrupt();
        t.join(1000);
        assertFalse("Thread should have terminated after interrupt", t.isAlive());

        // No data should have been written because no event was offered.
        assertEquals(0, baos.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  6.  createObjectOutputStream – ensures correct stream creation          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateObjectOutputStreamUsesProvidedOutputStream() throws Exception {
        // Use the package‑private constructor that receives an OutputStream.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("G", baos);

        // Use reflection to invoke the private method.
        java.lang.reflect.Method m = RemoteReceiverStreamClient.class
                .getDeclaredMethod("createObjectOutputStream");
        m.setAccessible(true);
        Object oos = m.invoke(client);
        assertNotNull(oos);
        assertTrue(oos instanceof java.io.ObjectOutputStream);
    }

    /* ---------------------------------------------------------------------- */
    /*  7.  run() – handling of IOException (stream that throws)              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRunHandlesIOExceptionFromOutputStream() throws Exception {
        // OutputStream that throws IOException on any write.
        OutputStream failingOs = new OutputStream() {
            @Override public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }
        };

        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("H", failingOs);
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);
        queue.offer("event");

        Thread t = new Thread(client);
        t.start();

        // Give the client time to attempt the write and hit the IOException.
        Thread.sleep(200);

        // The client should stop after handling the exception.
        t.interrupt();
        t.join(1000);
        assertFalse(t.isAlive());
        // No assertions on logging – the test simply ensures no uncaught exception.
    }
}

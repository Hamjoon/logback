package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClientTest {

    /* --------------------------------------------------------------------- */
    /*  1.  List of public methods (extracted from RemoteReceiverStreamClient) */
    /* --------------------------------------------------------------------- */
    // public void setQueue(BlockingQueue<Serializable> queue)
    // public boolean offer(Serializable event)
    // public void close()
    // public void run()
    // (constructors are not public, they are package‑private – they are used
    //  in the tests via the same package.)

    /* --------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetQueueAssignsQueue() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("A", new ByteArrayOutputStream());
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        // there is no getter, but we can verify that offer works after setQueue
        assertTrue(client.offer("test"));
    }

    @Test
    public void testOfferSuccess() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("B", new ByteArrayOutputStream());
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        assertTrue(client.offer("event"));
        assertEquals("event", q.peek());
    }

    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("C", new ByteArrayOutputStream());
        // No queue is set – should throw IllegalStateException
        client.offer("boom");
    }

    @Test
    public void testCloseWithNullSocketDoesNothing() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("D", new ByteArrayOutputStream());
        // Should simply return without throwing any exception
        client.close();
    }

    @Test
    public void testCloseWithRealSocketClosesIt() throws Exception {
        // Create a server socket and accept a client connection so we have a real Socket.
        ServerSocket server = new ServerSocket(0); // 0 → any free port
        int port = server.getLocalPort();

        Socket clientSocket = new Socket("localhost", port);
        Socket serverSide = server.accept(); // blocks until client connects

        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("E", clientSocket);
        client.close();

        // The client socket supplied to the client must be closed now.
        assertTrue("Socket should be closed after close()", clientSocket.isClosed());

        // Clean up the other side
        serverSide.close();
        server.close();
    }

    @Test
    public void testRunWritesObjectsToOutputStream() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("F", baos);

        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);

        Thread t = new Thread(client);
        t.start();

        // put two serializable objects
        q.put("first");
        q.put("second");

        // give the client a little time to process
        Thread.sleep(200);

        // interrupt to stop the loop and wait for termination
        t.interrupt();
        t.join(1000);
        assertFalse("Thread should have terminated", t.isAlive());

        // now read back the objects from the byte array
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object obj1 = ois.readObject();
            Object obj2 = ois.readObject();
            assertEquals("first", obj1);
            assertEquals("second", obj2);
        }
    }

    @Test
    public void testRunHandlesInterruptedExceptionGracefully() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("G", baos);

        // Queue is empty – the thread will block on take()
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);

        Thread t = new Thread(client);
        t.start();

        // Give the thread a moment to enter the blocking take()
        Thread.sleep(100);

        // Interrupt the thread while it is waiting on queue.take()
        t.interrupt();
        t.join(1000);
        assertFalse("Thread should terminate after interrupt", t.isAlive());

        // No data should have been written
        assertEquals(0, baos.size());
    }

    @Test
    public void testRunHandlesIOExceptionWithoutPropagating() throws Exception {
        // An OutputStream that throws IOException on any write
        OutputStream badStream = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }
        };

        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("H", badStream);
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        q.add("payload");

        Thread t = new Thread(client);
        t.start();

        // Wait a short time – the run method should catch the IOException and exit
        t.join(1000);
        assertFalse("Thread should have terminated after IOException", t.isAlive());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Edge‑case & exception handling tests                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testOfferNullEventIsAcceptedByQueue() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("I", new ByteArrayOutputStream());
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        // Queue implementations accept null (LinkedBlockingQueue does not), so we test the contract:
        // LinkedBlockingQueue throws NullPointerException – we verify that the client propagates it.
        try {
            client.offer(null);
            fail("Expected NullPointerException from the underlying queue");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testRunWithSocketConstructorClosesSocketOnExit() throws Exception {
        // Build a pair of connected sockets (client side given to RemoteReceiverStreamClient)
        ServerSocket server = new ServerSocket(0);
        int port = server.getLocalPort();

        Socket clientSide = new Socket("localhost", port);
        Socket serverSide = server.accept();

        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("J", clientSide);
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);

        Thread t = new Thread(client);
        t.start();

        // Offer a single event then interrupt
        q.put("event");
        Thread.sleep(200);
        t.interrupt();
        t.join(1000);
        assertFalse(t.isAlive());

        // The socket supplied to the client must be closed by the finally block
        assertTrue("Socket should be closed after run()", clientSide.isClosed());

        // Clean up server side
        serverSide.close();
        server.close();
    }
}

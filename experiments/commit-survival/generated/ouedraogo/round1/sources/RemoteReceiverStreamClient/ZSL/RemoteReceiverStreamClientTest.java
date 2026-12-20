package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClientTest {

    /**
     * Verify that {@code offer} throws an {@link IllegalStateException}
     * when no queue has been set.
     */
    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("1",
                new ByteArrayOutputStream());
        client.offer("test-event");
    }

    /**
     * Verify that {@code offer} delegates to the underlying queue and
     * returns the same boolean result.
     */
    @Test
    public void testOfferDelegatesToQueue() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("2",
                new ByteArrayOutputStream());

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        String event = "my-event";
        boolean result = client.offer(event);

        assertTrue("offer should return true for a LinkedBlockingQueue", result);
        assertEquals("event should be present in the queue", event, queue.peek());
    }

    /**
     * When the client is constructed with an {@code OutputStream} (no socket),
     * {@code close()} must be a no‑op and must not throw any exception.
     */
    @Test
    public void testCloseWithNullSocketDoesNothing() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("3",
                new ByteArrayOutputStream());

        // No exception should be thrown
        client.close();
    }

    /**
     * When the client is constructed with a real {@link Socket}, {@code close()}
     * must close the socket.
     */
    @Test
    public void testCloseClosesSocket() throws IOException {
        // Create a server socket that accepts a connection from the client socket.
        ServerSocket serverSocket = new ServerSocket(0); // 0 = any free port
        int port = serverSocket.getLocalPort();

        Socket clientSocket = new Socket("localhost", port);
        // Accept the connection so the server side does not block.
        Socket serverSide = serverSocket.accept();

        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("4", clientSocket);
        client.close();

        assertTrue("client socket should be closed after close()", clientSocket.isClosed());

        // Clean up the server side socket and server socket.
        serverSide.close();
        serverSocket.close();
    }

    /**
     * Verify that {@code run()} writes the supplied serializable objects to the
     * provided {@code OutputStream} and that it performs an {@code ObjectOutputStream.reset()}
     * after {@link CoreConstants#OOS_RESET_FREQUENCY} objects.
     */
    @Test
    public void testRunWritesObjectsAndResets() throws Exception {
        // Use a ByteArrayOutputStream so we can inspect the raw bytes later.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("5", baos);

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread clientThread = new Thread(client, "RemoteReceiverStreamClient-Thread");
        clientThread.start();

        // Submit more than OOS_RESET_FREQUENCY objects so that a reset must happen.
        int frequency = CoreConstants.OOS_RESET_FREQUENCY;
        int totalObjects = frequency + 2; // guarantee at least one reset
        for (int i = 0; i < totalObjects; i++) {
            queue.offer(i); // Integer implements Serializable
        }

        // Give the client a little time to process the objects.
        Thread.sleep(200);

        // Interrupt the thread so the loop terminates gracefully.
        clientThread.interrupt();
        clientThread.join(1000); // wait for termination

        // The stream must contain at least the number of objects we offered.
        byte[] data = baos.toByteArray();
        assertTrue("output stream should contain data", data.length > 0);

        // Verify that the objects can be deserialized in order.
        ObjectInputStream ois = new ObjectInputStream(new java.io.ByteArrayInputStream(data));
        for (int i = 0; i < totalObjects; i++) {
            Object obj = ois.readObject();
            assertEquals("deserialized object order must match", i, obj);
        }

        // After the objects, there may be a TC_RESET token (0x79) that signals a reset.
        // Count the occurrences of the reset marker.
        int resetMarker = 0x79; // TC_RESET
        int resetCount = 0;
        for (byte b : data) {
            if ((b & 0xFF) == resetMarker) {
                resetCount++;
            }
        }

        // At least one reset should have been written because we exceeded the frequency.
        assertTrue("at least one reset marker should be present", resetCount >= 1);
    }

    /**
     * Verify that the client exits cleanly when the thread is interrupted while
     * waiting on {@code queue.take()}.
     */
    @Test
    public void testRunHandlesInterruptedWhileWaiting() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("6", baos);

        // Use a queue that starts empty – the client will block on take().
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client, "InterruptTestThread");
        t.start();

        // Allow the client to reach the blocking take().
        Thread.sleep(100);

        // Interrupt the thread; the client should catch the InterruptedException,
        // set the interrupt flag and then exit the while‑loop.
        t.interrupt();
        t.join(1000);

        // After interruption the thread must be terminated.
        assertFalse("thread should have terminated after interruption", t.isAlive());
    }
}

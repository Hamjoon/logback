package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClientTest {

    // ------------------------------------------------------------------------
    // Helper classes
    // ------------------------------------------------------------------------

    /** Simple OutputStream that records written bytes and whether it was closed. */
    private static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            baos.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            baos.write(b, off, len);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        byte[] toByteArray() {
            return baos.toByteArray();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /** OutputStream that throws IOException on any write operation. */
    private static class FailingOutputStream extends OutputStream {
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /** Minimal Socket subclass that records when close() is invoked. */
    private static class TestSocket extends Socket {
        private boolean closed = false;

        @Override
        public void close() throws IOException {
            closed = true;
            // do NOT call super.close() – the socket is never connected.
        }

        @Override
        public OutputStream getOutputStream() throws IOException {
            // Return a dummy stream; it will never be used in the tests that
            // exercise only the close() behaviour.
            return new ByteArrayOutputStream();
        }

        boolean isClosed() {
            return closed;
        }
    }

    // ------------------------------------------------------------------------
    // Tests for queue handling (offer / setQueue)
    // ------------------------------------------------------------------------

    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        RemoteReceiverStreamClient client =
                new RemoteReceiverStreamClient("id", new ByteArrayOutputStream());
        // No queue has been set – should throw IllegalStateException
        client.offer("event");
    }

    @Test
    public void testOfferDelegatesToQueue() {
        RemoteReceiverStreamClient client =
                new RemoteReceiverStreamClient("id", new ByteArrayOutputStream());

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        assertTrue(client.offer("first"));
        assertTrue(client.offer("second"));

        assertEquals(2, queue.size());
        assertEquals("first", queue.poll());
        assertEquals("second", queue.poll());
    }

    // ------------------------------------------------------------------------
    // Tests for close() behaviour
    // ------------------------------------------------------------------------

    @Test
    public void testCloseWithNullSocketDoesNothing() {
        RemoteReceiverStreamClient client =
                new RemoteReceiverStreamClient("null-socket", (Socket) null);
        // Should not throw any exception
        client.close();
    }

    @Test
    public void testCloseWithRealSocketClosesIt() throws IOException {
        TestSocket testSocket = new TestSocket();
        RemoteReceiverStreamClient client =
                new RemoteReceiverStreamClient("socket", testSocket);

        client.close();

        assertTrue("Socket should have been closed", testSocket.isClosed());
    }

    // ------------------------------------------------------------------------
    // Tests for run() – normal operation (objects are written, resources are closed)
    // ------------------------------------------------------------------------

    @Test
    public void testRunWritesEventsAndClosesResources() throws Exception {
        RecordingOutputStream recordingOut = new RecordingOutputStream();
        RemoteReceiverStreamClient client =
                new RemoteReceiverStreamClient("run-test", recordingOut);

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // Place two distinct serializable objects into the queue
        queue.put("first-message");
        queue.put(12345); // an Integer is also Serializable

        // Give the client a little time to process the items
        Thread.sleep(200);

        // Interrupt the thread so it can exit its processing loop
        t.interrupt();
        t.join(2000); // wait for clean termination

        // --------------------------------------------------------------------
        // Verify that the two objects were indeed written to the stream
        // --------------------------------------------------------------------
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(recordingOut.toByteArray()))) {
            Object obj1 = ois.readObject();
            Object obj2 = ois.readObject();

            assertEquals("first-message", obj1);
            assertEquals(12345, obj2);
            // No further objects should be present
            assertTrue("No more objects expected", ois.available() == 0);
        }

        // --------------------------------------------------------------------
        // Verify that the underlying OutputStream has been closed by the client
        // --------------------------------------------------------------------
        assertTrue("OutputStream should have been closed by client", recordingOut.isClosed());
    }

    // ------------------------------------------------------------------------
    // Tests for run() – handling of IOException during write
    // ------------------------------------------------------------------------

    @Test
    public void testRunHandlesIOExceptionDuringWrite() throws Exception {
        FailingOutputStream failingOut = new FailingOutputStream();
        RemoteReceiverStreamClient client =
                new RemoteReceiverStreamClient("io-failure-test", failingOut);

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // Enqueue a single object – the write will fail with IOException
        queue.put("will-fail");

        // Allow a short moment for the client to attempt the write
        Thread.sleep(200);

        // Interrupt and wait for termination
        t.interrupt();
        t.join(2000);

        // The client must have attempted to close the stream even though the write failed
        assertTrue("OutputStream should have been closed even after IOException",
                failingOut.isClosed());
    }

    // ------------------------------------------------------------------------
    // Test that OOS_RESET_FREQUENCY logic does not break normal operation
    // (We simply send enough events to cross the reset threshold)
    // ------------------------------------------------------------------------

    @Test
    public void testRunResetsObjectOutputStreamPeriodically() throws Exception {
        int resetFreq = CoreConstants.OOS_RESET_FREQUENCY;

        // If the constant is somehow zero (should never be), skip this test
        if (resetFreq <= 0) {
            return;
        }

        RecordingOutputStream recordingOut = new RecordingOutputStream();
        RemoteReceiverStreamClient client =
                new RemoteReceiverStreamClient("reset-test", recordingOut);

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // Enqueue (resetFreq + 2) distinct objects so that at least one reset occurs
        for (int i = 0; i < resetFreq + 2; i++) {
            queue.put("msg-" + i);
        }

        // Give the client time to process everything
        Thread.sleep(500);

        // Stop the client
        t.interrupt();
        t.join(2000);

        // Verify that all objects were written (exact count)
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(recordingOut.toByteArray()))) {
            for (int i = 0; i < resetFreq + 2; i++) {
                Object obj = ois.readObject();
                assertEquals("msg-" + i, obj);
            }
            // No extra objects
            assertTrue("No extra objects expected", ois.available() == 0);
        }

        // The stream must have been closed
        assertTrue(recordingOut.isClosed());
    }
}

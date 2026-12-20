package ch.qos.logback.core.net.server;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.Socket;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link RemoteReceiverStreamClient}.
 *
 * The tests cover:
 * <ul>
 *   <li>public constructors</li>
 *   <li>setQueue / offer behaviour (including edge cases)</li>
 *   <li>close() handling for both {@code null} and real {@link Socket}</li>
 *   <li>run() normal processing, interruption and exceptional I/O paths</li>
 * </ul>
 */
public class RemoteReceiverStreamClientTest {

    /* -------------------------------------------------------------
     * Helper types
     * ------------------------------------------------------------- */

    /** A {@link Socket} that records whether {@code close()} was invoked. */
    private static class TestSocket extends Socket {
        volatile boolean closed = false;

        @Override
        public synchronized void close() throws IOException {
            closed = true;
            super.close(); // safe – the socket is never really connected
        }
    }

    /** An {@link OutputStream} that throws {@link IOException} on any write. */
    private static class FailingOutputStream extends OutputStream {
        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced failure");
        }
    }

    /* -------------------------------------------------------------
     * 1. Constructor & basic fields (public ctor only)
     * ------------------------------------------------------------- */
    @Test
    public void publicConstructorCreatesInstance() throws Exception {
        Socket socket = new Socket(); // not connected – ok for test
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("X", socket);
        // No public accessor for clientId, but we can verify that the socket
        // reference is stored (indirectly via close()).
        client.close(); // should not throw
        assertTrue("socket should still be usable after close()", socket.isClosed() == false);
    }

    /* -------------------------------------------------------------
     * 2. setQueue / offer
     * ------------------------------------------------------------- */
    @Test
    public void offerDelegatesToQueueSuccessfully() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("id",
                new ByteArrayOutputStream());
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        assertTrue("offer should return true when queue accepts element", client.offer("msg"));
        assertEquals(1, q.size());
    }

    @Test(expected = IllegalStateException.class)
    public void offerWithoutQueueThrows() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("id",
                new ByteArrayOutputStream());
        client.offer("anything"); // should throw IllegalStateException
    }

    @Test
    public void offerWhenQueueIsFullReturnsFalse() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("id",
                new ByteArrayOutputStream());
        // capacity 1, already contains one element
        BlockingQueue<Serializable> q = new ArrayBlockingQueue<>(1);
        q.offer("first");
        client.setQueue(q);
        assertFalse("offer should return false when underlying queue is full",
                client.offer("second"));
    }

    @Test(expected = NullPointerException.class)
    public void offerNullEventPropagatesQueueNPE() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("id",
                new ByteArrayOutputStream());
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        client.offer(null); // LinkedBlockingQueue throws NPE
    }

    /* -------------------------------------------------------------
     * 3. close()
     * ------------------------------------------------------------- */
    @Test
    public void closeWithNullSocketDoesNothing() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("id",
                new ByteArrayOutputStream()); // uses the package‑private ctor
        // No exception should be thrown
        client.close();
    }

    @Test
    public void closeWithRealSocketClosesIt() throws Exception {
        TestSocket testSocket = new TestSocket();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("id", testSocket);
        client.close();
        assertTrue("Socket close() must have been invoked", testSocket.closed);
    }

    /* -------------------------------------------------------------
     * 4. run() – normal processing
     * ------------------------------------------------------------- */
    @Test
    public void runWritesSerializableEventsToOutputStream() throws Exception {
        // Prepare a stream that will capture the objects
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("runTest", baos);

        // Queue with a few events
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        q.offer("event1");
        q.offer(12345);
        q.offer(new TestPojo("payload"));
        client.setQueue(q);

        // Run client in its own thread
        Thread t = new Thread(client);
        t.start();

        // Give the thread a chance to process everything
        Thread.sleep(200);
        // Interrupt to stop the run‑loop
        t.interrupt();
        t.join(1000);

        // Verify the data written to the stream
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        assertEquals("event1", ois.readObject());
        assertEquals(12345, ois.readObject());
        assertEquals(new TestPojo("payload"), ois.readObject());
        ois.close();
    }

    /** Simple POJO used for serialization testing. */
    private static class TestPojo implements Serializable {
        private static final long serialVersionUID = 1L;
        final String data;

        TestPojo(String data) {
            this.data = data;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof TestPojo) && ((TestPojo) o).data.equals(this.data);
        }

        @Override
        public int hashCode() {
            return data.hashCode();
        }
    }

    /* -------------------------------------------------------------
     * 5. run() – interruption handling
     * ------------------------------------------------------------- */
    @Test
    public void runHandlesInterruptedExceptionAndTerminates() throws Exception {
        // Queue that blocks on take()
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("interrupt",
                new ByteArrayOutputStream());
        client.setQueue(q);

        Thread t = new Thread(client);
        t.start();

        // Give the thread time to block on queue.take()
        Thread.sleep(100);
        // Interrupt the thread – the run loop should notice and exit
        t.interrupt();
        t.join(1000);
        assertFalse("Thread should have terminated after interrupt", t.isAlive());
    }

    /* -------------------------------------------------------------
     * 6. run() – IOException handling (stream failure)
     * ------------------------------------------------------------- */
    @Test
    public void runHandlesIOExceptionFromOutputStreamGracefully() throws Exception {
        // OutputStream that always throws IOException
        FailingOutputStream failingOut = new FailingOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("ioFail", failingOut);
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        q.offer("willFail");
        client.setQueue(q);

        Thread t = new Thread(client);
        t.start();

        // Allow some time for the client to attempt the write
        Thread.sleep(200);
        // Interrupt to make sure the thread can finish
        t.interrupt();
        t.join(1000);
        assertFalse("Thread must terminate even after IOException", t.isAlive());
        // No exception should escape the run() method – test passes if we reach here
    }
}

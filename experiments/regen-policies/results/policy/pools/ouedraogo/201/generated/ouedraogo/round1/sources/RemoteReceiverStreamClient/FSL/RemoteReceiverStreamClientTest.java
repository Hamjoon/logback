package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClientTest {

    /**
     * Helper method to create a client that writes to a {@link ByteArrayOutputStream}.
     */
    private RemoteReceiverStreamClient createClient(ByteArrayOutputStream baos) {
        // use the package‑private constructor (test is in the same package)
        return new RemoteReceiverStreamClient("test", baos);
    }

    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        RemoteReceiverStreamClient client = createClient(new ByteArrayOutputStream());
        client.offer("any");
    }

    @Test
    public void testOfferDelegatesToQueue() {
        RemoteReceiverStreamClient client = createClient(new ByteArrayOutputStream());
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        // the queue is initially empty, offer should return true
        assertTrue(client.offer("hello"));
        assertEquals("hello", queue.peek());

        // put a limited capacity queue to test false case
        BlockingQueue<Serializable> bounded = new ArrayBlockingQueue<>(1);
        client.setQueue(bounded);
        assertTrue(client.offer("first"));
        // second offer should fail because the queue is full
        assertFalse(client.offer("second"));
    }

    @Test
    public void testCloseWhenSocketIsNullDoesNothing() {
        RemoteReceiverStreamClient client = createClient(new ByteArrayOutputStream());
        // should not throw any exception
        client.close();
    }

    @Test
    public void testCloseClosesRealSocket() throws IOException {
        // create a pair of connected sockets
        ServerSocket server = new ServerSocket(0);
        int port = server.getLocalPort();

        Socket clientSide = new Socket("127.0.0.1", port);
        Socket serverSide = server.accept();

        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("socketTest", clientSide);
        assertFalse(clientSide.isClosed());

        client.close();

        assertTrue(clientSide.isClosed());
        // clean up the other side
        serverSide.close();
        server.close();
    }

    @Test
    public void testRunWritesSerializableObjects() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = createClient(baos);

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // put a few objects into the queue
        queue.put("first");
        queue.put(42);
        queue.put(new TestMessage("payload"));

        // give the thread a moment to process
        Thread.sleep(200);

        // stop the thread
        t.interrupt();
        t.join(1000);
        assertFalse(t.isAlive());

        // read back the objects from the byte array
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        assertEquals("first", ois.readObject());
        assertEquals(42, ois.readObject());
        assertEquals(new TestMessage("payload"), ois.readObject());
        ois.close();
    }

    @Test
    public void testRunHandlesIOExceptionFromOutputStream() throws Exception {
        // OutputStream that always throws IOException on write
        OutputStream failingOS = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }
        };

        RemoteReceiverStreamClient client = createClient(new ByteArrayOutputStream()) {
            // override the method that creates the ObjectOutputStream to use our failing stream
            @Override
            private ObjectOutputStream createObjectOutputStream() throws IOException {
                return new ObjectOutputStream(failingOS);
            }
        };

        // prepare a queue with a single element so run will attempt a write
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        queue.offer("will fail");
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // give the thread a moment to hit the IOException
        Thread.sleep(200);
        // the thread should terminate after handling the exception
        t.join(1000);
        assertFalse(t.isAlive());
    }

    // simple serializable bean used in testRunWritesSerializableObjects
    private static class TestMessage implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String payload;

        TestMessage(String payload) {
            this.payload = payload;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof TestMessage)) return false;
            TestMessage other = (TestMessage) obj;
            return payload.equals(other.payload);
        }

        @Override
        public int hashCode() {
            return payload.hashCode();
        }
    }
}

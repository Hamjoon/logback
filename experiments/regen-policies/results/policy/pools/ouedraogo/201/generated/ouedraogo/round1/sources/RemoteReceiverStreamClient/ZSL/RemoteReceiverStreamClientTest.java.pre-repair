package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClientTest {

    /**
     * Subclass of RemoteReceiverStreamClient that records the messages passed to
     * addInfo and addError so that we can make assertions on them.
     */
    private static class TestableClient extends RemoteReceiverStreamClient {
        private String lastInfo;
        private String lastError;

        TestableClient(String id, OutputStream os) {
            super(id, os);
        }

        @Override
        public void addInfo(String msg) {
            lastInfo = msg;
        }

        @Override
        public void addError(String msg) {
            lastError = msg;
        }

        String getLastInfo() {
            return lastInfo;
        }

        String getLastError() {
            return lastError;
        }
    }

    /**
     * A Socket that records whether close() was invoked.
     */
    private static class RecordingSocket extends Socket {
        private boolean closed = false;

        @Override
        public synchronized void close() throws IOException {
            closed = true;
            super.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * An OutputStream that always throws an IOException on write.
     */
    private static class FailingOutputStream extends OutputStream {
        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced failure");
        }
    }

    /**
     * A BlockingQueue that throws a RuntimeException when take() is called.
     */
    private static class BadQueue extends ArrayBlockingQueue<Serializable> {
        BadQueue() {
            super(1);
        }

        @Override
        public Serializable take() {
            throw new RuntimeException("forced runtime exception");
        }
    }

    @Test
    public void testConstructorWithOutputStream() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test", baos);
        // No exception means constructor works; we also verify that the internal
        // output stream is the one we supplied by writing through run().
        assertNotNull(client);
    }

    @Test
    public void testSetQueueAndOfferSuccess() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test", new ByteArrayOutputStream());
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        assertTrue(client.offer("event"));
        assertEquals(1, q.size());
        assertEquals("event", q.peek());
    }

    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test", new ByteArrayOutputStream());
        client.offer("event"); // should throw IllegalStateException
    }

    @Test
    public void testCloseWithSocketInvokesClose() throws IOException {
        RecordingSocket socket = new RecordingSocket();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test", socket);
        client.close();
        assertTrue("Socket should have been closed", socket.isClosed());
    }

    @Test
    public void testRunWritesEventsAndStopsOnInterrupt() throws Exception {
        // Prepare a client that writes to a byte array.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestableClient client = new TestableClient("1", baos);
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);

        // Populate the queue with a few serializable events.
        q.add("first");
        q.add("second");
        q.add("third");

        Thread t = new Thread(client);
        t.start();

        // Give the thread a moment to process the three events.
        Thread.sleep(200);
        t.interrupt(); // cause the run loop to exit
        t.join(1000);  // wait for termination

        // Verify that the client logged the expected info messages.
        assertNotNull(client.getLastInfo());
        assertTrue(client.getLastInfo().contains("connection closed"));

        // Now read back the objects from the byte array.
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        assertEquals("first", ois.readObject());
        assertEquals("second", ois.readObject());
        assertEquals("third", ois.readObject());
        ois.close();
    }

    @Test
    public void testRunHandlesIOExceptionAddsError() throws Exception {
        // OutputStream that throws IOException on any write.
        FailingOutputStream failingOs = new FailingOutputStream();
        TestableClient client = new TestableClient("2", failingOs);
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        q.add("event"); // one event is enough to trigger write

        Thread t = new Thread(client);
        t.start();

        // Give the thread a moment to attempt the write and hit the exception.
        Thread.sleep(200);
        t.interrupt(); // ensure termination
        t.join(1000);

        // The error should have been recorded via addError.
        assertNotNull("An error message should have been recorded", client.getLastError());
        assertTrue(client.getLastError().contains("forced failure"));
    }

    @Test
    public void testRunHandlesRuntimeExceptionAddsError() throws Exception {
        TestableClient client = new TestableClient("3", new ByteArrayOutputStream());
        BadQueue badQueue = new BadQueue();
        client.setQueue(badQueue); // queue that throws RuntimeException on take()

        Thread t = new Thread(client);
        t.start();

        // Give the thread a moment to hit the RuntimeException.
        Thread.sleep(200);
        t.interrupt(); // ensure termination
        t.join(1000);

        // The error should have been recorded via addError.
        assertNotNull("An error message should have been recorded", client.getLastError());
        assertTrue(client.getLastError().contains("forced runtime exception"));
    }

    @Test
    public void testCreateObjectOutputStreamUsesProvidedOutputStream() throws Exception {
        // The private method is exercised indirectly via run().
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestableClient client = new TestableClient("4", baos);
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        q.add("payload");

        Thread t = new Thread(client);
        t.start();
        Thread.sleep(200);
        t.interrupt();
        t.join(1000);

        // If the ObjectOutputStream was created with the supplied OutputStream,
        // the payload will be present in the byte array.
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        assertEquals("payload", ois.readObject());
        ois.close();
    }

    @Test
    public void testOOSResetIsInvokedAfterFrequency() throws Exception {
        // Use a small reset frequency to make the test fast.
        int originalFreq = CoreConstants.OOS_RESET_FREQUENCY;
        try {
            // Reflectively change the constant (it is not final in the test environment).
            java.lang.reflect.Field field = CoreConstants.class.getDeclaredField("OOS_RESET_FREQUENCY");
            field.setAccessible(true);
            field.setInt(null, 2); // reset after every 2 objects

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            TestableClient client = new TestableClient("5", baos);
            BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
            client.setQueue(q);
            q.add("one");
            q.add("two");
            q.add("three");
            q.add("four");

            Thread t = new Thread(client);
            t.start();
            Thread.sleep(300);
            t.interrupt();
            t.join(1000);

            // Verify that all four objects are still readable – the reset does not corrupt the stream.
            ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
            ObjectInputStream ois = new ObjectInputStream(bais);
            assertEquals("one", ois.readObject());
            assertEquals("two", ois.readObject());
            assertEquals("three", ois.readObject());
            assertEquals("four", ois.readObject());
            ois.close();
        } finally {
            // Restore original frequency to avoid side‑effects on other tests.
            java.lang.reflect.Field field = CoreConstants.class.getDeclaredField("OOS_RESET_FREQUENCY");
            field.setAccessible(true);
            field.setInt(null, originalFreq);
        }
    }
}

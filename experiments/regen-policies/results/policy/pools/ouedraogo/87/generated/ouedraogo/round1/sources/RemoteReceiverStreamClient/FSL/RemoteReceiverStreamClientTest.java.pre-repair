package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClientTest {

    /**
     * A thin subclass that records the messages sent to {@link ContextAwareBase}
     * methods so that the test can assert on them.
     */
    private static class TestableRemoteReceiverStreamClient extends RemoteReceiverStreamClient {
        final List<String> infoMessages = new ArrayList<>();
        final List<String> errorMessages = new ArrayList<>();

        TestableRemoteReceiverStreamClient(String id, OutputStream os) {
            super(id, os);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }
    }

    /**
     * An {@link OutputStream} that throws an {@link IOException} on every write.
     * Used to trigger the IOException handling path in {@code run()}.
     */
    private static class FailingOutputStream extends OutputStream {
        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced write failure");
        }
    }

    /**
     * A {@link Socket} subclass that throws a {@link SocketException}
     * when {@code getOutputStream()} is called. This forces the
     * {@code SocketException} branch inside {@code run()}.
     */
    private static class SocketThatFails extends Socket {
        @Override
        public OutputStream getOutputStream() throws IOException {
            throw new SocketException("forced socket exception");
        }
    }

    /**
     * Helper that invokes the private {@code createObjectOutputStream()}
     * method via reflection.
     */
    private static ObjectOutputStream invokeCreateOOS(RemoteReceiverStreamClient client)
            throws Exception {
        java.lang.reflect.Method m = RemoteReceiverStreamClient.class
                .getDeclaredMethod("createObjectOutputStream");
        m.setAccessible(true);
        return (ObjectOutputStream) m.invoke(client);
    }

    @Test
    public void testCreateObjectOutputStreamUsesProvidedOutputStream() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestableRemoteReceiverStreamClient client =
                new TestableRemoteReceiverStreamClient("1", baos);

        ObjectOutputStream oos = invokeCreateOOS(client);
        String payload = "testString";
        oos.writeObject(payload);
        oos.flush();

        // Verify that the data really went into the supplied ByteArrayOutputStream
        byte[] raw = baos.toByteArray();
        assertTrue("ObjectOutputStream should have written bytes", raw.length > 0);

        // Read back the object to make sure serialization worked correctly
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(raw));
        Object read = ois.readObject();
        assertEquals("Deserialized object must match original", payload, read);
    }

    @Test
    public void testSetQueueAndOfferWorks() throws Exception {
        TestableRemoteReceiverStreamClient client =
                new TestableRemoteReceiverStreamClient("2", new ByteArrayOutputStream());

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        String event = "eventPayload";
        assertTrue("offer should return true when queue accepts the element", client.offer(event));
        // Verify that the element is really in the queue
        assertEquals("The queued element must be the same as offered", event, queue.take());
    }

    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueueThrows() {
        TestableRemoteReceiverStreamClient client =
                new TestableRemoteReceiverStreamClient("3", new ByteArrayOutputStream());

        client.offer("any"); // should throw IllegalStateException because queue is null
    }

    @Test
    public void testCloseWithNullSocketDoesNotThrow() {
        TestableRemoteReceiverStreamClient client =
                new TestableRemoteReceiverStreamClient("4", new ByteArrayOutputStream());

        // The client was constructed with an OutputStream, therefore socket == null.
        // The close method should simply return without any exception.
        client.close();
        // No assertion needed – the test passes if no exception is thrown.
    }

    @Test
    public void testRunWritesObjectsAndLogsLifecycleMessages() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestableRemoteReceiverStreamClient client =
                new TestableRemoteReceiverStreamClient("run", baos);
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client, "RemoteReceiverStreamClient-test-thread");
        t.start();

        // Submit a couple of events
        queue.put("first");
        queue.put("second");

        // Give the thread a moment to process the events
        Thread.sleep(200);

        // Interrupt the thread so it exits its loop
        t.interrupt();
        t.join(1000); // wait for clean termination

        // Verify that both objects have been serialized to the output stream
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        assertEquals("first", ois.readObject());
        assertEquals("second", ois.readObject());

        // Verify lifecycle log messages
        assertThat("Info messages should contain connection messages",
                client.infoMessages,
                org.hamcrest.Matchers.hasItems(
                        org.hamcrest.Matchers.startsWith("client run: connected"),
                        org.hamcrest.Matchers.startsWith("client run: connection closed")
                ));
    }

    @Test
    public void testRunHandlesIOExceptionDuringWrite() throws Exception {
        // Use an OutputStream that always throws IOException on write
        FailingOutputStream failingOs = new FailingOutputStream();
        TestableRemoteReceiverStreamClient client =
                new TestableRemoteReceiverStreamClient("ioerror", failingOs);
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // Put a single event – the write will fail and trigger the IOException handling
        queue.put("will-fail");

        // Allow some time for the exception to be caught
        Thread.sleep(200);
        t.interrupt();
        t.join(1000);

        // The client should have logged an error containing the exception message
        assertTrue("Error messages should contain the forced IOException",
                client.errorMessages.stream().anyMatch(msg -> msg.contains("forced write failure")));

        // And it should still log the connection closed info
        assertTrue("Info messages should contain connection closed",
                client.infoMessages.stream().anyMatch(msg -> msg.contains("connection closed")));
    }

    @Test
    public void testRunHandlesSocketExceptionDuringStreamCreation() throws Exception {
        // Create a client that uses a Socket which throws SocketException on getOutputStream()
        SocketThatFails badSocket = new SocketThatFails();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("sockex", badSocket);
        // Wrap it in a testable subclass to capture the info messages
        TestableRemoteReceiverStreamClient testableClient = new TestableRemoteReceiverStreamClient("sockex", null) {
            @Override
            public void addInfo(String msg) {
                super.addInfo(msg);
                // also forward to outer client for consistency
                client.addInfo(msg);
            }

            @Override
            public void addError(String msg) {
                super.addError(msg);
                client.addError(msg);
            }
        };
        // Use reflection to replace the private socket field with our bad socket
        java.lang.reflect.Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(testableClient, badSocket);

        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        testableClient.setQueue(queue);

        Thread t = new Thread(testableClient);
        t.start();

        // Queue an element – the client will attempt to create the ObjectOutputStream,
        // which will throw SocketException.
        queue.put("any");

        Thread.sleep(200);
        t.interrupt();
        t.join(1000);

        // Verify that the SocketException was logged via addInfo (as per the run() implementation)
        assertTrue("Info messages should contain the forced socket exception",
                testableClient.infoMessages.stream()
                        .anyMatch(msg -> msg.contains("SocketException") && msg.contains("forced socket exception")));

        // Connection closed info should also be present
        assertTrue("Info messages should contain connection closed",
                testableClient.infoMessages.stream()
                        .anyMatch(msg -> msg.contains("connection closed")));
    }
}

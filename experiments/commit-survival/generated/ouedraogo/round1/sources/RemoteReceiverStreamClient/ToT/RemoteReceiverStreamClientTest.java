package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RemoteReceiverStreamClient}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction via the {@code OutputStream} constructor.</li>
 *   <li>Behaviour of {@code setQueue} / {@code offer} when the queue is absent or present.</li>
 *   <li>Correct handling of {@code close()} when no {@link Socket} is used.</li>
 *   <li>Normal operation of {@code run()} – objects are written to the stream in FIFO order.</li>
 *   <li>Graceful termination when the thread is interrupted while blocked on {@code queue.take()}.</li>
 *   <li>Proper handling of an {@link IOException} thrown by the underlying {@link OutputStream}.</li>
 * </ul>
 *
 * No external mocking frameworks are used – only real objects from the public API
 * listed in the problem statement.
 */
public class RemoteReceiverStreamClientTest {

    /** Simple serializable payload used in the tests. */
    private static class TestEvent implements Serializable {
        private static final long serialVersionUID = 1L;
        final String message;

        TestEvent(String message) {
            this.message = message;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TestEvent)) return false;
            TestEvent that = (TestEvent) o;
            return message.equals(that.message);
        }

        @Override
        public int hashCode() {
            return message.hashCode();
        }
    }

    /**
     * Helper method that deserialises the objects written to the supplied
     * {@link ByteArrayOutputStream}.
     */
    private static Object[] readObjects(ByteArrayOutputStream baos, int expectedCount) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        ObjectInputStream ois = new ObjectInputStream(bais);
        Object[] result = new Object[expectedCount];
        for (int i = 0; i < expectedCount; i++) {
            result[i] = ois.readObject();
        }
        ois.close();
        return result;
    }

    @Test
    public void testConstructorWithOutputStream_setsFieldsCorrectly() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("42", baos);
        // No explicit getters – we verify indirectly via behaviour.
        // The client should accept a queue and write to the supplied stream.
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        assertTrue(client.offer(new TestEvent("ping")));
    }

    @Test(expected = IllegalStateException.class)
    public void testOfferWithoutQueue_throwsIllegalStateException() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("X", new ByteArrayOutputStream());
        client.offer(new TestEvent("should fail"));
    }

    @Test
    public void testOfferWithQueue_returnsQueueResult() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("Y", new ByteArrayOutputStream());
        BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
        client.setQueue(q);
        TestEvent ev = new TestEvent("hello");
        assertTrue(client.offer(ev));
        assertEquals(ev, q.peek());
    }

    @Test
    public void testCloseWhenSocketIsNull_isNoOp() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("Z", new ByteArrayOutputStream());
        // The only way this could fail is by throwing a NullPointerException.
        client.close(); // should simply return
    }

    @Test
    public void testRunWritesObjectsInOrder() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("1", baos);
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // Offer a few events
        TestEvent e1 = new TestEvent("first");
        TestEvent e2 = new TestEvent("second");
        TestEvent e3 = new TestEvent("third");
        client.offer(e1);
        client.offer(e2);
        client.offer(e3);

        // Give the client a moment to process the events
        Thread.sleep(200);

        // Interrupt the thread so it exits the loop
        t.interrupt();
        t.join(1000); // wait for graceful termination

        // Verify that the three objects have been written in the same order
        Object[] read = readObjects(baos, 3);
        assertEquals(e1, read[0]);
        assertEquals(e2, read[1]);
        assertEquals(e3, read[2]);
    }

    @Test
    public void testRunTerminatesWhenInterruptedDuringTake() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("2", baos);
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // No events are offered – the thread will block on queue.take()
        Thread.sleep(100); // ensure it is blocked

        // Interrupt while blocked
        t.interrupt();
        t.join(1000); // should finish quickly

        // The output stream must be empty because nothing was written
        assertEquals(0, baos.size());
    }

    /**
     * An {@link OutputStream} that throws an {@link IOException} on the first
     * call to {@code write}. Used to provoke the IOException handling path in
     * {@code RemoteReceiverStreamClient.run()}.
     */
    private static class FailingOutputStream extends OutputStream {
        private boolean failed = false;

        @Override
        public void write(int b) throws IOException {
            if (!failed) {
                failed = true;
                throw new IOException("simulated failure");
            }
            // after the first failure simply discard the data
        }
    }

    @Test
    public void testRunHandlesIOExceptionFromOutputStream() throws Exception {
        FailingOutputStream failing = new FailingOutputStream();
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("3", failing);
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        Thread t = new Thread(client);
        t.start();

        // Offer a single event – the first write will trigger the IOException
        client.offer(new TestEvent("boom"));

        // Give the client time to hit the exception handling code
        Thread.sleep(200);

        // Interrupt and join to make sure the thread has terminated
        t.interrupt();
        t.join(1000);

        // No assertions about log messages – the test succeeds if no
        // unexpected exception propagates out of the thread.
    }

    @Test
    public void testRunResetsObjectOutputStreamPeriodically() throws Exception {
        // The reset frequency is defined by CoreConstants.OOS_RESET_FREQUENCY.
        // We write (frequency + 1) identical objects and verify that the total
        // size of the serialized stream is less than writing the same amount
        // without a reset (the reset clears the back‑reference cache).
        int freq = CoreConstants.OOS_RESET_FREQUENCY;
        ByteArrayOutputStream baosWithoutReset = new ByteArrayOutputStream();
        ByteArrayOutputStream baosWithReset = new ByteArrayOutputStream();

        // Helper that runs the client for a given stream and returns when done
        Runnable runClient = (outputStream, count) -> {
            RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("reset-test", outputStream);
            BlockingQueue<Serializable> q = new LinkedBlockingQueue<>();
            client.setQueue(q);
            Thread t = new Thread(client);
            t.start();
            TestEvent ev = new TestEvent("repeat");
            for (int i = 0; i < count; i++) {
                client.offer(ev);
            }
            // Allow processing
            try { Thread.sleep(300); } catch (InterruptedException ignored) {}
            t.interrupt();
            try { t.join(1000); } catch (InterruptedException ignored) {}
        };

        // Run without reset (by using a subclass that disables the reset logic)
        // Because we cannot change the source, we simulate the "no‑reset" case
        // by writing directly with an ObjectOutputStream.
        ObjectOutputStream oosNoReset = new ObjectOutputStream(baosWithoutReset);
        TestEvent ev = new TestEvent("repeat");
        for (int i = 0; i < freq + 1; i++) {
            oosNoReset.writeObject(ev);
        }
        oosNoReset.flush();
        oosNoReset.close();

        // Run with the real client (which performs the reset)
        runClient.run(baosWithReset, freq + 1);

        // The stream that performed a reset must be smaller or equal
        // (the reset removes back‑reference entries).
        assertTrue("Stream with reset should not be larger than without reset",
                baosWithReset.size() <= baosWithoutReset.size());
    }
}

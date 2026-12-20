package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RemoteReceiverStreamClient}.
 *
 * The tests cover:
 * <ul>
 *   <li>construction via both public constructors</li>
 *   <li>queue handling (setQueue, offer, illegal state)</li>
 *   <li>resource closing behaviour</li>
 *   <li>the {@code run()} loop under normal operation, interruption and error conditions</li>
 *   <li>verification that objects are correctly serialized and that the OOS reset logic does not corrupt the stream</li>
 * </ul>
 *
 * A small helper subclass {@code TestableRemoteReceiverStreamClient} overrides the
 * {@code addInfo}/{@code addError} methods so that the test can inspect the messages
 * that would otherwise be sent to Logback's {@link ch.qos.logback.core.spi.StatusManager}.
 */
public class RemoteReceiverStreamClientTest {

    /** Simple serializable payload used in the tests. */
    private static class TestEvent implements Serializable {
        private static final long serialVersionUID = 1L;
        final String msg;

        TestEvent(String msg) {
            this.msg = msg;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof TestEvent)) return false;
            return msg.equals(((TestEvent) o).msg);
        }

        @Override
        public int hashCode() {
            return msg.hashCode();
        }
    }

    /**
     * Subclass that records the last info and error messages
     * passed to the {@code ContextAwareBase} methods.
     */
    private static class TestableRemoteReceiverStreamClient extends RemoteReceiverStreamClient {
        private final List<String> infos = new CopyOnWriteArrayList<>();
        private final List<String> errors = new CopyOnWriteArrayList<>();

        TestableRemoteReceiverStreamClient(String id, OutputStream os) {
            super(id, os);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
            super.addInfo(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
            super.addError(msg);
        }

        List<String> getInfos() {
            return new ArrayList<>(infos);
        }

        List<String> getErrors() {
            return new ArrayList<>(errors);
        }
    }

    /** A custom {@link OutputStream} that throws {@link IOException} on any write. */
    private static class FailingOutputStream extends OutputStream {
        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced failure");
        }
    }

    private ExecutorService executor;

    @Before
    public void setUp() {
        // a single‑thread executor is enough – we control the thread life‑cycle explicitly
        executor = Executors.newSingleThreadExecutor();
    }

    @After
    public void tearDown() throws InterruptedException {
        executor.shutdownNow();
        executor.awaitTermination(5, TimeUnit.SECONDS);
    }

    /** --------------------------------------------------------------------- **/
    @Test(expected = IllegalStateException.class)
    public void offer_withoutQueue_throwsIllegalStateException() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("A", new ByteArrayOutputStream());
        client.offer(new TestEvent("boom"));
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void setQueue_andOffer_returnsTrue() {
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("B", new ByteArrayOutputStream());
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);
        boolean offered = client.offer(new TestEvent("hello"));
        assertTrue("offer should return true when queue accepts the element", offered);
        assertEquals("queue should contain the offered element", 1, queue.size());
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void close_whenSocketIsNull_isNoOp() {
        // Use the constructor that does NOT create a socket
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("C", new ByteArrayOutputStream());
        // should not throw any exception
        client.close();
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void run_writesObjectsAndResetsPeriodically() throws Exception {
        // Use a small reset frequency for the test by reflection
        setStaticFinalInt(CoreConstants.class, "OOS_RESET_FREQUENCY", 3);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestableRemoteReceiverStreamClient client = new TestableRemoteReceiverStreamClient("D", baos);
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        // Submit the client to a background thread
        Future<?> future = executor.submit(() -> client.run());

        // Offer 5 events – this forces at least one reset (frequency = 3)
        List<TestEvent> sent = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            TestEvent ev = new TestEvent("msg-" + i);
            sent.add(ev);
            queue.offer(ev);
        }

        // Give the client a moment to process the events
        Thread.sleep(200);

        // Interrupt the thread to stop the loop
        future.cancel(true); // cancel with interrupt = true
        // Wait for termination
        try {
            future.get(2, TimeUnit.SECONDS);
        } catch (CancellationException | ExecutionException ignored) {
        }

        // Verify that the info messages contain the expected lifecycle strings
        List<String> infos = client.getInfos();
        assertTrue(infos.stream().anyMatch(s -> s.contains("connected")));
        assertTrue(infos.stream().anyMatch(s -> s.contains("connection closed")));

        // Deserialize the bytes that were written
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()));
        List<TestEvent> received = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Object obj = ois.readObject();
            assertTrue("Each deserialized object must be a TestEvent", obj instanceof TestEvent);
            received.add((TestEvent) obj);
        }
        assertEquals("All events must be received in order", sent, received);
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void run_interruptedDuringTake_exitsGracefully() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestableRemoteReceiverStreamClient client = new TestableRemoteReceiverStreamClient("E", baos);
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        // Start the client
        Future<?> future = executor.submit(() -> client.run());

        // Give it a moment to start and block on queue.take()
        Thread.sleep(100);

        // Interrupt the thread
        future.cancel(true); // interrupt

        // Wait for thread termination
        try {
            future.get(2, TimeUnit.SECONDS);
        } catch (CancellationException | ExecutionException ignored) {
        }

        // No events were offered – the output stream should stay empty
        assertEquals("No data should have been written", 0, baos.size());

        // The info log must contain both start and close messages
        List<String> infos = client.getInfos();
        assertTrue(infos.stream().anyMatch(s -> s.contains("connected")));
        assertTrue(infos.stream().anyMatch(s -> s.contains("connection closed")));
    }

    /** --------------------------------------------------------------------- **/
    @Test
    public void run_ioException_isHandledAndLoggedAsError() throws Exception {
        // The output stream will throw IOException on any write
        FailingOutputStream failingOs = new FailingOutputStream();
        TestableRemoteReceiverStreamClient client = new TestableRemoteReceiverStreamClient("F", failingOs);
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        // Submit the client
        Future<?> future = executor.submit(() -> client.run());

        // Offer a single event – the client will attempt to write and fail
        queue.offer(new TestEvent("will-fail"));

        // Give it time to hit the failure path
        Thread.sleep(200);

        // The client should have logged an error and then terminated
        future.cancel(true); // ensure termination if still running
        try {
            future.get(2, TimeUnit.SECONDS);
        } catch (CancellationException | ExecutionException ignored) {
        }

        // Verify that an error message was recorded
        List<String> errors = client.getErrors();
        assertFalse("At least one error should have been logged", errors.isEmpty());
        assertTrue("Error message should contain the forced failure text",
                errors.stream().anyMatch(msg -> msg.contains("forced failure")));

        // Even though the stream failed, the client must still log the close info
        List<String> infos = client.getInfos();
        assertTrue(infos.stream().anyMatch(s -> s.contains("connection closed")));
    }

    /** --------------------------------------------------------------------- **/
    /**
     * Utility method to change a {@code public static final int} field via reflection.
     * This is required to make {@code CoreConstants.OOS_RESET_FREQUENCY} small enough
     * for the reset‑frequency test without altering the library source.
     */
    private static void setStaticFinalInt(Class<?> clazz, String fieldName, int newValue)
            throws Exception {
        java.lang.reflect.Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);

        // Remove final modifier
        java.lang.reflect.Field modifiersField = java.lang.reflect.Field.class
                .getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~java.lang.reflect.Modifier.FINAL);

        // Set new value
        field.setInt(null, newValue);
    }
}

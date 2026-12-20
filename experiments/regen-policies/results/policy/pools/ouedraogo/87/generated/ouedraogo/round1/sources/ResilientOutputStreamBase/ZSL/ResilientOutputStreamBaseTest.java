package ch.qos.logback.core.recovery;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 tests for {@link ResilientOutputStreamBase}.
 *
 * The tests use a concrete test subclass that supplies the abstract methods,
 * a tiny in‑memory {@link Context} implementation and a simple {@link StatusManager}
 * that records the statuses added by the class under test.
 *
 * No external mocking frameworks are used for library types – real objects are
 * constructed as required by the specification.
 */
public class ResilientOutputStreamBaseTest {

    // -------------------------------------------------------------------------
    // Helper concrete implementations
    // -------------------------------------------------------------------------

    /** Minimal {@link Context} implementation that records added statuses. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Simple {@link StatusManager} that just stores the statuses in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) { }
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return java.util.Collections.emptyList(); }
    }

    /** Simple {@link RecoveryListener} that records the callbacks it receives. */
    private static class TestRecoveryListener implements RecoveryListener {
        int newFailureCalls = 0;
        int recoveryOccurredCalls = 0;
        IOException lastException = null;

        @Override public void newFailure(IOException e) {
            newFailureCalls++;
            lastException = e;
        }

        @Override public void recoveryOccured() {
            recoveryOccurredCalls++;
        }
    }

    /** OutputStream that always throws an IOException. */
    private static class FailingOutputStream extends OutputStream {
        @Override public void write(int b) throws IOException { throw new IOException("forced failure"); }
        @Override public void write(byte[] b, int off, int len) throws IOException { throw new IOException("forced failure"); }
    }

    /** Concrete subclass of the abstract class under test. */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
        private final String description;
        private OutputStream delegate; // the stream that openNewOutputStream() will return

        TestResilientOutputStreamBase(String description, OutputStream initial) {
            this.description = description;
            this.os = initial;
            this.delegate = initial;
        }

        @Override String getDescription() { return description; }

        @Override OutputStream openNewOutputStream() throws IOException {
            // In a real scenario a new stream would be opened; here we simply return the
            // delegate that the test can replace at will.
            return delegate;
        }

        /** Allows the test to swap the underlying stream after a failure. */
        void setDelegate(OutputStream newDelegate) {
            this.delegate = newDelegate;
        }

        /** Exposes the protected {@code presumedClean} flag for assertions. */
        boolean isPresumedClean() {
            return presumedClean;
        }
    }

    /** RecoveryCoordinator that never delays – {@code isTooSoon()} always returns false. */
    private static class ImmediateRecoveryCoordinator extends RecoveryCoordinator {
        @Override public boolean isTooSoon() { return false; }
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testPostIOFailureAddsErrorStatusAndNotifiesListener() throws IOException {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        TestRecoveryListener listener = new TestRecoveryListener();

        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase("test-stream", new FailingOutputStream());
        ros.setContext(ctx);
        ros.addRecoveryListener(listener);

        // Act – first write triggers the failure
        ros.write(new byte[]{1, 2, 3}, 0, 3);

        // Assert
        // 1. An ErrorStatus must have been added
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("IO failure while writing to test-stream"));

        // 2. The listener must have received a newFailure callback
        assertEquals(1, listener.newFailureCalls);
        assertNotNull(listener.lastException);
        assertEquals("forced failure", listener.lastException.getMessage());

        // 3. The stream must now be in the presumed‑error state
        assertFalse(ros.isPresumedClean());
    }

    @Test
    public void testSuccessfulRecoveryClearsCoordinatorAndNotifiesListener() throws Exception {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        TestRecoveryListener listener = new TestRecoveryListener();

        // Step 1 – start with a failing stream to provoke a failure
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase("recoverable-stream", new FailingOutputStream());
        ros.setContext(ctx);
        ros.addRecoveryListener(listener);

        ros.write(new byte[]{9, 9, 9}, 0, 3); // triggers postIOFailure

        // Verify failure state
        assertFalse(ros.isPresumedClean());

        // Step 2 – replace the underlying stream with a good one and inject an ImmediateRecoveryCoordinator
        ByteArrayOutputStream goodOs = new ByteArrayOutputStream();
        ros.setDelegate(goodOs); // openNewOutputStream() will now return a functional stream

        // Use reflection to replace the private recoveryCoordinator with our immediate one
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        rcField.set(ros, new ImmediateRecoveryCoordinator());

        // Act – write again; this should cause an attemptRecovery followed by a successful write
        ros.write(42);

        // Assert
        // 1. The data must have been written to the good stream
        assertEquals(1, goodOs.size());
        assertEquals(42, goodOs.toByteArray()[0] & 0xFF);

        // 2. After a successful write the coordinator must be cleared and presumedClean true
        assertTrue(ros.isPresumedClean());
        assertNull(rcField.get(ros));

        // 3. StatusManager must contain two InfoStatus entries:
        //    – "Attempting to recover ..."
        //    – "Recovered from IO failure ..."
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(2, statuses.size());
        assertTrue(statuses.get(0) instanceof InfoStatus);
        assertTrue(statuses.get(0).getMessage().contains("Attempting to recover"));
        assertTrue(statuses.get(1) instanceof InfoStatus);
        assertTrue(statuses.get(1).getMessage().contains("Recovered from IO failure"));

        // 4. Listener must have been notified of the recovery
        assertEquals(1, listener.recoveryOccurredCalls);
    }

    @Test
    public void testAddStatusIfCountNotOverLimitStopsAfterLimit() throws IOException {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase("limit‑test", new ByteArrayOutputStream());
        ros.setContext(ctx);

        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT; // 8

        // Act – invoke addStatusIfCountNotOverLimit limit + 2 times
        for (int i = 0; i < limit + 2; i++) {
            ros.addStatusIfCountNotOverLimit(new InfoStatus("msg-" + i, ros));
        }

        // Assert
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();

        // The first (limit) calls each add a status.
        // On the call that brings the counter to exactly limit, an extra
        // suppression InfoStatus is also added.
        // Subsequent calls add nothing.
        // Therefore total = limit + 1
        assertEquals(limit + 1, statuses.size());

        // The last status must be the suppression notice
        Status last = statuses.get(statuses.size() - 1);
        assertTrue(last instanceof InfoStatus);
        assertTrue(last.getMessage().contains("Will supress future messages"));
    }

    @Test
    public void testAddStatusWhenNoContextPrintsWarningOnlyOnce() throws IOException {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));

        try {
            TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase("no‑ctx", new ByteArrayOutputStream());

            // Call addStatus several times without a Context set
            ros.addStatus(new InfoStatus("first", ros));
            ros.addStatus(new InfoStatus("second", ros));
            ros.addStatus(new InfoStatus("third", ros));

            // The warning should have been printed exactly once
            String output = captured.toString("UTF-8");
            String expected = "LOGBACK: No context given for " + ros;
            // Count occurrences
            int occurrences = output.split(expected, -1).length - 1;
            assertEquals(1, occurrences);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }

    @Test
    public void testFlushDelegatesAndHandlesIOException() throws IOException {
        // Arrange – a stream that records flush calls
        class FlushingOs extends OutputStream {
            boolean flushed = false;
            @Override public void write(int b) { /* no‑op */ }
            @Override public void flush() { flushed = true; }
        }
        FlushingOs flushingOs = new FlushingOs();

        SimpleContext ctx = new SimpleContext();
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase("flush‑test", flushingOs);
        ros.setContext(ctx);

        // Act – flush should succeed and not generate any status
        ros.flush();

        // Assert
        assertTrue(flushingOs.flushed);
        assertTrue(ctx.getStatusManager().getCopyOfStatusList().isEmpty());

        // Now replace the underlying stream with one that throws on flush
        class BadFlushOs extends OutputStream {
            @Override public void write(int b) { }
            @Override public void flush() throws IOException { throw new IOException("flush failed"); }
        }
        ros.setDelegate(new BadFlushOs());

        // Force the object into error state by invoking flush (which will fail)
        ros.flush();

        // An ErrorStatus must have been added
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("IO failure while writing to"));
    }
}

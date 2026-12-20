package ch.qos.logback.core.recovery;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ResilientOutputStreamBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal write/flush behaviour (no failure)</li>
 *   <li>IO failure handling and notification of {@link RecoveryListener}</li>
 *   <li>successful recovery after a failure</li>
 *   <li>status suppression after the configured limit</li>
 *   <li>behaviour when no {@link Context} is set (warning printed only once)</li>
 *   <li>add/remove of {@link RecoveryListener}</li>
 *   <li>edge cases such as {@code flush()} when the underlying stream is {@code null}</li>
 * </ul>
 *
 * Only concrete classes that exist in the supplied source are instantiated;
 * no mocking framework is used.
 */
public class ResilientOutputStreamBaseTest {

    /** Simple in‑memory {@link Context} implementation that records statuses. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that just stores added statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Simple {@link RecoveryListener} that records callbacks. */
    private static class SimpleRecoveryListener implements RecoveryListener {
        boolean newFailureCalled = false;
        boolean recoveryOccurredCalled = false;
        IOException failureException = null;

        @Override public void newFailure(IOException e) {
            newFailureCalled = true;
            failureException = e;
        }

        @Override public void recoveryOccured() {
            recoveryOccurredCalled = true;
        }
    }

    /** OutputStream that can be toggled to throw an {@link IOException}. */
    private static class FailingOutputStream extends OutputStream {
        private final boolean failOnWrite;
        private final boolean failOnFlush;
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        FailingOutputStream(boolean failOnWrite, boolean failOnFlush) {
            this.failOnWrite = failOnWrite;
            this.failOnFlush = failOnFlush;
        }

        @Override public void write(int b) throws IOException {
            if (failOnWrite) throw new IOException("forced write failure");
            delegate.write(b);
        }

        @Override public void write(byte[] b, int off, int len) throws IOException {
            if (failOnWrite) throw new IOException("forced write failure");
            delegate.write(b, off, len);
        }

        @Override public void flush() throws IOException {
            if (failOnFlush) throw new IOException("forced flush failure");
            delegate.flush();
        }

        byte[] toByteArray() { return delegate.toByteArray(); }
    }

    /** Concrete subclass of {@link ResilientOutputStreamBase} used for testing. */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final OutputStream initialStream;

        TestResilientOutputStream(OutputStream initialStream) {
            this.initialStream = initialStream;
            this.os = initialStream;
        }

        @Override String getDescription() {
            return "TestResilientOutputStream";
        }

        @Override OutputStream openNewOutputStream() throws IOException {
            // For recovery we simply open a fresh ByteArrayOutputStream
            return new ByteArrayOutputStream();
        }

        /** Helper to expose the underlying stream for assertions. */
        OutputStream getUnderlying() {
            return os;
        }
    }

    private SimpleContext context;
    private SimpleStatusManager statusManager;
    private SimpleRecoveryListener listener;

    @Before
    public void setUp() {
        context = new SimpleContext();
        statusManager = (SimpleStatusManager) context.getStatusManager();
        listener = new SimpleRecoveryListener();
    }

    /** --------------------------------------------------------------------
     *  1. Normal write: no failure, status manager receives a single INFO
     *  -------------------------------------------------------------------- */
    @Test
    public void normalWriteAddsInfoStatusAndLeavesPresumedClean() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TestResilientOutputStream ros = new TestResilientOutputStream(baos);
        ros.setContext(context);
        ros.addRecoveryListener(listener);

        // perform a write
        ros.write(new byte[] {1, 2, 3}, 0, 3);
        ros.flush();

        // underlying stream should contain the data
        assertArrayEquals(new byte[] {1, 2, 3}, baos.toByteArray());

        // no failure, therefore no listener callbacks
        assertFalse(listener.newFailureCalled);
        assertFalse(listener.recoveryOccurredCalled);

        // a single INFO status should have been added by postSuccessfulWrite()
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof InfoStatus);
        assertTrue(statuses.get(0).getMessage().contains("Recovered from IO failure")
                || statuses.get(0).getMessage().contains("TestResilientOutputStream"));
    }

    /** --------------------------------------------------------------------
     *  2. Write that throws IOException triggers postIOFailure,
     *     creates a RecoveryCoordinator and notifies listeners.
     *  -------------------------------------------------------------------- */
    @Test
    public void ioFailureTriggersPostIOFailureAndListenerNotification() throws IOException {
        FailingOutputStream failing = new FailingOutputStream(true, false);
        TestResilientOutputStream ros = new TestResilientOutputStream(failing);
        ros.setContext(context);
        ros.addRecoveryListener(listener);

        // first write – will fail
        ros.write(42);

        // underlying stream did not receive data
        assertEquals(0, ((FailingOutputStream) ros.getUnderlying()).toByteArray().length);

        // presumedClean must be false after failure
        assertFalse(ros.presumedClean);

        // a RecoveryCoordinator must have been created
        // (we cannot access the private field directly, but we can verify that
        // subsequent writes go through the recovery path)
        assertTrue(ros.isPresumedInError());

        // listener must have been notified of the failure
        assertTrue(listener.newFailureCalled);
        assertNotNull(listener.failureException);
        assertEquals("forced write failure", listener.failureException.getMessage());

        // an ErrorStatus must have been added
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("IO failure while writing"));
    }

    /** --------------------------------------------------------------------
     *  3. Recovery attempt after a failure replaces the underlying stream,
     *     resets the state and notifies listeners.
     *  -------------------------------------------------------------------- */
    @Test
    public void successfulRecoveryResetsStateAndAddsInfoStatus() throws IOException {
        // 1) cause a failure first
        FailingOutputStream failing = new FailingOutputStream(true, false);
        TestResilientOutputStream ros = new TestResilientOutputStream(failing);
        ros.setContext(context);
        ros.addRecoveryListener(listener);
        ros.write(99);               // fails -> error state

        // 2) replace the failing stream with a good one and invoke recovery directly
        ros.os = new ByteArrayOutputStream(); // simulate that recovery opened a new stream
        ros.attemptRecovery();                // protected method – same package, so we can call it

        // after recovery the stream should be clean
        assertTrue(ros.presumedClean);
        assertFalse(ros.isPresumedInError());

        // listener must have been called for recovery occurrence
        assertTrue(listener.recoveryOccurredCalled);

        // an INFO status about successful recovery must be present
        List<Status> statuses = statusManager.getCopyOfStatusList();
        boolean foundRecoveryInfo = false;
        for (Status s : statuses) {
            if (s instanceof InfoStatus && s.getMessage().contains("Recovered from IO failure")) {
                foundRecoveryInfo = true;
                break;
            }
        }
        assertTrue("Recovery info status not found", foundRecoveryInfo);
    }

    /** --------------------------------------------------------------------
     *  4. Status suppression after reaching the limit (STATUS_COUNT_LIMIT).
     *  -------------------------------------------------------------------- */
    @Test
    public void statusSuppressionAfterLimit() throws IOException {
        // create a stream that always fails to generate many error statuses
        FailingOutputStream alwaysFail = new FailingOutputStream(true, false);
        TestResilientOutputStream ros = new TestResilientOutputStream(alwaysFail);
        ros.setContext(context);

        // invoke write enough times to exceed the limit
        int attempts = ResilientOutputStreamBase.STATUS_COUNT_LIMIT + 5;
        for (int i = 0; i < attempts; i++) {
            ros.write(i);
        }

        // The manager should contain exactly STATUS_COUNT_LIMIT + 1 messages:
        // - STATUS_COUNT_LIMIT error/status messages
        // - one extra INFO about suppression
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertEquals(ResilientOutputStreamBase.STATUS_COUNT_LIMIT + 1, statuses.size());

        // The last status must be the suppression notice
        Status last = statuses.get(statuses.size() - 1);
        assertTrue(last instanceof InfoStatus);
        assertTrue(last.getMessage().contains("Will supress future messages"));
    }

    /** --------------------------------------------------------------------
     *  5. addStatus when no Context is set prints warning only once.
     *  -------------------------------------------------------------------- */
    @Test
    public void addStatusWithoutContextPrintsWarningOnlyOnce() {
        // capture System.out
        java.io.ByteArrayOutputStream outCapture = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(outCapture));

        try {
            TestResilientOutputStream ros = new TestResilientOutputStream(new ByteArrayOutputStream());
            // no context set on purpose
            ros.addStatus(new InfoStatus("msg1", ros));
            ros.addStatus(new InfoStatus("msg2", ros));
            ros.addStatus(new InfoStatus("msg3", ros));
        } finally {
            System.setOut(originalOut);
        }

        String printed = outCapture.toString();
        // The warning should appear exactly once
        int occurrences = printed.split("LOGBACK: No context given").length - 1;
        assertEquals(1, occurrences);
        assertTrue(printed.contains("LOGBACK: No context given for"));
    }

    /** --------------------------------------------------------------------
     *  6. Adding and removing RecoveryListeners works as expected.
     *  -------------------------------------------------------------------- */
    @Test
    public void addAndRemoveRecoveryListener() throws IOException {
        TestResilientOutputStream ros = new TestResilientOutputStream(new FailingOutputStream(true, false));
        ros.setContext(context);
        ros.addRecoveryListener(listener);
        ros.write(1); // triggers failure and notifies listener

        assertTrue(listener.newFailureCalled);
        listener.newFailureCalled = false; // reset flag

        // remove the listener and cause another failure
        ros.removeRecoveryListener(listener);
        ros.write(2); // another failure – listener should NOT be called again
        assertFalse(listener.newFailureCalled);
    }

    /** --------------------------------------------------------------------
     *  7. flush() with a null underlying stream does nothing and does not
     *     throw an exception.
     *  -------------------------------------------------------------------- */
    @Test
    public void flushWhenUnderlyingIsNullDoesNotThrow() {
        TestResilientOutputStream ros = new TestResilientOutputStream(null);
        ros.setContext(context);
        // should be a no‑op, not an NPE
        ros.flush();
    }
}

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
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link ResilientOutputStreamBase}.
 *
 * The tests are written without any external mocking framework – concrete
 * test‑doubles are provided for the required Logback interfaces.
 */
public class ResilientOutputStreamBaseTest {

    /* --------------------------------------------------------------
     *  Helper / test‑double implementations
     * -------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that records added {@link Status} objects. */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link StatusManager} that stores statuses in a list. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public java.util.List<StatusListener> getCopyOfStatusListenerList() { return null; }
    }

    /** Recording {@link RecoveryListener}. */
    private static class RecordingRecoveryListener implements RecoveryListener {
        private final List<String> events = new ArrayList<>();

        @Override public void newFailure(IOException e) { events.add("newFailure"); }
        @Override public void recoveryOccured() { events.add("recoveryOccured"); }

        boolean received(String event) { return events.contains(event); }
    }

    /** Concrete subclass of the abstract class under test. */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final ByteArrayOutputStream underlying = new ByteArrayOutputStream();
        private final boolean failOnOpen;
        private final String description;

        TestResilientOutputStream(String description, boolean failOnOpen) {
            this.description = description;
            this.failOnOpen = failOnOpen;
            // initialise the first output stream so normal writes succeed
            this.os = underlying;
        }

        @Override String getDescription() {
            return description;
        }

        @Override OutputStream openNewOutputStream() throws IOException {
            if (failOnOpen) {
                throw new IOException("forced open failure");
            }
            // return a fresh ByteArrayOutputStream to simulate recovery
            return new ByteArrayOutputStream();
        }

        /** Helper to retrieve what has been written to the current underlying stream. */
        byte[] getWrittenBytes() {
            return underlying.toByteArray();
        }
    }

    /* --------------------------------------------------------------
     *  1.  Public API extraction (for documentation purposes)
     * -------------------------------------------------------------- */

    // public void addRecoveryListener(RecoveryListener listener)
    // public void removeRecoveryListener(RecoveryListener listener)
    // public void write(byte[] b, int off, int len)
    // public void write(int b)
    // public void flush()
    // public void postIOFailure(IOException e)
    // public void close() throws IOException
    // public void addStatusIfCountNotOverLimit(Status s)
    // public void addStatus(Status status)
    // public Context getContext()
    // public void setContext(Context context)

    /* --------------------------------------------------------------
     *  2.  Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testWriteByteArraySuccessful() throws Exception {
        TestResilientOutputStream ros = new TestResilientOutputStream("testStream", false);
        byte[] data = "hello".getBytes();
        ros.write(data, 0, data.length);
        assertArrayEquals(data, ros.getWrittenBytes());
    }

    @Test
    public void testWriteIntSuccessful() throws Exception {
        TestResilientOutputStream ros = new TestResilientOutputStream("testStream", false);
        ros.write('A');
        assertArrayEquals(new byte[]{'A'}, ros.getWrittenBytes());
    }

    @Test
    public void testFlushSuccessful() throws Exception {
        TestResilientOutputStream ros = new TestResilientOutputStream("testStream", false);
        ros.write('z');
        ros.flush(); // should not throw
        // Flush does not change the underlying byte array; just ensure no exception.
        assertArrayEquals(new byte[]{'z'}, ros.getWrittenBytes());
    }

    @Test
    public void testAddAndRemoveRecoveryListener() {
        TestResilientOutputStream ros = new TestResilientOutputStream("testStream", false);
        RecordingRecoveryListener listener = new RecordingRecoveryListener();

        ros.addRecoveryListener(listener);
        assertTrue(ros.recoveryListeners.contains(listener));

        ros.removeRecoveryListener(listener);
        assertFalse(ros.recoveryListeners.contains(listener));
    }

    @Test
    public void testContextSetAndGet() {
        TestResilientOutputStream ros = new TestResilientOutputStream("testStream", false);
        TestContext ctx = new TestContext();
        ros.setContext(ctx);
        assertSame(ctx, ros.getContext());
    }

    /* --------------------------------------------------------------
     *  3.  Edge‑case & exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testPostIOFailureCreatesRecoveryCoordinatorAndNotifiesListener() {
        TestResilientOutputStream ros = new TestResilientOutputStream("testStream", false);
        RecordingRecoveryListener listener = new RecordingRecoveryListener();
        ros.addRecoveryListener(listener);

        IOException cause = new IOException("boom");
        ros.postIOFailure(cause);

        // a RecoveryCoordinator must have been created (private field – use reflection)
        assertNotNull(getPrivateField(ros, "recoveryCoordinator"));
        assertFalse(getPrivateField(ros, "presumedClean"));
        assertTrue(listener.received("newFailure"));
        // status count must have been increased (private)
        int statusCount = getPrivateField(ros, "statusCount");
        assertEquals(1, statusCount);
    }

    @Test
    public void testAddStatusWhenContextIsNullPrintsWarningOnlyOnce() {
        TestResilientOutputStream ros = new TestResilientOutputStream("testStream", false);
        // capture System.out
        java.io.ByteArrayOutputStream outContent = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(outContent));

        try {
            ros.addStatus(new InfoStatus("msg", ros));
            ros.addStatus(new InfoStatus("msg2", ros));
        } finally {
            System.setOut(originalOut);
        }

        String printed = outContent.toString();
        // should contain the warning only once
        assertThat(printed, containsString("LOGBACK: No context given for"));
        assertEquals(1, printed.split("LOGBACK: No context given for").length - 1);
    }

    @Test
    public void testAddStatusIfCountNotOverLimitStopsAddingAfterLimit() {
        TestResilientOutputStream ros = new TestResilientOutputStream("testStream", false);
        TestContext ctx = new TestContext();
        ros.setContext(ctx);
        // STATUS_COUNT_LIMIT = 2*4 = 8
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;

        for (int i = 0; i < limit; i++) {
            ros.addStatusIfCountNotOverLimit(new InfoStatus("msg-" + i, ros));
        }

        // After exactly limit calls, an extra INFO about suppression must have been added
        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(stored, hasSize(limit + 1)); // limit status + suppression notice

        // Subsequent calls must not increase the stored list
        ros.addStatusIfCountNotOverLimit(new InfoStatus("extra", ros));
        assertThat(ctx.getStatusManager().getCopyOfStatusList(), hasSize(limit + 1));
    }

    @Test
    public void testAttemptRecoverySuccessResetsPresumedCleanAndNotifiesListeners() throws Exception {
        TestResilientOutputStream ros = new TestResilientOutputStream("testStream", false);
        RecordingRecoveryListener listener = new RecordingRecoveryListener();
        ros.addRecoveryListener(listener);

        // Force a failure to put the object into error state
        ros.postIOFailure(new IOException("first failure"));
        assertFalse(getPrivateField(ros, "presumedClean"));
        // Now attempt recovery (the method is package‑private, so we can invoke it directly)
        ros.attemptRecovery();

        // after successful recovery, presumedClean must be true and listener notified
        assertTrue(getPrivateField(ros, "presumedClean"));
        assertTrue(listener.received("recoveryOccured"));
        // recoveryCoordinator must have been cleared
        assertNull(getPrivateField(ros, "recoveryCoordinator"));
    }

    @Test
    public void testAttemptRecoveryFailureLeavesOsNullAndAddsErrorStatus() throws Exception {
        // This instance will throw IOException when openNewOutputStream() is called
        TestResilientOutputStream ros = new TestResilientOutputStream("failOpen", true);
        TestContext ctx = new TestContext();
        ros.setContext(ctx);
        // put it into error state first
        ros.postIOFailure(new IOException("initial"));
        // attempt recovery – openNewOutputStream will fail
        ros.attemptRecovery();

        // os should stay null because opening failed
        assertNull(ros.os);
        // An ErrorStatus about the failure must have been recorded
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        boolean foundError = statuses.stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to open"));
        assertTrue("Expected an ErrorStatus about failed open", foundError);
    }

    @Test
    public void testWriteWhileInErrorStateInvokesRecoveryOnlyWhenNotTooSoon() throws Exception {
        // Create a subclass that overrides the coordinator to make isTooSoon() return false
        class CustomCoordinator extends RecoveryCoordinator {
            private final boolean tooSoon;
            CustomCoordinator(boolean tooSoon) { this.tooSoon = tooSoon; }
            @Override public boolean isTooSoon() { return tooSoon; }
        }

        TestResilientOutputStream ros = new TestResilientOutputStream("testStream", false);
        // force error state
        ros.postIOFailure(new IOException("trigger"));
        // replace the automatically created coordinator with our custom one (not too soon)
        java.lang.reflect.Field coordField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        coordField.setAccessible(true);
        coordField.set(ros, new CustomCoordinator(false));

        // replace the listener to capture recovery occurrence
        RecordingRecoveryListener listener = new RecordingRecoveryListener();
        ros.addRecoveryListener(listener);

        // now call write – it should *not* write to the underlying stream but should call attemptRecovery()
        ros.write('X');

        // after the call, the listener must have received a recoveryOccured event (because attemptRecovery succeeded)
        assertTrue(listener.received("recoveryOccured"));
        // underlying stream must still be empty because write was suppressed
        assertEquals(0, ros.getWrittenBytes().length);
    }

    /* --------------------------------------------------------------
     *  4.  Utility – reflection helpers
     * -------------------------------------------------------------- */

    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

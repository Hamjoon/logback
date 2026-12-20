package ch.qos.logback.core.recovery;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ResilientOutputStreamBase}.
 *
 * The suite covers:
 *   • public API (add/remove listener, write, flush, close, get/set context)
 *   • normal successful writes
 *   • I/O failures and recovery handling
 *   • edge cases such as status‑message limit and missing {@link Context}
 *   • the behaviour when the {@link RecoveryCoordinator} decides that a retry is
 *     “too soon”.
 */
public class ResilientOutputStreamBaseTest {

    /* --------------------------------------------------------------------- *
     * Helper classes needed for the tests (real implementations, no mocks) *
     * --------------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that just records added statuses. */
    static class SimpleStatusManager implements StatusManager {

        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        // The remaining methods are irrelevant for our tests.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} implementation that only supplies a {@link StatusManager}. */
    static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // The rest of the Context contract is not needed for these tests.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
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

    /** Simple {@link RecoveryListener} that records invocations. */
    static class SimpleRecoveryListener implements RecoveryListener {

        boolean newFailureCalled = false;
        boolean recoveryOccurredCalled = false;
        IOException receivedException = null;

        @Override public void newFailure(IOException e) {
            newFailureCalled = true;
            receivedException = e;
        }

        @Override public void recoveryOccured() {
            recoveryOccurredCalled = true;
        }

        void reset() {
            newFailureCalled = false;
            recoveryOccurredCalled = false;
            receivedException = null;
        }
    }

    /** OutputStream that can be toggled to throw an IOException on any write/flush. */
    static class FlakyOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean fail = false;

        void setFail(boolean fail) { this.fail = fail; }

        byte[] toByteArray() { return delegate.toByteArray(); }

        @Override public void write(int b) throws IOException {
            if (fail) throw new IOException("forced failure");
            delegate.write(b);
        }

        @Override public void write(byte[] b, int off, int len) throws IOException {
            if (fail) throw new IOException("forced failure");
            delegate.write(b, off, len);
        }

        @Override public void flush() throws IOException {
            if (fail) throw new IOException("forced failure");
            delegate.flush();
        }

        @Override public void close() throws IOException {
            delegate.close();
        }
    }

    /** Concrete subclass of the abstract class under test. */
    static class TestableResilientOutputStream extends ResilientOutputStreamBase {

        private final String description;
        private final OutputStreamFactory factory;

        /** Factory that supplies the underlying OutputStream for each recovery attempt. */
        interface OutputStreamFactory {
            OutputStream create() throws IOException;
        }

        TestableResilientOutputStream(String description, OutputStreamFactory factory) {
            this.description = description;
            this.factory = factory;
        }

        @Override String getDescription() {
            return description;
        }

        @Override OutputStream openNewOutputStream() throws IOException {
            return factory.create();
        }
    }

    /* --------------------------------------------------------------------- *
     * Test fixtures                                                       *
     * --------------------------------------------------------------------- */

    private SimpleContext context;
    private SimpleStatusManager statusManager;
    private SimpleRecoveryListener listener;
    private FlakyOutputStream underlying;
    private TestableResilientOutputStream ros;

    @Before
    public void setUp() throws IOException {
        context = new SimpleContext();
        statusManager = (SimpleStatusManager) context.getStatusManager();
        listener = new SimpleRecoveryListener();
        underlying = new FlakyOutputStream();

        // the factory simply returns the same underlying stream (no real file I/O)
        ros = new TestableResilientOutputStream("test-stream",
                () -> underlying);
        ros.setContext(context);
        ros.addRecoveryListener(listener);
        // initialise the protected field 'os' – the base class does not do it for us
        ros.os = underlying;
    }

    /* --------------------------------------------------------------------- *
     * 1. addRecoveryListener / removeRecoveryListener                         *
     * --------------------------------------------------------------------- */

    @Test
    public void testAddAndRemoveRecoveryListener() {
        SimpleRecoveryListener extra = new SimpleRecoveryListener();
        ros.addRecoveryListener(extra);
        // provoke a failure so that listeners are notified
        underlying.setFail(true);
        ros.write(1);
        assertTrue("newFailure should have been called on both listeners",
                listener.newFailureCalled && extra.newFailureCalled);

        // now remove the extra listener and cause another failure
        ros.removeRecoveryListener(extra);
        listener.reset();
        extra.reset();
        underlying.setFail(true);
        ros.write(1);
        assertTrue("original listener still receives notification", listener.newFailureCalled);
        assertFalse("removed listener must not receive notification", extra.newFailureCalled);
    }

    /* --------------------------------------------------------------------- *
     * 2. Successful write(byte[],off,len)                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void testWriteByteArraySuccess() throws IOException {
        byte[] data = "hello world".getBytes();
        ros.write(data, 0, data.length);

        assertArrayEquals("underlying stream should contain the bytes",
                data, underlying.toByteArray());

        // postSuccessfulWrite should have cleared any recoveryCoordinator (none existed)
        // and added an InfoStatus about successful operation (if any). In this simple
        // scenario no status is added because there was no prior failure.
        assertEquals("no status should have been added on pure success", 0, statusManager.getCount());
    }

    /* --------------------------------------------------------------------- *
     * 3. write(int) when underlying throws IOException                     *
     * --------------------------------------------------------------------- */

    @Test
    public void testWriteIntFailureTriggersRecovery() throws IOException {
        underlying.setFail(true); // force IOException

        ros.write(0x42); // write a single byte

        // the failure must have been recorded as an ErrorStatus
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertEquals("exactly one status (the error) should be recorded", 1, statuses.size());
        assertTrue("status must be an ErrorStatus",
                statuses.get(0) instanceof ErrorStatus);
        assertEquals("presumedClean must be false after failure",
                false, ros.presumedClean);

        // a RecoveryCoordinator must have been created and the listener notified
        assertTrue("listener.newFailure should have been called", listener.newFailureCalled);
        assertNotNull("recoveryCoordinator must be non‑null after failure",
                getPrivateField(ros, "recoveryCoordinator"));
    }

    /* --------------------------------------------------------------------- *
     * 4. write when in presumed‑in‑error state and recovery is “too soon”   *
     * --------------------------------------------------------------------- */

    @Test
    public void testWriteSkippedWhenRecoveryTooSoon() throws Exception {
        // 1) cause a failure to obtain a RecoveryCoordinator
        underlying.setFail(true);
        ros.write(1);
        // reset the underlying stream so that a real write would succeed
        underlying.setFail(false);

        // 2) replace the private RecoveryCoordinator with a stub that reports isTooSoon = true
        RecoveryCoordinator stubCoordinator = new RecoveryCoordinator() {
            @Override public boolean isTooSoon() { return true; }
        };
        setPrivateField(ros, "recoveryCoordinator", stubCoordinator);

        // 3) invoke write again – recovery should NOT be attempted
        ros.write(1);

        // because recovery was skipped, the underlying stream must NOT have received the byte
        assertEquals("underlying stream must stay unchanged when recovery is too soon",
                0, underlying.toByteArray().length);

        // listener.recoveryOccured must not have been invoked
        assertFalse("recoveryOccured must not be called when recovery is deferred",
                listener.recoveryOccurredCalled);
    }

    /* --------------------------------------------------------------------- *
     * 5. flush() behaves like write – success and failure paths            *
     * --------------------------------------------------------------------- */

    @Test
    public void testFlushSuccessAndFailure() throws IOException {
        // successful flush
        ros.flush(); // no exception, no status added
        assertEquals(0, statusManager.getCount());

        // failure case
        underlying.setFail(true);
        ros.flush();

        List<Status> list = statusManager.getCopyOfStatusList();
        assertEquals(1, list.size());
        assertTrue(list.get(0) instanceof ErrorStatus);
    }

    /* --------------------------------------------------------------------- *
     * 6. close() forwards to underlying stream                           *
     * --------------------------------------------------------------------- */

    @Test
    public void testCloseDelegates() throws IOException {
        // close should not throw and underlying should be closed (no further writes)
        ros.close();
        // after close, writing should raise IOException from the underlying stream
        try {
            ros.write(1);
            fail("Expected IOException after underlying stream closed");
        } catch (IOException ignored) {
            // expected – the underlying ByteArrayOutputStream throws IOException when closed
        }
    }

    /* --------------------------------------------------------------------- *
     * 7. getContext / setContext                                            *
     * --------------------------------------------------------------------- */

    @Test
    public void testGetSetContext() {
        assertSame("getContext should return the context set earlier", context, ros.getContext());

        SimpleContext newCtx = new SimpleContext();
        ros.setContext(newCtx);
        assertSame("setContext must replace the stored context", newCtx, ros.getContext());
    }

    /* --------------------------------------------------------------------- *
     * 8. addStatus when no Context → console warning (first call only)   *
     * --------------------------------------------------------------------- */

    @Test
    public void testAddStatusWithoutContextPrintsWarningOnce() {
        // detach context
        ros.setContext(null);

        // capture System.out
        java.io.ByteArrayOutputStream outCapture = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(outCapture));

        try {
            ros.addStatus(new InfoStatus("msg", this));
            ros.addStatus(new InfoStatus("msg2", this));
        } finally {
            System.setOut(originalOut);
        }

        String console = outCapture.toString();
        // the warning must appear exactly once
        int occurrences = console.split("LOGBACK: No context given").length - 1;
        assertEquals("warning about missing context must be printed only once", 1, occurrences);
    }

    /* --------------------------------------------------------------------- *
     * 9. Status‑message limit (STATUS_COUNT_LIMIT)                          *
     * --------------------------------------------------------------------- */

    @Test
    public void testStatusCountLimitSuppressesFurtherMessages() throws IOException {
        // invoke postIOFailure repeatedly to exceed the limit
        for (int i = 0; i < ResilientOutputStreamBase.STATUS_COUNT_LIMIT + 5; i++) {
            ros.postIOFailure(new IOException("failure " + i));
        }

        // the manager should contain exactly STATUS_COUNT_LIMIT + 1 messages:
        //   * STATUS_COUNT_LIMIT error/info messages
        //   * 1 final InfoStatus that announces suppression
        int expected = ResilientOutputStreamBase.STATUS_COUNT_LIMIT + 1;
        assertEquals("status manager must contain limit+1 entries", expected,
                statusManager.getCount());

        // the last status must be the suppression notice
        Status last = statusManager.getCopyOfStatusList().get(expected - 1);
        assertTrue("last status must be an InfoStatus about suppression",
                last instanceof InfoStatus && last.getMessage().contains("Will supress future messages"));
    }

    /* --------------------------------------------------------------------- *
     * Utility reflection helpers                                            *
     * --------------------------------------------------------------------- */

    /** Retrieve a private field value via reflection. */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Set a private field value via reflection. */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}

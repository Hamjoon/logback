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
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ResilientOutputStreamBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods (signatures listed in the comment block).</li>
 *   <li>Normal behaviour, edge cases and exception handling.</li>
 *   <li>Interaction with {@link Context}, {@link StatusManager},
 *       {@link RecoveryCoordinator} and {@link RecoveryListener}.</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete test doubles are
 * provided for every library interface that is required.
 */
public class ResilientOutputStreamBaseTest {

    /* --------------------------------------------------------------------- */
    /*  Test doubles for the Logback interfaces                              */
    /* --------------------------------------------------------------------- */

    /** Simple {@link StatusManager} that records added statuses. */
    static class SimpleStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statuses.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} implementation that only supplies a {@link StatusManager}. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link RecoveryListener} that records callback invocations. */
    static class SimpleRecoveryListener implements RecoveryListener {
        int newFailureCalls = 0;
        int recoveryOccuredCalls = 0;
        IOException lastException = null;

        @Override public void newFailure(IOException e) {
            newFailureCalls++;
            lastException = e;
        }

        @Override public void recoveryOccured() {
            recoveryOccuredCalls++;
        }
    }

    /** An {@link OutputStream} that records what is written and can be forced to throw. */
    static class RecordingOutputStream extends OutputStream {
        final List<Byte> data = new ArrayList<>();
        boolean failOnWrite = false;
        boolean failOnFlush = false;
        boolean closed = false;

        @Override public void write(int b) throws IOException {
            if (failOnWrite) throw new IOException("forced write failure");
            data.add((byte) b);
        }

        @Override public void write(byte[] b, int off, int len) throws IOException {
            if (failOnWrite) throw new IOException("forced write failure");
            for (int i = off; i < off + len; i++) {
                data.add(b[i]);
            }
        }

        @Override public void flush() throws IOException {
            if (failOnFlush) throw new IOException("forced flush failure");
        }

        @Override public void close() throws IOException {
            closed = true;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Concrete subclass of the abstract class under test                    */
    /* --------------------------------------------------------------------- */

    /** Testable subclass that supplies description and a controllable output stream. */
    static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final RecordingOutputStream delegate;
        private final boolean openShouldFail;   // used to simulate a failure when opening a new stream

        TestResilientOutputStream(RecordingOutputStream delegate, boolean openShouldFail) {
            this.delegate = delegate;
            this.openShouldFail = openShouldFail;
            this.os = delegate; // initial stream
        }

        @Override String getDescription() {
            return "TestResilientOutputStream";
        }

        @Override OutputStream openNewOutputStream() throws IOException {
            if (openShouldFail) {
                throw new IOException("forced open failure");
            }
            // return a fresh delegate for the recovery attempt
            RecordingOutputStream fresh = new RecordingOutputStream();
            this.os = fresh;
            return fresh;
        }

        /** Helper to expose the current underlying OutputStream for assertions. */
        OutputStream currentDelegate() {
            return this.os;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Test fixtures                                                       */
    /* --------------------------------------------------------------------- */

    private SimpleContext context;
    private SimpleStatusManager statusManager;
    private SimpleRecoveryListener listener;
    private RecordingOutputStream initialOs;
    private TestResilientOutputStream resilient;

    @Before
    public void setUp() {
        context = new SimpleContext();
        statusManager = (SimpleStatusManager) context.getStatusManager();
        listener = new SimpleRecoveryListener();
        initialOs = new RecordingOutputStream();
        resilient = new TestResilientOutputStream(initialOs, false);
        resilient.setContext(context);
        resilient.addRecoveryListener(listener);
    }

    @After
    public void tearDown() throws IOException {
        // Ensure the stream is closed after each test
        resilient.close();
    }

    /* --------------------------------------------------------------------- */
    /*  1. Public method signatures (documentation only)                    */
    /* --------------------------------------------------------------------- */
    // The signatures are listed here for completeness – the test code below
    // exercises each of them.

    // public void addRecoveryListener(RecoveryListener listener)
    // public void removeRecoveryListener(RecoveryListener listener)
    // public void write(byte[] b, int off, int len)
    // public void write(int b)
    // public void flush()
    // public void postIOFailure(IOException e)
    // public void close() throws IOException
    // void attemptRecovery()
    // void addStatusIfCountNotOverLimit(Status s)
    // public void addStatus(Status status)
    // public Context getContext()
    // public void setContext(Context context)

    /* --------------------------------------------------------------------- */
    /*  2. Basic functionality tests                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndRemoveRecoveryListener() {
        SimpleRecoveryListener extra = new SimpleRecoveryListener();
        resilient.addRecoveryListener(extra);
        resilient.removeRecoveryListener(extra);
        // internal list size should be back to 1 (the listener added in setUp)
        assertThat(resilient.recoveryListeners, hasSize(1));
        assertThat(resilient.recoveryListeners, contains(listener));
    }

    @Test
    public void testWriteByteArraySuccessful() throws IOException {
        byte[] payload = "hello".getBytes();
        resilient.write(payload, 0, payload.length);
        // underlying stream should contain the bytes
        assertThat(initialOs.data, contains((byte)'h', (byte)'e', (byte)'l', (byte)'l', (byte)'o'));
        // no failure should have been recorded
        assertThat(statusManager.getCount(), is(0));
        // after a successful write, presumedClean stays true
        assertTrue(resilient.presumedClean);
    }

    @Test
    public void testWriteIntSuccessful() throws IOException {
        resilient.write('A');
        assertThat(initialOs.data, contains((byte)'A'));
        assertTrue(resilient.presumedClean);
    }

    @Test
    public void testFlushSuccessful() throws IOException {
        resilient.flush(); // should simply forward to delegate (which does nothing)
        // No status added and no exception thrown
        assertThat(statusManager.getCount(), is(0));
    }

    @Test
    public void testCloseDelegatesToUnderlyingStream() throws IOException {
        resilient.close();
        assertTrue(initialOs.closed);
    }

    @Test
    public void testGetSetContext() {
        Context newCtx = new SimpleContext();
        resilient.setContext(newCtx);
        assertSame(newCtx, resilient.getContext());
    }

    /* --------------------------------------------------------------------- */
    /*  3. Failure handling – write() that throws IOException               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testWriteByteArrayFailureTriggersPostIOFailure() throws IOException {
        initialOs.failOnWrite = true; // force write to throw

        byte[] data = "boom".getBytes();
        resilient.write(data, 0, data.length);

        // postIOFailure should have added an ErrorStatus
        assertThat(statusManager.getCount(), is(1));
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertThat(s.getMessage(), containsString("IO failure while writing to"));
        // presumedClean must become false
        assertFalse(resilient.presumedClean);
        // a RecoveryCoordinator must have been created
        assertNotNull(getRecoveryCoordinatorViaReflection(resilient));
        // listener must have been notified
        assertThat(listener.newFailureCalls, is(1));
        assertThat(listener.lastException, notNullValue());
    }

    @Test
    public void testWriteIntFailureTriggersPostIOFailure() throws IOException {
        initialOs.failOnWrite = true;

        resilient.write('X');

        assertThat(statusManager.getCount(), is(1));
        assertFalse(resilient.presumedClean);
        assertNotNull(getRecoveryCoordinatorViaReflection(resilient));
        assertThat(listener.newFailureCalls, is(1));
    }

    @Test
    public void testFlushFailureTriggersPostIOFailure() throws IOException {
        initialOs.failOnFlush = true;

        resilient.flush();

        // flush failure should be turned into an ErrorStatus
        assertThat(statusManager.getCount(), is(1));
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertFalse(resilient.presumedClean);
        assertNotNull(getRecoveryCoordinatorViaReflection(resilient));
        assertThat(listener.newFailureCalls, is(1));
    }

    /* --------------------------------------------------------------------- */
    /*  4. Recovery path – subsequent write after a failure                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testWriteAfterFailureAttemptsRecoveryAndSucceeds() throws IOException {
        // 1) cause a failure so that the object is in error state
        initialOs.failOnWrite = true;
        resilient.write('Z'); // triggers postIOFailure

        // 2) make the next write succeed (clear failure flag)
        initialOs.failOnWrite = false;

        // 3) invoke another write – because isPresumedInError() is true,
        //    the method should call attemptRecovery() first.
        resilient.write('Y');

        // after successful recovery the underlying OutputStream should be a fresh one
        OutputStream newDelegate = resilient.currentDelegate();
        assertNotSame(initialOs, newDelegate);
        // the new delegate should have received the second byte ('Y')
        RecordingOutputStream ros = (RecordingOutputStream) newDelegate;
        assertThat(ros.data, contains((byte)'Y'));

        // status list should contain:
        //  - the original ErrorStatus
        //  - an InfoStatus about the recovery attempt
        //  - an InfoStatus about the successful recovery
        assertThat(statusManager.getCount(), is(greaterThanOrEqualTo(3)));
        // listener should have been notified of recovery
        assertThat(listener.recoveryOccuredCalls, is(1));
    }

    /* --------------------------------------------------------------------- */
    /*  5. attemptRecovery when opening a new stream fails                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAttemptRecoveryWhenOpenFails() throws IOException {
        // Force the next openNewOutputStream() to throw
        resilient = new TestResilientOutputStream(initialOs, true);
        resilient.setContext(context);
        resilient.addRecoveryListener(listener);

        // Simulate a failure state
        resilient.postIOFailure(new IOException("initial failure"));
        // Directly invoke attemptRecovery (the public method is package‑private,
        // so we use reflection)
        invokeAttemptRecoveryViaReflection(resilient);

        // The failure to open a new stream should generate an additional ErrorStatus
        assertThat(statusManager.getCount(), is(2));
        Status second = statusManager.getCopyOfStatusList().get(1);
        assertTrue(second instanceof ErrorStatus);
        assertThat(second.getMessage(), containsString("Failed to open"));
        // The underlying stream should still be the original (failed) one
        assertSame(initialOs, resilient.currentDelegate());
        // No recoveryOccured callback should have been made
        assertThat(listener.recoveryOccuredCalls, is(0));
    }

    /* --------------------------------------------------------------------- */
    /*  6. addStatusIfCountNotOverLimit edge cases (status suppression)    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddStatusIfCountNotOverLimitStopsAddingAfterLimit() {
        // STATUS_COUNT_LIMIT = 2*4 = 8
        final int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        for (int i = 0; i < limit + 3; i++) {
            resilient.addStatusIfCountNotOverLimit(new InfoStatus("msg-" + i, resilient));
        }

        // Exactly limit+1 statuses should have been added:
        // the limit-th status + the special suppress‑future‑messages status
        assertThat(statusManager.getCount(), is(limit + 1));
        // The last added status must be the suppress‑future‑messages info
        Status last = statusManager.getCopyOfStatusList().get(limit);
        assertTrue(last instanceof InfoStatus);
        assertThat(last.getMessage(), containsString("Will supress future messages"));
    }

    /* --------------------------------------------------------------------- */
    /*  7. addStatus when context is null – warning printed once            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddStatusWithoutContextPrintsWarningOnlyOnce() {
        // Capture System.out
        java.io.ByteArrayOutputStream outContent = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(outContent));

        try {
            resilient.setContext(null);
            resilient.addStatus(new InfoStatus("first", resilient));
            resilient.addStatus(new InfoStatus("second", resilient));
        } finally {
            System.setOut(originalOut);
        }

        String output = outContent.toString();
        // The warning should appear exactly once
        assertThat(output, containsString("LOGBACK: No context given for"));
        assertEquals(1, countOccurrences(output, "LOGBACK: No context given for"));
    }

    /* --------------------------------------------------------------------- */
    /*  Helper methods (reflection utilities)                               */
    /* --------------------------------------------------------------------- */

    /** Retrieves the private {@code recoveryCoordinator} field via reflection. */
    private static RecoveryCoordinator getRecoveryCoordinatorViaReflection(ResilientOutputStreamBase ros) {
        try {
            java.lang.reflect.Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
            f.setAccessible(true);
            return (RecoveryCoordinator) f.get(ros);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Invokes the package‑private {@code attemptRecovery()} method via reflection. */
    private static void invokeAttemptRecoveryViaReflection(ResilientOutputStreamBase ros) {
        try {
            java.lang.reflect.Method m = ResilientOutputStreamBase.class.getDeclaredMethod("attemptRecovery");
            m.setAccessible(true);
            m.invoke(ros);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Counts how many times {@code sub} occurs in {@code str}. */
    private static int countOccurrences(String str, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }
}

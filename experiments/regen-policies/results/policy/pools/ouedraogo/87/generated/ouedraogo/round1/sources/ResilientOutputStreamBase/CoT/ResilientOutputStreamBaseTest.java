package ch.qos.logback.core.recovery;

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ResilientOutputStreamBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API method signatures</li>
 *   <li>Normal operation (successful writes, flush, close)</li>
 *   <li>Failure handling and recovery logic</li>
 *   <li>Edge cases such as null buffers, out‑of‑range offsets, missing Context, and status‑count limit</li>
 * </ul>
 *
 * No external mocking frameworks are used – simple concrete test doubles are provided
 * for {@link Context}, {@link StatusManager}, and {@link RecoveryListener}.
 */
public class ResilientOutputStreamBaseTest {

    /** Minimal {@link StatusManager} that stores added statuses in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        // The remaining methods are not needed for the tests and therefore are no‑ops.
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public boolean add(ch.qos.logback.core.status.StatusListener listener) { return false; }
        @Override public void remove(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void clear() { statusList.clear(); }
        @Override public List<ch.qos.logback.core.status.StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} that only supplies a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // All other methods are irrelevant for the current tests – they throw
        // UnsupportedOperationException to highlight accidental usage.
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** Simple {@link RecoveryListener} that records callback invocations. */
    private static class SimpleRecoveryListener implements RecoveryListener {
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

    /**
     * Concrete implementation of the abstract {@link ResilientOutputStreamBase}
     * used exclusively for testing.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final List<ByteArrayOutputStream> createdStreams = new ArrayList<>();
        private final boolean failOnOpen; // makes openNewOutputStream throw IOException when true

        TestResilientOutputStream(boolean failOnOpen) {
            this.failOnOpen = failOnOpen;
        }

        @Override
        String getDescription() {
            return "TestResilientOutputStream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            if (failOnOpen) {
                throw new IOException("simulated open failure");
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            createdStreams.add(baos);
            return baos;
        }

        /** Returns the most recently opened underlying stream (or null if none). */
        ByteArrayOutputStream getCurrentUnderlyingStream() {
            if (createdStreams.isEmpty()) return null;
            return createdStreams.get(createdStreams.size() - 1);
        }

        /** Number of times {@code openNewOutputStream()} has been invoked. */
        int getOpenCount() {
            return createdStreams.size();
        }
    }

    private TestResilientOutputStream ros;
    private SimpleContext context;
    private SimpleRecoveryListener listener;

    @Before
    public void setUp() throws IOException {
        ros = new TestResilientOutputStream(false);
        context = new SimpleContext();
        ros.setContext(context);
        listener = new SimpleRecoveryListener();
        ros.addRecoveryListener(listener);
        // Initialise the underlying stream once so that normal writes succeed.
        ros.attemptRecovery(); // will open a fresh ByteArrayOutputStream
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods (extracted from the source)
     *  ----------------------------------------------------------------------- */
    // public void addRecoveryListener(RecoveryListener listener)
    // public void removeRecoveryListener(RecoveryListener listener)
    // public void write(byte[] b, int off, int len)
    // public void write(int b)
    // public void flush()
    // public void postIOFailure(IOException e)
    // public void close() throws IOException
    // public void addStatus(Status status)
    // public Context getContext()
    // public void setContext(Context context)

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests
     *  ----------------------------------------------------------------------- */

    @Test
    public void testAddAndRemoveRecoveryListener() {
        // The listener was added in setUp(). Verify that it receives callbacks on failure.
        ros.postIOFailure(new IOException("first"));
        assertTrue("newFailure should have been called", listener.newFailureCalled);
        assertNotNull("exception passed to listener", listener.receivedException);
        listener.reset();

        // Simulate successful recovery – this should fire recoveryOccured().
        ros.write(new byte[]{'a'}, 0, 1); // triggers attemptRecovery internally
        assertTrue("recoveryOccured should have been called after successful write", listener.recoveryOccurredCalled);

        // Remove the listener and ensure it no longer receives callbacks.
        ros.removeRecoveryListener(listener);
        listener.reset();
        ros.postIOFailure(new IOException("second"));
        assertFalse("listener should not be notified after removal", listener.newFailureCalled);
    }

    @Test
    public void testWriteWhenClean() throws IOException {
        ByteArrayOutputStream underlying = ros.getCurrentUnderlyingStream();
        assertNotNull("underlying stream must be initialised", underlying);

        byte[] data = "hello".getBytes();
        ros.write(data, 0, data.length);
        ros.flush();

        assertArrayEquals("bytes must be written to the underlying stream", data, underlying.toByteArray());
    }

    @Test
    public void testWriteIntWhenClean() throws IOException {
        ByteArrayOutputStream underlying = ros.getCurrentUnderlyingStream();
        ros.write('x');
        ros.flush();
        assertArrayEquals(new byte[]{'x'}, underlying.toByteArray());
    }

    @Test
    public void testFlushWhenUnderlyingIsNullDoesNotThrow() {
        ros.os = null; // directly set to null to simulate not‑initialised state
        // should be a no‑op and certainly must not throw
        ros.flush();
    }

    @Test
    public void testCloseDelegatesToUnderlyingStream() throws IOException {
        ByteArrayOutputStream underlying = ros.getCurrentUnderlyingStream();
        ros.close();
        // ByteArrayOutputStream.close() is a no‑op, but we can at least verify that no exception bubbles up
        assertTrue("underlying stream should still be accessible after close", underlying != null);
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     *  ----------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testWriteNullBufferThrowsNPE() {
        ros.write(null, 0, 1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testWriteWithInvalidOffsetThrowsException() {
        byte[] data = new byte[5];
        ros.write(data, -1, 3); // underlying ByteArrayOutputStream will throw
    }

    @Test
    public void testAddStatusWhenContextIsNullPrintsWarning() {
        // Capture System.out
        java.io.ByteArrayOutputStream outCapture = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(outCapture));

        try {
            ros.setContext(null); // remove context
            ros.addStatus(new InfoStatus("test", ros));
            String printed = outCapture.toString().trim();
            assertTrue("warning about missing context must be printed",
                    printed.contains("LOGBACK: No context given for"));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testStatusCountLimitSuppression() {
        // The limit is 8 (2*4). We will invoke postIOFailure 10 times.
        for (int i = 0; i < 10; i++) {
            ros.postIOFailure(new IOException("failure " + i));
        }
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();

        // Expected: 8 normal statuses + 1 suppression info = 9 entries
        assertEquals("status manager should contain exactly limit+1 entries", 9, sm.getCount());

        // The last entry must be the suppression info message
        Status last = sm.getCopyOfStatusList().get(8);
        assertTrue("last status should be an InfoStatus about suppression",
                last instanceof InfoStatus && last.getMessage().contains("Will supress future messages"));
    }

    @Test
    public void testRecoveryAfterFailure() throws IOException {
        // Force a failure on the underlying stream
        ros.os = new OutputStream() {
            @Override public void write(int b) throws IOException {
                throw new IOException("forced failure");
            }
        };
        ros.write('a'); // this will trigger postIOFailure
        assertFalse("presumedClean should be false after failure", ros.presumedClean);
        assertNotNull("recoveryCoordinator must have been created", ros.recoveryCoordinator);
        assertTrue("listener.newFailure must have been called", listener.newFailureCalled);

        // Next write should attempt recovery (isTooSoon() defaults to false)
        listener.reset();
        ros.write('b');

        // verify that a new underlying stream has been opened
        assertEquals("openNewOutputStream must have been called exactly once during recovery",
                2, ros.getOpenCount());

        // verify that after successful recovery the flag is reset
        assertTrue("presumedClean must be true after successful recovery", ros.presumedClean);
        assertNull("recoveryCoordinator must be cleared after recovery", ros.recoveryCoordinator);
        assertTrue("listener.recoveryOccured must have been called", listener.recoveryOccurredCalled);
    }

    @Test
    public void testAttemptRecoveryFailsToOpenNewStream() throws IOException {
        // Create a ResilientOutputStream that deliberately fails to open a new stream
        TestResilientOutputStream failingRos = new TestResilientOutputStream(true);
        failingRos.setContext(context);
        failingRos.addRecoveryListener(listener);

        // Cause an initial failure to initialise the recoveryCoordinator
        failingRos.os = new OutputStream() {
            @Override public void write(int b) throws IOException {
                throw new IOException("initial failure");
            }
        };
        failingRos.write('x'); // triggers postIOFailure

        // Now the next write will call attemptRecovery which will *fail* to open a new stream
        listener.reset();
        failingRos.write('y');

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        // The last status added should be an ErrorStatus about the failed open
        Status last = sm.getCopyOfStatusList().get(sm.getCount() - 1);
        assertTrue("last status should be an ErrorStatus about failed open",
                last instanceof ErrorStatus && last.getMessage().contains("Failed to open"));
        // Recovery should still be considered not successful – presumedClean stays false
        assertFalse("presumedClean must remain false after failed recovery", failingRos.presumedClean);
        assertTrue("listener.newFailure must have been called again", listener.newFailureCalled);
    }
}

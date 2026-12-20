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
import org.junit.Before;
import org.junit.After;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ResilientOutputStreamBaseTest {

    // -----------------------------------------------------------------
    // Simple concrete implementations of the library interfaces/classes
    // -----------------------------------------------------------------

    /** Minimal {@link StatusManager} that records added statuses. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override
        public void add(Status status) {
            list.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(list);
        }

        @Override
        public int getCount() {
            return list.size();
        }

        @Override
        public boolean add(StatusListener listener) {
            return false;
        }

        @Override
        public void remove(StatusListener listener) {
        }

        @Override
        public void clear() {
            list.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** Minimal {@link Context} implementation that only provides a {@link StatusManager}. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override
        public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }

        // -----------------------------------------------------------------
        // Methods from PropertyContainer (default methods are fine)
        // -----------------------------------------------------------------
        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }
    }

    /** Simple {@link RecoveryListener} that records callbacks. */
    static class SimpleRecoveryListener implements RecoveryListener {
        final List<String> events = new ArrayList<>();

        @Override
        public void newFailure(IOException e) {
            events.add("newFailure:" + e.getMessage());
        }

        @Override
        public void recoveryOccured() {
            events.add("recoveryOccured");
        }
    }

    /** OutputStream that can be toggled to throw IOException on write/flush. */
    static class ToggleableFailingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean failOnWrite = false;
        private boolean failOnFlush = false;

        void setFailOnWrite(boolean fail) {
            this.failOnWrite = fail;
        }

        void setFailOnFlush(boolean fail) {
            this.failOnFlush = fail;
        }

        @Override
        public void write(int b) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced write failure");
            }
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced write failure");
            }
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            if (failOnFlush) {
                throw new IOException("forced flush failure");
            }
            delegate.flush();
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }

    /** Concrete subclass of {@link ResilientOutputStreamBase} for testing purposes. */
    static class TestResilientOutputStream extends ResilientOutputStreamBase {
        private final String description;
        private final Supplier<OutputStream> supplier;

        TestResilientOutputStream(String description, Supplier<OutputStream> supplier) {
            this.description = description;
            this.supplier = supplier;
        }

        @Override
        String getDescription() {
            return description;
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            return supplier.get();
        }
    }

    // -----------------------------------------------------------------
    // Test fixtures
    // -----------------------------------------------------------------
    private SimpleContext context;
    private SimpleStatusManager statusManager;
    private ToggleableFailingOutputStream underlying;
    private TestResilientOutputStream ros;
    private SimpleRecoveryListener listener;

    @Before
    public void setUp() {
        context = new SimpleContext();
        statusManager = (SimpleStatusManager) context.getStatusManager();
        underlying = new ToggleableFailingOutputStream();
        ros = new TestResilientOutputStream("test-stream", () -> underlying);
        ros.setContext(context);
        ros.os = underlying; // set the initial working stream
        listener = new SimpleRecoveryListener();
        ros.addRecoveryListener(listener);
    }

    @After
    public void tearDown() throws IOException {
        ros.close();
    }

    // -----------------------------------------------------------------
    // 1. Normal write path – successful write
    // -----------------------------------------------------------------
    @Test
    public void testWriteSuccessResetsRecoveryState() throws IOException {
        // pre‑condition: no recoveryCoordinator, presumedClean true
        assertTrue(ros.presumedClean);
        assertNull(getRecoveryCoordinator());

        // write a single byte
        ros.write('A');

        // underlying stream should contain the byte
        assertArrayEquals(new byte[]{'A'}, underlying.toByteArray());

        // after successful write, there must be no recoveryCoordinator and statusCount reset
        assertNull(getRecoveryCoordinator());
        assertEquals(0, getStatusCount());

        // no recovery listener callback should have been fired
        assertTrue(listener.events.isEmpty());
    }

    // -----------------------------------------------------------------
    // 2. Write that throws IOException – postIOFailure logic
    // -----------------------------------------------------------------
    @Test
    public void testWriteFailureTriggersPostIOFailure() throws IOException {
        underlying.setFailOnWrite(true);

        ros.write('B'); // this will throw inside ResilientOutputStreamBase

        // after failure: presumedClean must be false, a RecoveryCoordinator created
        assertFalse(ros.presumedClean);
        assertNotNull(getRecoveryCoordinator());

        // a status of type ErrorStatus must have been added
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        Status first = statuses.get(0);
        assertTrue(first instanceof ErrorStatus);
        assertEquals("IO failure while writing to test-stream", first.getMessage());

        // listener must have received newFailure callback
        assertEquals(1, listener.events.size());
        assertTrue(listener.events.get(0).startsWith("newFailure:forced write failure"));
    }

    // -----------------------------------------------------------------
    // 3. attemptRecovery() – successful recovery
    // -----------------------------------------------------------------
    @Test
    public void testSuccessfulRecoveryClearsErrorStateAndNotifiesListener() throws IOException {
        // 1) cause a failure to establish error state
        underlying.setFailOnWrite(true);
        ros.write('X');
        assertFalse(ros.presumedClean);
        assertNotNull(getRecoveryCoordinator());

        // 2) make the underlying stream healthy again
        underlying.setFailOnWrite(false);

        // 3) invoke recovery directly
        ros.attemptRecovery();

        // after recovery: presumedClean true, recoveryCoordinator cleared
        assertTrue(ros.presumedClean);
        assertNull(getRecoveryCoordinator());

        // underlying stream should be the same (openNewOutputStream returns the same object)
        assertSame(underlying, ros.os);

        // listener must have been called for recoveryOccured
        assertEquals(2, listener.events.size());
        assertEquals("recoveryOccured", listener.events.get(1));

        // an InfoStatus about the recovery must have been added
        List<Status> statuses = statusManager.getCopyOfStatusList();
        boolean found = statuses.stream()
                .filter(s -> s instanceof InfoStatus)
                .anyMatch(s -> s.getMessage().contains("Recovered from IO failure"));
        assertTrue("Recovered info status not found", found);
    }

    // -----------------------------------------------------------------
    // 4. attemptRecovery() – failure to open new stream (status limit handling)
    // -----------------------------------------------------------------
    @Test
    public void testRecoveryFailureAddsErrorStatusAndRespectsLimit() throws IOException {
        // Simulate a failure opening a new stream by providing a supplier that throws
        TestResilientOutputStream failingRos = new TestResilientOutputStream(
                "failing-stream",
                () -> { throw new IOException("cannot open"); });

        failingRos.setContext(context);
        failingRos.os = underlying; // initial stream works
        failingRos.addRecoveryListener(listener);

        // cause a failure to get into error state
        underlying.setFailOnWrite(true);
        failingRos.write('Z');

        // now attempt recovery – openNewOutputStream will throw
        failingRos.attemptRecovery();

        // recoveryCoordinator should still be non‑null because we couldn't open a new stream
        assertNotNull(getRecoveryCoordinator(failingRos));

        // an ErrorStatus about the failed open must be present
        List<Status> statuses = statusManager.getCopyOfStatusList();
        boolean errorFound = statuses.stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to open"));
        assertTrue(errorFound);
    }

    // -----------------------------------------------------------------
    // 5. addStatusIfCountNotOverLimit – status suppression after limit
    // -----------------------------------------------------------------
    @Test
    public void testStatusSuppressionAfterLimitIsReached() {
        // STATUS_COUNT_LIMIT = 2 * 4 = 8
        final int LIMIT = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;

        // call the method LIMIT + 2 times (two extra to verify suppression)
        for (int i = 0; i < LIMIT + 2; i++) {
            ros.addStatusIfCountNotOverLimit(new InfoStatus("msg-" + i, ros));
        }

        // total statuses stored should be LIMIT + 1 (the extra suppression notice)
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(LIMIT + 1, stored.size());

        // the last stored status must be the suppression notice
        Status last = stored.get(stored.size() - 1);
        assertTrue(last instanceof InfoStatus);
        assertTrue(last.getMessage().contains("Will supress future messages"));
    }

    // -----------------------------------------------------------------
    // 6. addStatus when context is null – prints warning only once
    // -----------------------------------------------------------------
    @Test
    public void testAddStatusWithoutContextPrintsWarningOnce() {
        // detach context
        ros.setContext(null);

        // capture System.out
        java.io.PrintStream originalOut = System.out;
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(baos));

        try {
            ros.addStatus(new InfoStatus("first", ros));
            ros.addStatus(new InfoStatus("second", ros));
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString();
        // The warning line should appear exactly once
        int occurrences = output.split("LOGBACK: No context given for").length - 1;
        assertEquals(1, occurrences);
        assertTrue(output.contains("LOGBACK: No context given for"));
    }

    // -----------------------------------------------------------------
    // 7. add / remove RecoveryListener works as expected
    // -----------------------------------------------------------------
    @Test
    public void testAddAndRemoveRecoveryListener() throws IOException {
        SimpleRecoveryListener extra = new SimpleRecoveryListener();
        ros.addRecoveryListener(extra);

        // cause a failure
        underlying.setFailOnWrite(true);
        ros.write('Q');

        // both listeners should have received newFailure
        assertEquals(1, listener.events.size());
        assertEquals(1, extra.events.size());

        // remove the extra listener and trigger another failure
        ros.removeRecoveryListener(extra);
        ros.attemptRecovery(); // first attempt will try to recover (fails because underlying still fails)
        // cause another failure manually
        ros.postIOFailure(new IOException("second failure"));

        // extra listener should not receive the second newFailure
        assertEquals(1, extra.events.size()); // unchanged
        assertEquals(2, listener.events.size()); // original listener receives again
    }

    // -----------------------------------------------------------------
    // 8. flush behaves like write regarding error handling
    // -----------------------------------------------------------------
    @Test
    public void testFlushSuccessAndFailure() throws IOException {
        // successful flush
        ros.flush(); // no exception expected
        // make underlying flush fail
        underlying.setFailOnFlush(true);
        ros.flush(); // should trigger postIOFailure internally

        // verify failure state
        assertFalse(ros.presumedClean);
        assertNotNull(getRecoveryCoordinator());

        // status manager should contain an ErrorStatus about the flush failure
        boolean found = statusManager.getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("IO failure while writing to"));
        assertTrue(found);
    }

    // -----------------------------------------------------------------
    // Helper methods to access private fields via reflection
    // -----------------------------------------------------------------
    private RecoveryCoordinator getRecoveryCoordinator() {
        return getRecoveryCoordinator(ros);
    }

    private RecoveryCoordinator getRecoveryCoordinator(ResilientOutputStreamBase instance) {
        try {
            java.lang.reflect.Field f = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
            f.setAccessible(true);
            return (RecoveryCoordinator) f.get(instance);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private int getStatusCount() {
        try {
            java.lang.reflect.Field f = ResilientOutputStreamBase.class.getDeclaredField("statusCount");
            f.setAccessible(true);
            return (int) f.get(ros);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

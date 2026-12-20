package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ContextAwareImpl}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (basic behaviour)</li>
 *   <li>Edge‑cases such as setting a different Context, null Context, repeated
 *       calls to {@code addStatus} when no Context is supplied, and handling of
 *       null messages / throwables.</li>
 * </ul>
 *
 * Simple concrete implementations of {@link Context} and {@link StatusManager}
 * are provided inside the test class because the library supplies only interfaces.
 */
public class ContextAwareImplTest {

    /** Simple {@link StatusManager} that records added {@link Status} objects. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> added = new ArrayList<>();

        @Override
        public void add(Status status) {
            added.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return Collections.unmodifiableList(new ArrayList<>(added));
        }

        @Override public int getCount() { return added.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { added.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Simple {@link Context} that only supplies a {@link StatusManager}. */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // ----- the rest of the Context API is not needed for these tests -----
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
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

    // -------------------------------------------------------------------------
    // 1. List of public methods (extracted from ContextAwareImpl)
    // -------------------------------------------------------------------------
    // public void setContext(Context context)
    // public Context getContext()
    // public StatusManager getStatusManager()
    // public void addStatus(Status status)
    // public void addInfo(String msg)
    // public void addInfo(String msg, Throwable ex)
    // public void addWarn(String msg)
    // public void addWarn(String msg, Throwable ex)
    // public void addError(String msg)
    // public void addError(String msg, Throwable ex)

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testSetContextWhenInitiallyNull() {
        Object origin = new Object();
        ContextAwareImpl ca = new ContextAwareImpl(null, origin);
        TestContext ctx = new TestContext();

        ca.setContext(ctx);
        assertSame("Context should be set to the supplied instance", ctx, ca.getContext());
    }

    @Test
    public void testSetContextWhenSameInstanceIsRe‑set() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        // Re‑setting with the *same* instance must NOT throw.
        ca.setContext(ctx);
        assertSame("Context should remain the original instance", ctx, ca.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContextWhenDifferentInstanceIsProvided() {
        Object origin = new Object();
        TestContext ctx1 = new TestContext();
        TestContext ctx2 = new TestContext();

        ContextAwareImpl ca = new ContextAwareImpl(ctx1, origin);
        // Attempting to replace an already set context with a different one must fail.
        ca.setContext(ctx2);
    }

    @Test
    public void testGetStatusManagerReturnsNullWhenContextIsNull() {
        ContextAwareImpl ca = new ContextAwareImpl(null, new Object());
        assertNull("StatusManager should be null when Context is null", ca.getStatusManager());
    }

    @Test
    public void testAddStatusWithNullContextEmitsSingleWarning() {
        // Capture System.out
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            Object origin = new Object();
            ContextAwareImpl ca = new ContextAwareImpl(null, origin);
            Status dummy = new InfoStatus("msg", origin);

            // First call – warning should be printed
            ca.addStatus(dummy);
            String firstOutput = outContent.toString();
            assertTrue("First call should print a warning", firstOutput.contains("LOGBACK: No context given for"));

            // Reset capture buffer
            outContent.reset();

            // Second call – no additional warning
            ca.addStatus(dummy);
            String secondOutput = outContent.toString();
            assertEquals("Second call must not print another warning", "", secondOutput);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }

    @Test
    public void testAddStatusDelegatesToStatusManagerWhenContextIsPresent() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);
        InfoStatus status = new InfoStatus("hello", origin);

        ca.addStatus(status);
        List<Status> recorded = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, recorded.size());
        assertSame("Recorded status must be the one we added", status, recorded.get(0));
    }

    @Test
    public void testAddInfoCreatesInfoStatus() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        ca.addInfo("info message");
        List<Status> recorded = ctx.getStatusManager().getCopyOfStatusList();

        assertEquals(1, recorded.size());
        assertTrue("Recorded status must be an InfoStatus", recorded.get(0) instanceof InfoStatus);
        assertEquals("Message must match", "info message", recorded.get(0).getMessage());
        assertSame("Origin must be the one supplied to ContextAwareImpl", origin, recorded.get(0).getOrigin());
    }

    @Test
    public void testAddInfoWithThrowableCreatesInfoStatusWithThrowable() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);
        Throwable t = new RuntimeException("boom");

        ca.addInfo("info with ex", t);
        List<Status> recorded = ctx.getStatusManager().getCopyOfStatusList();

        assertEquals(1, recorded.size());
        Status s = recorded.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(t, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        ca.addWarn("warn message");
        List<Status> recorded = ctx.getStatusManager().getCopyOfStatusList();

        assertEquals(1, recorded.size());
        assertTrue(recorded.get(0) instanceof WarnStatus);
        assertEquals("warn message", recorded.get(0).getMessage());
    }

    @Test
    public void testAddWarnWithThrowableCreatesWarnStatusWithThrowable() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);
        Throwable t = new IllegalArgumentException("bad arg");

        ca.addWarn("warn with ex", t);
        List<Status> recorded = ctx.getStatusManager().getCopyOfStatusList();

        assertEquals(1, recorded.size());
        Status s = recorded.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(t, s.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        ca.addError("error message");
        List<Status> recorded = ctx.getStatusManager().getCopyOfStatusList();

        assertEquals(1, recorded.size());
        assertTrue(recorded.get(0) instanceof ErrorStatus);
        assertEquals("error message", recorded.get(0).getMessage());
    }

    @Test
    public void testAddErrorWithThrowableCreatesErrorStatusWithThrowable() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);
        Throwable t = new NullPointerException("null");

        ca.addError("error with ex", t);
        List<Status> recorded = ctx.getStatusManager().getCopyOfStatusList();

        assertEquals(1, recorded.size());
        Status s = recorded.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(t, s.getThrowable());
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case tests (null messages & null throwables)
    // -------------------------------------------------------------------------

    @Test
    public void testAddInfoWithNullMessage() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        ca.addInfo(null);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertNull("Message should be null when passed as null", s.getMessage());
    }

    @Test
    public void testAddWarnWithNullThrowable() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        ca.addWarn("msg", null);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertNull("Throwable should be null when passed as null", s.getThrowable());
    }

    @Test
    public void testAddErrorWithNullMessageAndThrowable() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        ca.addError(null, null);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertNull(s.getMessage());
        assertNull(s.getThrowable());
    }

    // -------------------------------------------------------------------------
    // 4. Behaviour when StatusManager itself is null (Context returns null)
    // -------------------------------------------------------------------------

    private static class ContextWithoutStatusManager implements Context {
        @Override public StatusManager getStatusManager() { return null; }

        // Remaining methods are no‑ops for the test.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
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

    @Test
    public void testAddInfoWhenContextHasNoStatusManagerDoesNotThrow() {
        Object origin = new Object();
        Context ctx = new ContextWithoutStatusManager();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        // Should simply return without NPE even though the manager is null.
        ca.addInfo("msg");
        // No assertion – test passes if no exception is thrown.
    }

    // -------------------------------------------------------------------------
    // 5. Verify that getStatusManager() returns the same instance held by Context
    // -------------------------------------------------------------------------

    @Test
    public void testGetStatusManagerReturnsContextStatusManager() {
        Object origin = new Object();
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        assertSame("getStatusManager must delegate to the Context's manager",
                ctx.getStatusManager(),
                ca.getStatusManager());
    }
}

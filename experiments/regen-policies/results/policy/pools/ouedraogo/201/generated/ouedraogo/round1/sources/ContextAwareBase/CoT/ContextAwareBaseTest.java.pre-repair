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
import java.util.List;

import static org.junit.Assert.*;

public class ContextAwareBaseTest {

    /* -------------------------------------------------
     *  Helper test doubles
     * ------------------------------------------------- */

    /** Minimal {@link StatusManager} that records added statuses. */
    private static class TestStatusManager implements StatusManager {
        final List<Status> added = new ArrayList<>();

        @Override
        public void add(Status status) {
            added.add(status);
        }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(added); }
        @Override public int getCount() { return added.size(); }
        @Override public boolean add(ch.qos.logback.core.status.StatusListener listener) { return false; }
        @Override public void remove(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void clear() { added.clear(); }
        @Override public List<ch.qos.logback.core.status.StatusListener> getCopyOfStatusListenerList() { return null; }
    }

    /** Minimal {@link Context} that only supplies a {@link StatusManager}. */
    private static class TestContext implements Context {
        private final TestStatusManager sm = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }

        // The remaining methods are not needed for the tests – they throw
        // UnsupportedOperationException to make any unexpected call obvious.
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { throw new UnsupportedOperationException(); }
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

    /* -------------------------------------------------
     *  Public methods of ContextAwareBase (extracted)
     * ------------------------------------------------- */
    // 1) ContextAwareBase()
    // 2) ContextAwareBase(ContextAware declaredOrigin)
    // 3) void setContext(Context context)
    // 4) Context getContext()
    // 5) StatusManager getStatusManager()
    // 6) void addStatus(Status status)
    // 7) void addInfo(String msg)
    // 8) void addInfo(String msg, Throwable ex)
    // 9) void addWarn(String msg)
    // 10) void addWarn(String msg, Throwable ex)
    // 11) void addError(String msg)
    // 12) void addError(String msg, Throwable ex)

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testSetContextFirstTime() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        assertSame("Context should be stored after first setContext()", ctx, cab.getContext());
    }

    @Test
    public void testSetContextSecondTimeSameInstance() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        // second call with the same instance must be a no‑op, not an exception
        cab.setContext(ctx);
        assertSame(ctx, cab.getContext());
    }

    @Test
    public void testSetContextSecondTimeDifferentInstanceThrows() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx1 = new TestContext();
        TestContext ctx2 = new TestContext();

        cab.setContext(ctx1);
        try {
            cab.setContext(ctx2);
            fail("Expected IllegalStateException when setting a different Context");
        } catch (IllegalStateException e) {
            assertEquals("Context has been already set", e.getMessage());
        }
    }

    @Test
    public void testSetContextWithNull() {
        ContextAwareBase cab = new ContextAwareBase();
        cab.setContext(null); // allowed – context stays null
        assertNull(cab.getContext());
    }

    @Test
    public void testGetStatusManagerWhenNoContext() {
        ContextAwareBase cab = new ContextAwareBase();
        assertNull("StatusManager should be null when no context is set", cab.getStatusManager());
    }

    @Test
    public void testGetStatusManagerWithContext() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        assertSame("Should delegate to Context#getStatusManager()", ctx.getStatusManager(), cab.getStatusManager());
    }

    @Test
    public void testAddStatusWithNoContextDoesNotThrow() {
        ContextAwareBase cab = new ContextAwareBase();
        // use a dummy status – the concrete class does not matter for this test
        Status dummy = new InfoStatus("dummy", cab);
        cab.addStatus(dummy); // should simply return without NPE
    }

    @Test
    public void testAddStatusWithContextForwardsToStatusManager() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        Status status = new WarnStatus("warn message", cab);
        cab.addStatus(status);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        assertSame(status, sm.added.get(0));
    }

    @Test
    public void testAddInfoCreatesInfoStatus() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        cab.addInfo("information");
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();

        assertEquals(1, sm.added.size());
        Status stored = sm.added.get(0);
        assertTrue(stored instanceof InfoStatus);
        assertEquals("information", stored.getMessage());
        assertSame(cab, stored.getOrigin());
    }

    @Test
    public void testAddInfoWithThrowable() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        Throwable t = new RuntimeException("boom");
        cab.addInfo("msg with ex", t);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();

        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("msg with ex", s.getMessage());
        assertSame(t, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        cab.addWarn("warning");
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();

        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warning", s.getMessage());
    }

    @Test
    public void testAddWarnWithThrowable() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        Throwable t = new IllegalArgumentException("bad");
        cab.addWarn("warn with ex", t);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();

        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(t, s.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        cab.addError("error happened");
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();

        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error happened", s.getMessage());
    }

    @Test
    public void testAddErrorWithThrowable() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        Throwable t = new NullPointerException("null");
        cab.addError("error with ex", t);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();

        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(t, s.getThrowable());
    }

    /* -------------------------------------------------
     *  Edge‑case & exception tests
     * ------------------------------------------------- */

    @Test
    public void testAddStatusNullWithContextStoresNull() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        cab.addStatus(null); // our TestStatusManager will accept null
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        assertNull(sm.added.get(0));
    }

    @Test
    public void testAddInfoNullMessage() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        cab.addInfo(null);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof InfoStatus);
        assertNull(s.getMessage());
    }

    @Test
    public void testAddInfoNullThrowable() {
        ContextAwareBase cab = new ContextAwareBase();
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        cab.addInfo("msg", null);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.added.size());
        Status s = sm.added.get(0);
        assertTrue(s instanceof InfoStatus);
        assertNull(s.getThrowable());
    }

    @Test
    public void testNoContextWarningPrintedOnlyOnce() {
        ContextAwareBase cab = new ContextAwareBase();

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            cab.addInfo("first without context");
            cab.addInfo("second without context");
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString();
        // The warning should appear exactly once
        int occurrences = output.split("LOGBACK: No context given for").length - 1;
        assertEquals("Warning about missing context should be printed only once", 1, occurrences);
    }

    @Test
    public void testConstructorWithDeclaredOrigin() {
        // Use a dummy ContextAware as declared origin
        ContextAware dummyOrigin = new ContextAwareBase();
        ContextAwareBase cab = new ContextAwareBase(dummyOrigin);
        // The protected getDeclaredOrigin() returns the object passed to the ctor
        // We cannot call it directly, but we can verify that a status created by the instance
        // carries the declared origin.
        TestContext ctx = new TestContext();
        cab.setContext(ctx);
        cab.addInfo("test");
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        Status s = sm.added.get(0);
        assertSame("Declared origin should be the object supplied to ctor", dummyOrigin, s.getOrigin());
    }
}

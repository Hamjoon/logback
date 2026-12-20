package ch.qos.logback.core.spi;
import ch.qos.logback.core.status.StatusListener;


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
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextAwareImplTest {

    /** --------------------------------------------------------------------
     *  Minimal test doubles for Context and StatusManager.
     *  ----------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override
        public int getCount() {
            return statusList.size();
        }

        // The remaining methods are not needed for the current tests.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statusList.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // All other methods are irrelevant for the tests – they throw
        // UnsupportedOperationException to make any accidental use obvious.
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { throw new UnsupportedOperationException(); }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** --------------------------------------------------------------------
     *  1.  setContext / getContext tests
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetContextWhenNull_thenAssigns() {
        ContextAwareImpl ca = new ContextAwareImpl(null, "origin");
        assertNull("initial context must be null", ca.getContext());

        Context ctx = new TestContext();
        ca.setContext(ctx);
        assertSame("context should be set to the supplied instance", ctx, ca.getContext());
    }

    @Test
    public void testSetContextSameInstanceDoesNotThrow() {
        Context ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");
        // calling setContext with the exact same instance must be a no‑op
        ca.setContext(ctx);
        assertSame(ctx, ca.getContext());
    }

    @Test
    public void testSetContextDifferentInstanceThrowsIllegalStateException() {
        Context ctx1 = new TestContext();
        Context ctx2 = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx1, "origin");

        try {
            ca.setContext(ctx2);
            fail("Expected IllegalStateException because context was already set to a different instance");
        } catch (IllegalStateException ise) {
            assertEquals("Context has been already set", ise.getMessage());
        }
    }

    /** --------------------------------------------------------------------
     *  2.  getStatusManager tests
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetStatusManagerReturnsNullWhenNoContext() {
        ContextAwareImpl ca = new ContextAwareImpl(null, "origin");
        assertNull("StatusManager must be null when context is null", ca.getStatusManager());
    }

    @Test
    public void testGetStatusManagerReturnsContextStatusManager() {
        TestContext ctx = new TestContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");
        assertSame("Should return the StatusManager supplied by the Context",
                ctx.getStatusManager(),
                ca.getStatusManager());
    }

    /** --------------------------------------------------------------------
     *  3.  addStatus edge‑case (null context) – warning printed only once
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddStatusWithNullContextPrintsWarningOnlyFirstTime() {
        ContextAwareImpl ca = new ContextAwareImpl(null, "origin");

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ca.addStatus(new InfoStatus("first", ca));
            ca.addStatus(new InfoStatus("second", ca));
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString();
        // The warning text is defined in the source code.
        String expected = "LOGBACK: No context given for " + ca;
        // It must appear exactly once.
        assertEquals("Warning must be printed only once", 1,
                countOccurrences(output, expected));
    }

    private int countOccurrences(String text, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = text.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }

    /** --------------------------------------------------------------------
     *  4.  addInfo / addWarn / addError basic functionality
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddInfoCreatesInfoStatusWithCorrectOriginAndMessage() {
        TestContext ctx = new TestContext();
        Object origin = new Object();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        ca.addInfo("simple message");

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue("Status must be an InfoStatus", s instanceof InfoStatus);
        assertEquals("simple message", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull("Throwable should be null", s.getThrowable());
    }

    @Test
    public void testAddInfoWithThrowablePreservesThrowable() {
        TestContext ctx = new TestContext();
        Object origin = new Object();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);
        Throwable t = new RuntimeException("boom");

        ca.addInfo("msg with ex", t);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertSame(t, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        TestContext ctx = new TestContext();
        Object origin = "myOrigin";
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        ca.addWarn("warn message");

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn message", s.getMessage());
        assertSame(origin, s.getOrigin());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        TestContext ctx = new TestContext();
        Object origin = Integer.valueOf(42);
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);
        Throwable ex = new IllegalArgumentException("bad arg");

        ca.addError("error occurred", ex);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error occurred", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    /** --------------------------------------------------------------------
     *  5.  Edge cases – null messages and null throwables
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddInfoWithNullMessageAndNullThrowable() {
        TestContext ctx = new TestContext();
        Object origin = "origin";
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        ca.addInfo(null, null);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertNull(s.getMessage());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddWarnWithNullMessageAndException() {
        TestContext ctx = new TestContext();
        Object origin = "origin";
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);
        Throwable ex = new Exception("null msg test");

        ca.addWarn(null, ex);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertNull(s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddErrorWithNullMessageAndException() {
        TestContext ctx = new TestContext();
        Object origin = "origin";
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);
        Throwable ex = new Exception("null msg");

        ca.addError(null, ex);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertNull(s.getMessage());
        assertSame(ex, s.getThrowable());
    }

}

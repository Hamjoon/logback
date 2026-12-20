package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextAwareImplTest {

    /* -------------------------------------------------------------
     *  Simple stub implementations required for the tests.
     *  They are deliberately minimal – only the behaviour needed by
     *  ContextAwareImpl is provided.
     * ------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that records added {@link Status} objects. */
    static class SimpleStatusManager implements StatusManager {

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

        // The remaining methods are not needed for the tests – provide
        // harmless default implementations.
        @Override public boolean add(ch.qos.logback.core.status.StatusListener listener) { return false; }
        @Override public void remove(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void clear() { statusList.clear(); }
        @Override public List<ch.qos.logback.core.status.StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} that returns a {@link SimpleStatusManager}. */
    static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // Stub implementations for the rest of the Context contract.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* -------------------------------------------------------------
     *  1. Extraction of public methods (for reference)
     *
     *  public void setContext(Context context)
     *  public Context getContext()
     *  public StatusManager getStatusManager()
     *  public void addStatus(Status status)
     *  public void addInfo(String msg)
     *  public void addInfo(String msg, Throwable ex)
     *  public void addWarn(String msg)
     *  public void addWarn(String msg, Throwable ex)
     *  public void addError(String msg)
     *  public void addError(String msg, Throwable ex)
     * ------------------------------------------------------------- */

    /* -------------------------------------------------------------
     *  2. Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testSetAndGetContext() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(null, "origin");
        ca.setContext(ctx);
        assertSame("Context should be the one that was set", ctx, ca.getContext());
    }

    @Test
    public void testSetContextIdempotentWhenSameInstance() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");
        // Setting the same instance again must *not* throw.
        ca.setContext(ctx);
        assertSame(ctx, ca.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContextDifferentInstanceThrows() {
        SimpleContext ctx1 = new SimpleContext();
        SimpleContext ctx2 = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx1, "origin");
        // Attempt to replace the already set context with a different one.
        ca.setContext(ctx2);
    }

    @Test
    public void testGetStatusManagerWhenContextIsNull() {
        ContextAwareImpl ca = new ContextAwareImpl(null, "origin");
        assertNull("StatusManager must be null when no Context is supplied", ca.getStatusManager());
    }

    @Test
    public void testGetStatusManagerWhenContextIsPresent() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");
        assertNotNull("StatusManager should be obtained from the Context", ca.getStatusManager());
        assertSame("Returned StatusManager must be the one provided by the Context",
                ctx.getStatusManager(), ca.getStatusManager());
    }

    @Test
    public void testAddStatusWithNullContextPrintsWarningOnlyOnce() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ContextAwareImpl ca = new ContextAwareImpl(null, "origin");
            // First call – should print a warning
            ca.addInfo("first message");
            String outputAfterFirst = baos.toString();
            assertTrue("Warning should be printed on first use without context",
                    outputAfterFirst.contains("LOGBACK: No context given for"));

            // Reset the buffer and call again – no further warning expected
            baos.reset();
            ca.addInfo("second message");
            String outputAfterSecond = baos.toString();
            assertEquals("No additional warning should be printed on subsequent calls", "", outputAfterSecond);
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testAddStatusDelegatesToStatusManager() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");
        InfoStatus info = new InfoStatus("test", "origin");
        ca.addStatus(info);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals("Exactly one status should have been added", 1, sm.getCount());
        assertSame("The added status must be the same instance passed to addStatus",
                info, sm.getCopyOfStatusList().get(0));
    }

    /* -------------------------------------------------------------
     *  3. Tests for addInfo / addWarn / addError variants
     * ------------------------------------------------------------- */

    @Test
    public void testAddInfoCreatesInfoStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "myOrigin");
        ca.addInfo("info message");
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        assertTrue(list.get(0) instanceof InfoStatus);
        assertEquals("info message", list.get(0).getMessage());
        assertEquals("myOrigin", list.get(0).getOrigin());
        assertNull(list.get(0).getThrowable());
    }

    @Test
    public void testAddInfoWithThrowableCreatesInfoStatusWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, this);
        RuntimeException ex = new RuntimeException("boom");
        ca.addInfo("msg with ex", ex);
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertSame(ex, s.getThrowable());
        assertEquals(this, s.getOrigin());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "originObj");
        ca.addWarn("warn message");
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        assertTrue(list.get(0) instanceof WarnStatus);
        assertEquals("warn message", list.get(0).getMessage());
        assertEquals("originObj", list.get(0).getOrigin());
    }

    @Test
    public void testAddWarnWithThrowableCreatesWarnStatusWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, null);
        IllegalStateException ex = new IllegalStateException("state");
        ca.addWarn("warn with ex", ex);
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertSame(ex, s.getThrowable());
        assertNull(s.getOrigin()); // origin was null
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "originX");
        ca.addError("error occurred");
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        assertTrue(list.get(0) instanceof ErrorStatus);
        assertEquals("error occurred", list.get(0).getMessage());
        assertEquals("originX", list.get(0).getOrigin());
    }

    @Test
    public void testAddErrorWithThrowableCreatesErrorStatusWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, new Object());
        NullPointerException npe = new NullPointerException("null");
        ca.addError("null pointer", npe);
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertSame(npe, s.getThrowable());
        assertEquals(ca.getClass(), s.getOrigin().getClass()); // origin is the ContextAwareImpl instance
    }

    /* -------------------------------------------------------------
     *  4. Edge‑case tests (null messages, null throwable, multiple adds)
     * ------------------------------------------------------------- */

    @Test
    public void testAddInfoWithNullMessage() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");
        ca.addInfo(null);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertNull("Message may be null", s.getMessage());
    }

    @Test
    public void testAddErrorWithNullThrowable() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");
        ca.addError("msg", null);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertNull("Throwable may be null", s.getThrowable());
    }

    @Test
    public void testMultipleStatusAddsAccumulateInManager() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");
        ca.addInfo("first");
        ca.addWarn("second");
        ca.addError("third");
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Three statuses should be stored", 3, list.size());
        assertTrue(list.get(0) instanceof InfoStatus);
        assertTrue(list.get(1) instanceof WarnStatus);
        assertTrue(list.get(2) instanceof ErrorStatus);
    }

    @Test
    public void testAddStatusWhenContextHasNullStatusManagerDoesNothing() {
        // Context that deliberately returns null for getStatusManager()
        Context nullSmContext = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0L; }
            @Override public Object getConfigurationLock() { return new Object(); }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };

        ContextAwareImpl ca = new ContextAwareImpl(nullSmContext, "origin");
        // No exception must be thrown even though the manager is null
        ca.addInfo("msg");
        // Since the manager is null, nothing is recorded – we simply verify that no NPE occurs.
    }
}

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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ContextAwareBaseTest {

    /**
     * Simple {@link Context} implementation used only for the tests.
     */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining methods of Context are not needed for the tests.
        // They are implemented with minimal stubs or throw
        // UnsupportedOperationException to make any accidental usage obvious.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Simple {@link StatusManager} implementation that just records the
     * {@link Status} objects it receives.
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) { /* no‑op */ }
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /**
     * Subclass that makes the protected {@code getDeclaredOrigin()} method
     * public so that it can be verified in tests.
     */
    private static class ExposedContextAwareBase extends ContextAwareBase {
        public ExposedContextAwareBase() { super(); }
        public ExposedContextAwareBase(ContextAware declaredOrigin) { super(declaredOrigin); }
        public Object getDeclaredOriginPublic() {
            return super.getDeclaredOrigin();
        }
    }

    // -----------------------------------------------------------------
    // 1.  Public method list (extracted from the source)
    // -----------------------------------------------------------------
    // ContextAwareBase()
    // ContextAwareBase(ContextAware declaredOrigin)
    // void setContext(Context context)
    // Context getContext()
    // StatusManager getStatusManager()
    // void addStatus(Status status)
    // void addInfo(String msg)
    // void addInfo(String msg, Throwable ex)
    // void addWarn(String msg)
    // void addWarn(String msg, Throwable ex)
    // void addError(String msg)
    // void addError(String msg, Throwable ex)

    // -----------------------------------------------------------------
    // 2.  Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testSetContextFirstTime() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        assertSame("Context should be set to the supplied instance", ctx, base.getContext());
    }

    @Test
    public void testSetContextSameInstanceTwiceIsAllowed() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        // second call with the *same* instance must NOT throw
        base.setContext(ctx);
        assertSame(ctx, base.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContextDifferentInstanceThrows() {
        ContextAwareBase base = new ContextAwareBase();
        base.setContext(new SimpleContext());
        // different (non‑null) context -> IllegalStateException
        base.setContext(new SimpleContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContextNullWhenAlreadySetThrows() {
        ContextAwareBase base = new ContextAwareBase();
        base.setContext(new SimpleContext());
        // passing null now is a different reference (null) -> exception
        base.setContext(null);
    }

    @Test
    public void testGetStatusManagerWhenNoContext() {
        ContextAwareBase base = new ContextAwareBase();
        assertNull("StatusManager must be null when no context is associated", base.getStatusManager());
    }

    @Test
    public void testAddStatusWithoutContextPrintsWarningOnlyOnce() {
        ContextAwareBase base = new ContextAwareBase();

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            base.addStatus(new InfoStatus("first", base));
            base.addStatus(new InfoStatus("second", base));
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString();
        // The warning message should appear exactly once
        String expected = "LOGBACK: No context given for " + base;
        assertTrue("Warning should be printed", output.contains(expected));
        // ensure it is not printed twice
        assertEquals("Warning must appear only once",
                1,
                output.split(expected, -1).length - 1);
    }

    @Test
    public void testAddStatusWithContextAddsToManager() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        InfoStatus status = new InfoStatus("test‑msg", base);
        base.addStatus(status);

        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertSame(status, stored.get(0));
    }

    @Test
    public void testAddInfoCreatesInfoStatus() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        base.addInfo("hello world");

        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertTrue(stored.get(0) instanceof InfoStatus);
        assertEquals("hello world", stored.get(0).getMessage());
        assertSame(base, stored.get(0).getOrigin());
    }

    @Test
    public void testAddInfoWithThrowableCreatesInfoStatusWithThrowable() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        Throwable t = new RuntimeException("boom");

        base.addInfo("msg with ex", t);

        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("msg with ex", s.getMessage());
        assertSame(t, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        base.addWarn("warn‑msg");

        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertTrue(stored.get(0) instanceof WarnStatus);
        assertEquals("warn‑msg", stored.get(0).getMessage());
    }

    @Test
    public void testAddWarnWithThrowableCreatesWarnStatusWithThrowable() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        Throwable t = new IllegalArgumentException("bad arg");

        base.addWarn("warn‑msg", t);

        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(t, s.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        base.addError("error‑msg");

        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertTrue(stored.get(0) instanceof ErrorStatus);
        assertEquals("error‑msg", stored.get(0).getMessage());
    }

    @Test
    public void testAddErrorWithThrowableCreatesErrorStatusWithThrowable() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        Throwable t = new NullPointerException("null");

        base.addError("error‑msg", t);

        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(t, s.getThrowable());
    }

    @Test
    public void testDeclaredOriginIsThisWhenUsingDefaultConstructor() {
        ExposedContextAwareBase base = new ExposedContextAwareBase();
        assertSame("Declared origin should be the instance itself", base, base.getDeclaredOriginPublic());
    }

    @Test
    public void testDeclaredOriginIsPassedObjectWhenUsingOriginConstructor() {
        ContextAware dummyOrigin = new ContextAwareBase(); // any ContextAware
        ExposedContextAwareBase base = new ExposedContextAwareBase(dummyOrigin);
        assertSame("Declared origin must be the object supplied to the constructor",
                dummyOrigin,
                base.getDeclaredOriginPublic());
    }

    @Test
    public void testAddInfoWithNullMessageDoesNotThrow() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        // Null message is allowed – the status object will just hold null.
        base.addInfo(null);

        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertNull(stored.get(0).getMessage());
    }

    @Test
    public void testAddInfoWithNullThrowableDoesNotThrow() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);

        base.addInfo("msg", null);

        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertNull(stored.get(0).getThrowable());
    }
}

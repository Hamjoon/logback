package ch.qos.logback.core.spi;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.After;
import org.junit.Before;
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

    /* --------------------------------------------------------------
     * Simple concrete implementations required for the tests
     * -------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {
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

        @Override
        public boolean add(StatusListener listener) {
            // not needed for tests
            return false;
        }

        @Override
        public void remove(StatusListener listener) {
            // not needed for tests
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining methods are not used by ContextAwareBase; they are
        // implemented only to satisfy the interface contract.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    // Helper subclass to expose the protected getDeclaredOrigin() method
    private static class TestableContextAwareBase extends ContextAwareBase {
        public TestableContextAwareBase() { super(); }
        public TestableContextAwareBase(ContextAware declaredOrigin) { super(declaredOrigin); }
        public Object exposeDeclaredOrigin() {
            return getDeclaredOrigin();
        }
    }

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @Before
    public void setUpStreams() {
        originalOut = System.out;
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    /* --------------------------------------------------------------
     * 1. Tests for setContext / getContext
     * -------------------------------------------------------------- */
    @Test
    public void testSetContextFirstTime() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        assertSame("Context should be stored after first set", ctx, base.getContext());
    }

    @Test
    public void testSetContextSameInstanceDoesNotThrow() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        // second call with the same instance must be a no‑op, not an exception
        base.setContext(ctx);
        assertSame(ctx, base.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContextDifferentInstanceThrows() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx1 = new SimpleContext();
        SimpleContext ctx2 = new SimpleContext();
        base.setContext(ctx1);
        // different instance after the first set must raise IllegalStateException
        base.setContext(ctx2);
    }

    /* --------------------------------------------------------------
     * 2. Tests for getStatusManager()
     * -------------------------------------------------------------- */
    @Test
    public void testGetStatusManagerWhenNoContext() {
        ContextAwareBase base = new ContextAwareBase();
        assertNull("StatusManager should be null when context is not set", base.getStatusManager());
    }

    @Test
    public void testGetStatusManagerWhenContextSet() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        assertSame("Should return the StatusManager supplied by the Context",
                ctx.getStatusManager(), base.getStatusManager());
    }

    /* --------------------------------------------------------------
     * 3. Tests for addStatus()
     * -------------------------------------------------------------- */
    @Test
    public void testAddStatusNoContextFirstTimePrintsWarning() {
        ContextAwareBase base = new ContextAwareBase();
        base.addStatus(new InfoStatus("msg", base));
        String output = outContent.toString().trim();
        assertTrue("Should print a warning about missing context", output.contains("LOGBACK: No context given for"));
    }

    @Test
    public void testAddStatusNoContextSubsequentCallsDoNotPrint() {
        ContextAwareBase base = new ContextAwareBase();
        // first call – prints
        base.addStatus(new InfoStatus("first", base));
        outContent.reset();
        // second call – should NOT print
        base.addStatus(new InfoStatus("second", base));
        assertEquals("No additional warning should be printed on subsequent calls", "", outContent.toString().trim());
    }

    @Test
    public void testAddStatusWithContextAddsToStatusManager() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        InfoStatus status = new InfoStatus("hello", base);
        base.addStatus(status);
        List<Status> stored = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertSame("Stored status must be the one supplied", status, stored.get(0));
    }

    @Test
    public void testAddStatusWithContextHavingNullStatusManagerDoesNothing() {
        // Context whose getStatusManager returns null
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0L; }
            @Override public Object getConfigurationLock() { return null; }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };
        ContextAwareBase base = new ContextAwareBase();
        base.setContext(ctx);
        base.addInfo("msg"); // should not throw NPE
        // nothing to assert – test passes if no exception is thrown
    }

    /* --------------------------------------------------------------
     * 4. Tests for addInfo / addWarn / addError (message only)
     * -------------------------------------------------------------- */
    @Test
    public void testAddInfoCreatesInfoStatusWithCorrectOrigin() {
        TestableContextAwareBase base = new TestableContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        String msg = "information";
        base.addInfo(msg);
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame(base.exposeDeclaredOrigin(), s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddInfoWithThrowableStoresThrowable() {
        TestableContextAwareBase base = new TestableContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        String msg = "info with exception";
        RuntimeException ex = new RuntimeException("boom");
        base.addInfo(msg, ex);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        TestableContextAwareBase base = new TestableContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        String msg = "warn message";
        base.addWarn(msg);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(base.exposeDeclaredOrigin(), s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddWarnWithThrowable() {
        TestableContextAwareBase base = new TestableContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        RuntimeException ex = new RuntimeException("warn ex");
        base.addWarn("warn with ex", ex);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        TestableContextAwareBase base = new TestableContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        String msg = "error occurred";
        base.addError(msg);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(base.exposeDeclaredOrigin(), s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddErrorWithThrowable() {
        TestableContextAwareBase base = new TestableContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        base.addError("error with ex", ex);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertSame(ex, s.getThrowable());
    }

    /* --------------------------------------------------------------
     * 5. Tests for declared origin handling
     * -------------------------------------------------------------- */
    @Test
    public void testDeclaredOriginDefaultIsThis() {
        TestableContextAwareBase base = new TestableContextAwareBase();
        assertSame("When constructed without argument, declared origin must be this",
                base, base.exposeDeclaredOrigin());
    }

    @Test
    public void testDeclaredOriginFromConstructor() {
        ContextAware dummy = new ContextAwareBase(); // any ContextAware instance
        TestableContextAwareBase base = new TestableContextAwareBase(dummy);
        assertSame("Declared origin should be the object passed to the constructor",
                dummy, base.exposeDeclaredOrigin());
    }

    /* --------------------------------------------------------------
     * 6. Edge case: null message handling (should not throw)
     * -------------------------------------------------------------- */
    @Test
    public void testAddInfoWithNullMessage() {
        TestableContextAwareBase base = new TestableContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        base.addInfo(null);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertNull(s.getMessage());
    }

    @Test
    public void testAddWarnWithNullMessage() {
        TestableContextAwareBase base = new TestableContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        base.addWarn(null);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertNull(s.getMessage());
    }

    @Test
    public void testAddErrorWithNullMessage() {
        TestableContextAwareBase base = new TestableContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        base.addError(null);
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertNull(s.getMessage());
    }
}

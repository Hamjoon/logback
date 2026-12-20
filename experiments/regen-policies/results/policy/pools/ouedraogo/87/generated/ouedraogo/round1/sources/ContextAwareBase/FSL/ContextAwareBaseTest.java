package ch.qos.logback.core.spi;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for {@link ContextAwareBase}.
 *
 * The tests use tiny concrete implementations of {@link Context} and
 * {@link StatusManager} created solely for the purpose of exercising the
 * behaviour of {@code ContextAwareBase}. No external mocking frameworks are used,
 * complying with the requirement to construct real objects through the
 * constructors or factory methods shown in the supplied API.
 */
public class ContextAwareBaseTest {

    /** Simple {@link StatusManager} implementation that records added statuses. */
    private static class SimpleStatusManager implements StatusManager {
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

        // The remaining methods are not needed for the tests; provide trivial stubs.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(); }
    }

    /** Minimal {@link Context} implementation exposing a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // All other methods are irrelevant for the current test suite.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Dummy {@link ContextAware} implementation used as a custom declared origin. */
    private static class DummyOrigin implements ContextAware {
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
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

    /* --------------------------------------------------- *
     *  Tests for context handling (set/get)               *
     * --------------------------------------------------- */

    @Test
    public void testSetAndGetContext_FirstTime() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();

        base.setContext(ctx);
        assertSame("Context should be stored after first setContext call", ctx, base.getContext());
    }

    @Test
    public void testSetContext_SameInstanceTwice_NoException() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();

        base.setContext(ctx);
        // second call with the *same* instance must be a no‑op, not an exception
        base.setContext(ctx);
        assertSame(ctx, base.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContext_DifferentInstance_Throws() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx1 = new SimpleContext();
        SimpleContext ctx2 = new SimpleContext();

        base.setContext(ctx1);
        // Attempting to replace the existing context with another instance must fail
        base.setContext(ctx2);
    }

    @Test
    public void testGetStatusManager_NoContext_ReturnsNull() {
        ContextAwareBase base = new ContextAwareBase();
        assertNull("When no context is set, getStatusManager should return null", base.getStatusManager());
    }

    @Test
    public void testGetStatusManager_WithContext_ReturnsManager() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        assertSame("Should return the StatusManager supplied by the Context",
                ctx.getStatusManager(),
                base.getStatusManager());
    }

    /* --------------------------------------------------- *
     *  Tests for addStatus (direct)                       *
     * --------------------------------------------------- */

    @Test
    public void testAddStatus_NoContext_EmitsSingleWarning() {
        ContextAwareBase base = new ContextAwareBase();

        // First call – warning expected
        base.addStatus(new InfoStatus("first", base));
        String firstOutput = outContent.toString();
        assertTrue("First call should print a warning about missing context",
                firstOutput.contains("LOGBACK: No context given for"));

        // Reset captured output
        outContent.reset();

        // Second call – no additional warning
        base.addStatus(new InfoStatus("second", base));
        String secondOutput = outContent.toString();
        assertEquals("Second call should not print another warning", "", secondOutput);
    }

    @Test
    public void testAddStatus_WithContext_ForwardsToStatusManager() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        InfoStatus status = new InfoStatus("hello world", base);
        base.addStatus(status);

        assertEquals("StatusManager should contain exactly one status", 1, sm.getCount());
        assertSame("The stored status must be the same instance passed to addStatus",
                status,
                sm.getCopyOfStatusList().get(0));
    }

    @Test
    public void testAddStatus_WithContext_AndNullStatusManager_NoException() {
        // Context whose getStatusManager returns null
        Context ctxWithNullSM = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            // remaining methods are irrelevant for this test
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0L; }
            @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
            @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };

        ContextAwareBase base = new ContextAwareBase();
        base.setContext(ctxWithNullSM);
        // Should not throw NPE even though StatusManager is null
        base.addStatus(new InfoStatus("msg", base));
    }

    /* --------------------------------------------------- *
     *  Tests for convenience methods (addInfo, addWarn, *
     *  addError)                                          *
     * --------------------------------------------------- */

    @Test
    public void testAddInfo_CreatesInfoStatus_WithCorrectOriginAndMessage() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        String message = "information message";
        base.addInfo(message);

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue("Stored status must be an InfoStatus", stored instanceof InfoStatus);
        assertEquals(message, stored.getMessage());
        assertSame("Origin must be the ContextAwareBase instance itself", base, stored.getOrigin());
        assertNull("No throwable should be attached", stored.getThrowable());
    }

    @Test
    public void testAddInfo_WithThrowable() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        String msg = "info with exception";
        RuntimeException ex = new RuntimeException("boom");
        base.addInfo(msg, ex);

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof InfoStatus);
        assertEquals(msg, stored.getMessage());
        assertSame(ex, stored.getThrowable());
    }

    @Test
    public void testAddWarn_CreatesWarnStatus() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        String warnMsg = "warning issued";
        base.addWarn(warnMsg);

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof WarnStatus);
        assertEquals(warnMsg, stored.getMessage());
        assertSame(base, stored.getOrigin());
        assertNull(stored.getThrowable());
    }

    @Test
    public void testAddWarn_WithThrowable() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        String msg = "warn with throwable";
        IllegalArgumentException iae = new IllegalArgumentException("bad arg");
        base.addWarn(msg, iae);

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof WarnStatus);
        assertEquals(msg, stored.getMessage());
        assertSame(iae, stored.getThrowable());
    }

    @Test
    public void testAddError_CreatesErrorStatus() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        String errMsg = "error occurred";
        base.addError(errMsg);

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof ErrorStatus);
        assertEquals(errMsg, stored.getMessage());
        assertSame(base, stored.getOrigin());
        assertNull(stored.getThrowable());
    }

    @Test
    public void testAddError_WithThrowable() {
        ContextAwareBase base = new ContextAwareBase();
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        String msg = "error with exception";
        NullPointerException npe = new NullPointerException("null");
        base.addError(msg, npe);

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof ErrorStatus);
        assertEquals(msg, stored.getMessage());
        assertSame(npe, stored.getThrowable());
    }

    /* --------------------------------------------------- *
     *  Test custom declared origin via constructor        *
     * --------------------------------------------------- */

    @Test
    public void testDeclaredOrigin_ConstructorArgumentIsUsedAsOrigin() {
        DummyOrigin dummy = new DummyOrigin();
        ContextAwareBase base = new ContextAwareBase(dummy);
        SimpleContext ctx = new SimpleContext();
        base.setContext(ctx);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        base.addInfo("origin test");

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertSame("The origin of the created status must be the object passed to the constructor",
                dummy,
                stored.getOrigin());
    }
}

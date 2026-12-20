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
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ContextAwareBaseTest {

    /* -------------------------------------------------------
     * Helper implementations of the library interfaces
     * ------------------------------------------------------- */

    /** Minimal Context implementation used only for the tests */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // --- The remaining methods are not needed for the tests.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Minimal StatusManager implementation that records added Status objects */
    private static class TestStatusManager implements StatusManager {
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

        // --- The remaining methods are not needed for the tests.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Simple ContextAware stub used to test the declared‑origin constructor */
    private static class DummyContextAware implements ContextAware {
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

    /** Exposes the protected getDeclaredOrigin() for verification */
    private static class TestableContextAwareBase extends ContextAwareBase {
        TestableContextAwareBase() {
            super();
        }

        TestableContextAwareBase(ContextAware declaredOrigin) {
            super(declaredOrigin);
        }

        Object exposedDeclaredOrigin() {
            return super.getDeclaredOrigin();
        }
    }

    /* -------------------------------------------------------
     * Actual test cases
     * ------------------------------------------------------- */

    @Test
    public void testSetAndGetContext() {
        TestableContextAwareBase ca = new TestableContextAwareBase();
        assertNull("Context should be null before being set", ca.getContext());

        TestContext ctx = new TestContext();
        ca.setContext(ctx);
        assertSame("Context returned must be the one that was set", ctx, ca.getContext());

        // Setting the same instance again must be a no‑op and must not throw
        ca.setContext(ctx);
        assertSame("Context must remain unchanged after re‑setting the same instance", ctx, ca.getContext());

        // Setting a *different* Context must raise IllegalStateException
        TestContext anotherCtx = new TestContext();
        try {
            ca.setContext(anotherCtx);
            fail("Expected IllegalStateException when setting a different Context");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testGetStatusManagerWhenContextIsNull() {
        TestableContextAwareBase ca = new TestableContextAwareBase();
        assertNull("StatusManager must be null when no Context has been set", ca.getStatusManager());
    }

    @Test
    public void testAddStatusWithNullContextPrintsWarningOnlyOnce() {
        TestableContextAwareBase ca = new TestableContextAwareBase();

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
        // The warning text is printed only once
        int occurrences = output.split("LOGBACK: No context given for").length - 1;
        assertEquals("Warning about missing context must be printed exactly once", 1, occurrences);
    }

    @Test
    public void testAddInfoCreatesInfoStatusWithCorrectOrigin() {
        TestableContextAwareBase ca = new TestableContextAwareBase();
        TestContext ctx = new TestContext();
        ca.setContext(ctx);

        ca.addInfo("simple message");

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, statuses.size());

        Status s = statuses.get(0);
        assertTrue("Status must be an instance of InfoStatus", s instanceof InfoStatus);
        assertEquals("Message must match", "simple message", s.getMessage());
        assertSame("Origin must be the ContextAwareBase instance itself", ca, s.getOrigin());
        assertNull("Throwable must be null when not supplied", s.getThrowable());
    }

    @Test
    public void testAddInfoWithThrowable() {
        TestableContextAwareBase ca = new TestableContextAwareBase();
        TestContext ctx = new TestContext();
        ca.setContext(ctx);

        RuntimeException ex = new RuntimeException("boom");
        ca.addInfo("msg with exception", ex);

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());

        Status s = statuses.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("msg with exception", s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        TestableContextAwareBase ca = new TestableContextAwareBase();
        TestContext ctx = new TestContext();
        ca.setContext(ctx);

        ca.addWarn("warning");

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());

        Status s = statuses.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warning", s.getMessage());
        assertSame(ca, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddWarnWithThrowable() {
        TestableContextAwareBase ca = new TestableContextAwareBase();
        TestContext ctx = new TestContext();
        ca.setContext(ctx);

        IllegalArgumentException ex = new IllegalArgumentException("bad argument");
        ca.addWarn("warn with ex", ex);

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());

        Status s = statuses.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn with ex", s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        TestableContextAwareBase ca = new TestableContextAwareBase();
        TestContext ctx = new TestContext();
        ca.setContext(ctx);

        ca.addError("error occurred");

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());

        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error occurred", s.getMessage());
        assertSame(ca, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddErrorWithThrowable() {
        TestableContextAwareBase ca = new TestableContextAwareBase();
        TestContext ctx = new TestContext();
        ca.setContext(ctx);

        NullPointerException ex = new NullPointerException("null");
        ca.addError("error with ex", ex);

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());

        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error with ex", s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testDeclaredOriginConstructorUsesProvidedOrigin() {
        DummyContextAware dummyOrigin = new DummyContextAware();
        TestableContextAwareBase ca = new TestableContextAwareBase(dummyOrigin);

        // The protected getDeclaredOrigin() should return the dummy object we passed
        assertSame("Declared origin must be the object supplied to the constructor",
                dummyOrigin, ca.exposedDeclaredOrigin());

        // Verify that a status added uses the declared origin, not 'this'
        TestContext ctx = new TestContext();
        ca.setContext(ctx);
        ca.addInfo("origin test");

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertSame("Origin of the created status must be the declared origin",
                dummyOrigin, s.getOrigin());
    }

    @Test
    public void testDeclaredOriginDefaultIsThisInstance() {
        TestableContextAwareBase ca = new TestableContextAwareBase();

        assertSame("Default declared origin must be the instance itself",
                ca, ca.exposedDeclaredOrigin());
    }
}

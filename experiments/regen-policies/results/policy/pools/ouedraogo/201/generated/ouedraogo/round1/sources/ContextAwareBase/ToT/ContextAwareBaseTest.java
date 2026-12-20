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

/**
 * Comprehensive JUnit‑4 test suite for {@link ContextAwareBase}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>setting and retrieving the {@link Context}</li>
 *   <li>behaviour of {@code addInfo}, {@code addWarn} and {@code addError}
 *       with and without a {@link Context}</li>
 *   <li>the one‑time “no context” warning printed to {@code System.out}</li>
 *   <li>the declared origin handling (default {@code this} and custom origin)</li>
 *   <li>the case where a {@link Context} supplies a {@code null}
 *       {@link StatusManager}</li>
 * </ul>
 *
 * <p>Only the public APIs shown in the prompt are used.  Simple concrete
 * implementations of {@link Context} and {@link StatusManager} are provided
 * as private test helpers – they are not mocks but real objects, satisfying the
 * “no mocking” rule.
 */
public class ContextAwareBaseTest {

    /* -------------------------------------------------------------
     *  Test helpers – lightweight concrete implementations of the
     *  required interfaces.
     *  ------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that records added statuses. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { }

        @Override public void clear() { list.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} that returns a {@link TestStatusManager}. */
    private static class TestContext implements Context {
        private final TestStatusManager sm = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are implemented with simple stubs to keep the compiler happy.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return null; }

        @Override public void setName(String name) { }

        @Override public long getBirthTime() { return 0L; }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Subclass exposing the protected {@code getDeclaredOrigin()} for testing. */
    private static class TestableContextAware extends ContextAwareBase {
        TestableContextAware() { super(); }
        TestableContextAware(ContextAware declaredOrigin) { super(declaredOrigin); }

        /** Expose the protected method. */
        Object exposedDeclaredOrigin() {
            return super.getDeclaredOrigin();
        }
    }

    /* -------------------------------------------------------------
     *  1. setContext / getContext behaviour
     *  ------------------------------------------------------------- */

    @Test
    public void setContext_once_isAllowed_andRetrievable() {
        ContextAwareBase ca = new ContextAwareBase();
        TestContext ctx = new TestContext();

        // first assignment succeeds
        ca.setContext(ctx);
        assertSame("Context should be the one we set", ctx, ca.getContext());

        // setting the same instance again is a no‑op (allowed)
        ca.setContext(ctx);
        assertSame("Context should remain unchanged when set with same instance", ctx, ca.getContext());

        // setting a different context must fail
        Context another = new TestContext();
        try {
            ca.setContext(another);
            fail("Expected IllegalStateException when setting a different Context");
        } catch (IllegalStateException expected) {
            // expected path
        }
    }

    /* -------------------------------------------------------------
     *  2. addInfo / addWarn / addError forward to StatusManager
     *  ------------------------------------------------------------- */

    @Test
    public void addInfo_createsInfoStatus_andIsStoredInStatusManager() {
        TestableContextAware ca = new TestableContextAware();
        TestContext ctx = new TestContext();
        ca.setContext(ctx);

        ca.addInfo("information");
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();

        assertEquals("Exactly one status should be stored", 1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue("Stored status must be an InfoStatus", s instanceof InfoStatus);
        assertEquals("Message must match", "information", s.getMessage());
        assertSame("Origin must be the declared origin (this)", ca, s.getOrigin());
        assertNull("No throwable should be attached", s.getThrowable());
    }

    @Test
    public void addInfo_withThrowable_attachesThrowable() {
        TestableContextAware ca = new TestableContextAware();
        TestContext ctx = new TestContext();
        ca.setContext(ctx);

        RuntimeException ex = new RuntimeException("boom");
        ca.addInfo("info with ex", ex);
        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();

        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertSame("Throwable must be the one we passed", ex, s.getThrowable());
    }

    @Test
    public void addWarn_andAddError_behaveAnalogously() {
        TestableContextAware ca = new TestableContextAware();
        TestContext ctx = new TestContext();
        ca.setContext(ctx);

        ca.addWarn("warning");
        ca.addError("error", new IllegalArgumentException("bad"));

        TestStatusManager sm = (TestStatusManager) ctx.getStatusManager();
        assertEquals("Two statuses should be stored", 2, sm.getCount());

        Status w = sm.getCopyOfStatusList().get(0);
        assertTrue("First status is WarnStatus", w instanceof WarnStatus);
        assertEquals("warning", w.getMessage());

        Status e = sm.getCopyOfStatusList().get(1);
        assertTrue("Second status is ErrorStatus", e instanceof ErrorStatus);
        assertEquals("error", e.getMessage());
        assertTrue(e.getThrowable() instanceof IllegalArgumentException);
    }

    /* -------------------------------------------------------------
     *  3. Behaviour when no Context is set – one‑time warning
     *  ------------------------------------------------------------- */

    @Test
    public void addInfo_withoutContext_printsWarningOnlyOnce() {
        TestableContextAware ca = new TestableContextAware();

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ca.addInfo("first");
            ca.addInfo("second");
        } finally {
            // Restore original stream
            System.setOut(originalOut);
        }

        String out = baos.toString();
        // The warning line should appear exactly once
        String expected = "LOGBACK: No context given for " + ca;
        assertEquals("Warning should be printed only once", 1, countOccurrences(out, expected));
        // No stack trace or extra info should be printed
        assertFalse("No additional text expected", out.contains("second"));
    }

    /** Helper to count how many times a substring occurs in a string. */
    private int countOccurrences(String text, String sub) {
        int count = 0, idx = 0;
        while ((idx = text.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }

    /* -------------------------------------------------------------
     *  4. Declared origin handling
     *  ------------------------------------------------------------- */

    @Test
    public void defaultDeclaredOrigin_isThisInstance() {
        TestableContextAware ca = new TestableContextAware();
        assertSame("Default declared origin must be the instance itself",
                ca, ca.exposedDeclaredOrigin());
    }

    @Test
    public void customDeclaredOrigin_isReturnedWhenProvided() {
        ContextAwareBase dummy = new ContextAwareBase(); // any ContextAware object
        TestableContextAware ca = new TestableContextAware(dummy);
        assertSame("Declared origin should be the object passed to the constructor",
                dummy, ca.exposedDeclaredOrigin());
    }

    /* -------------------------------------------------------------
     *  5. Context with a null StatusManager – should silently ignore
     *  ------------------------------------------------------------- */

    @Test
    public void addWarn_withContextHavingNullStatusManager_isIgnored() {
        // Context that returns null for getStatusManager()
        Context ctxWithNullSM = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            // stub the rest
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) { }
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) { }
            @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
            @Override public String getName() { return null; }
            @Override public void setName(String name) { }
            @Override public long getBirthTime() { return 0L; }
            @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
            @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
            @Override public ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) { }
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        };

        TestableContextAware ca = new TestableContextAware();
        ca.setContext(ctxWithNullSM);
        // Should not throw any exception
        ca.addWarn("won't be stored");
        // No way to query, just ensure no NPE
    }

}

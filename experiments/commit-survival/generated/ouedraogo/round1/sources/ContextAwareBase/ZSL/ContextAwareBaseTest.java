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
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContextAwareBaseTest {

    /* ----------------------------------------------------------------------
     * Minimal concrete implementations of the library interfaces used in the
     * tests. They are deliberately tiny – only the methods required for the
     * test scenarios are fully implemented.
     * ---------------------------------------------------------------------- */

    /** Simple {@link StatusManager} that records added {@link Status} objects. */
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

    /** Simple {@link Context} that only returns a {@link TestStatusManager}. */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();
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
            return "test-context";
        }

        @Override
        public void setName(String name) {
            // not needed
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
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
        public ExecutorService getAlternateExecutorService() {
            return null;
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
    }

    /** Minimal {@link ContextAware} implementation used as a custom declared origin. */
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

    /* ----------------------------------------------------------------------
     *  Tests for context handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetContext() {
        ContextAwareBase base = new ContextAwareBase();
        assertNull("Context should be null initially", base.getContext());

        TestContext ctx = new TestContext();
        base.setContext(ctx);
        assertSame("Context returned by getContext must be the one set", ctx, base.getContext());

        // Setting the *same* instance again is allowed – no exception should be thrown.
        base.setContext(ctx);
        assertSame("Context must remain unchanged after re‑setting same instance", ctx, base.getContext());

        // Setting a *different* context must fail.
        TestContext anotherCtx = new TestContext();
        try {
            base.setContext(anotherCtx);
            fail("Expected IllegalStateException when setting a different context");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testGetStatusManagerWhenNoContext() {
        ContextAwareBase base = new ContextAwareBase();
        assertNull("StatusManager should be null when no context is attached", base.getStatusManager());
    }

    @Test
    public void testGetStatusManagerWhenContextPresent() {
        ContextAwareBase base = new ContextAwareBase();
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        assertSame("StatusManager must be the one supplied by the context",
                ctx.getStatusManager(), base.getStatusManager());
    }

    /* ----------------------------------------------------------------------
     *  Tests for addStatus() behaviour when context is missing
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddStatusWithoutContextPrintsOnlyOnce() {
        ContextAwareBase base = new ContextAwareBase();

        // First call – should emit a warning line.
        base.addInfo("first message");
        String firstOutput = outContent.toString().trim();
        assertThat("First warning must be printed", firstOutput,
                containsString("LOGBACK: No context given for"));

        // Reset the captured output.
        outContent.reset();

        // Second call – no additional warning should be printed.
        base.addWarn("second message");
        String secondOutput = outContent.toString().trim();
        assertTrue("No warning should be printed on subsequent calls", secondOutput.isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  Tests for the convenience methods (addInfo / addWarn / addError)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddInfoAddsInfoStatus() {
        ContextAwareBase base = new ContextAwareBase();
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        String msg = "information message";

        base.addInfo(msg);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, list.size());

        Status s = list.get(0);
        assertTrue("Added status must be an InfoStatus", s instanceof InfoStatus);
        assertEquals("Message must match", msg, s.getMessage());
        assertSame("Origin must be the ContextAwareBase instance", base, s.getOrigin());
    }

    @Test
    public void testAddInfoWithThrowableAddsInfoStatusWithThrowable() {
        ContextAwareBase base = new ContextAwareBase();
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        String msg = "info with exception";
        RuntimeException ex = new RuntimeException("boom");

        base.addInfo(msg, ex);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
        assertSame(base, s.getOrigin());
    }

    @Test
    public void testAddWarnAddsWarnStatus() {
        ContextAwareBase base = new ContextAwareBase();
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        String msg = "warning message";

        base.addWarn(msg);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(base, s.getOrigin());
    }

    @Test
    public void testAddWarnWithThrowableAddsWarnStatusWithThrowable() {
        ContextAwareBase base = new ContextAwareBase();
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        String msg = "warn with exception";
        IllegalStateException ex = new IllegalStateException("illegal");

        base.addWarn(msg, ex);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
        assertSame(base, s.getOrigin());
    }

    @Test
    public void testAddErrorAddsErrorStatus() {
        ContextAwareBase base = new ContextAwareBase();
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        String msg = "error occurred";

        base.addError(msg);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(base, s.getOrigin());
    }

    @Test
    public void testAddErrorWithThrowableAddsErrorStatusWithThrowable() {
        ContextAwareBase base = new ContextAwareBase();
        TestContext ctx = new TestContext();
        base.setContext(ctx);
        String msg = "error with cause";
        NullPointerException ex = new NullPointerException("null");

        base.addError(msg, ex);

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
        assertSame(base, s.getOrigin());
    }

    /* ----------------------------------------------------------------------
     *  Tests for declared origin handling (constructor that receives a ContextAware)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDeclaredOriginConstructorUsesProvidedOrigin() {
        DummyContextAware dummyOrigin = new DummyContextAware();
        ContextAwareBase base = new ContextAwareBase(dummyOrigin);
        TestContext ctx = new TestContext();
        base.setContext(ctx);

        base.addInfo("origin test");

        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());

        Status s = list.get(0);
        assertSame("Origin must be the object supplied via constructor", dummyOrigin, s.getOrigin());
    }

    @Test
    public void testDeclaredOriginIsThisWhenDefaultConstructorUsed() {
        ContextAwareBase base = new ContextAwareBase();
        assertSame("Default declared origin must be the instance itself", base, base.getDeclaredOrigin());
    }

    /* ----------------------------------------------------------------------
     *  Additional edge case: StatusManager is null in the Context
     * ---------------------------------------------------------------------- */

    private static class ContextWithNullStatusManager implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "null-sm"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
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

    @Test
    public void testAddStatusWhenContextHasNullStatusManagerDoesNotThrow() {
        ContextAwareBase base = new ContextAwareBase();
        base.setContext(new ContextWithNullStatusManager());

        // Should not raise NPE even though the manager is null.
        base.addError("something went wrong");
        // No assertions needed – the test passes if no exception is thrown.
    }
}

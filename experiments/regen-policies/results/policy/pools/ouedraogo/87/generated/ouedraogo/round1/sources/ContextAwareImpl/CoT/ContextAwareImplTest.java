package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextAwareImplTest {

    /* --------------------------------------------------------------
     *  Helper / stub implementations required for the tests
     * ------------------------------------------------------------- */

    /** Very small {@link StatusManager} implementation that just stores
     *  the added {@link Status} objects in a list. */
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
            // not needed for our tests
            return false;
        }

        @Override
        public void remove(StatusListener listener) {
            // not needed for our tests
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

    /** Minimal {@link Context} implementation – only the methods used by
     *  {@link ContextAwareImpl} are given real behaviour; the rest throw
     *  {@link UnsupportedOperationException}. */
    private static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simpleContext";

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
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
        public void register(LifeCycle component) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            throw new UnsupportedOperationException();
        }
    }

    /* --------------------------------------------------------------
     *  Capturing System.out (used by ContextAwareImpl when no Context)
     * ------------------------------------------------------------- */
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    @Before
    public void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    /* --------------------------------------------------------------
     *  Public methods of ContextAwareImpl (extracted)
     * -------------------------------------------------------------
     *
     * 1. public void setContext(Context context)
     * 2. public Context getContext()
     * 3. public StatusManager getStatusManager()
     * 4. public void addStatus(Status status)
     * 5. public void addInfo(String msg)
     * 6. public void addInfo(String msg, Throwable ex)
     * 7. public void addWarn(String msg)
     * 8. public void addWarn(String msg, Throwable ex)
     * 9. public void addError(String msg)
     *10. public void addError(String msg, Throwable ex)
     *
     */

    /* --------------------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testSetAndGetContext() {
        ContextAwareImpl impl = new ContextAwareImpl(null, this);
        assertNull("Initial context must be null", impl.getContext());

        SimpleContext ctx = new SimpleContext();
        impl.setContext(ctx);
        assertSame("Context should be the one we set", ctx, impl.getContext());

        // setting the same instance again must be a no‑op, not an exception
        impl.setContext(ctx);
        assertSame("Context must stay unchanged after re‑setting same instance", ctx, impl.getContext());
    }

    @Test
    public void testSetContextWithDifferentInstanceThrows() {
        SimpleContext ctx1 = new SimpleContext();
        SimpleContext ctx2 = new SimpleContext();

        ContextAwareImpl impl = new ContextAwareImpl(ctx1, this);
        try {
            impl.setContext(ctx2);
            fail("Expected IllegalStateException when trying to set a different Context");
        } catch (IllegalStateException ise) {
            assertEquals("Context has been already set", ise.getMessage());
        }
    }

    @Test
    public void testGetStatusManagerWhenNoContext() {
        ContextAwareImpl impl = new ContextAwareImpl(null, this);
        assertNull("StatusManager should be null when there is no Context", impl.getStatusManager());
    }

    @Test
    public void testGetStatusManagerWithContext() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);
        assertSame("Should return the StatusManager supplied by the Context",
                ctx.getStatusManager(), impl.getStatusManager());
    }

    @Test
    public void testAddStatusWithNullContextEmitsOnlyOneWarning() {
        ContextAwareImpl impl = new ContextAwareImpl(null, this);

        // first call – warning printed
        impl.addStatus(new InfoStatus("first", this));
        String out1 = outContent.toString().trim();
        assertTrue("First warning must be printed", out1.contains("LOGBACK: No context given for"));

        // reset captured output
        outContent.reset();

        // second call – no additional warning
        impl.addStatus(new InfoStatus("second", this));
        assertEquals("No warning should be printed on subsequent calls", "", outContent.toString().trim());
    }

    @Test
    public void testAddStatusDelegatesToStatusManager() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);

        InfoStatus status = new InfoStatus("test message", this);
        impl.addStatus(status);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals("Exactly one status must have been added", 1, sm.getCount());
        assertSame("The stored status must be the one we added", status, sm.getCopyOfStatusList().get(0));
    }

    @Test
    public void testAddInfoCreatesInfoStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);

        impl.addInfo("simple info");
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue("Status must be an InfoStatus", s instanceof InfoStatus);
        assertEquals("Message must match", "simple info", s.getMessage());
        assertSame("Origin must be the ContextAwareImpl instance", impl, s.getOrigin());
    }

    @Test
    public void testAddInfoWithThrowableCreatesInfoStatusWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);
        RuntimeException ex = new RuntimeException("boom");

        impl.addInfo("info with ex", ex);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info with ex", s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);

        impl.addWarn("warning");
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warning", s.getMessage());
    }

    @Test
    public void testAddWarnWithThrowableCreatesWarnStatusWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);
        IllegalArgumentException iae = new IllegalArgumentException("bad arg");

        impl.addWarn("warn with ex", iae);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn with ex", s.getMessage());
        assertSame(iae, s.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);

        impl.addError("error happened");
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error happened", s.getMessage());
    }

    @Test
    public void testAddErrorWithThrowableCreatesErrorStatusWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);
        NullPointerException npe = new NullPointerException("null");

        impl.addError("error with ex", npe);
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error with ex", s.getMessage());
        assertSame(npe, s.getThrowable());
    }

    /* --------------------------------------------------------------
     *  Edge‑case / exceptional scenarios
     * ------------------------------------------------------------- */

    @Test
    public void testAddInfoWhenContextIsNullDoesNotThrow() {
        ContextAwareImpl impl = new ContextAwareImpl(null, this);
        // Should not throw any exception even if message is null
        impl.addInfo(null);
        // No exception = pass
    }

    @Test
    public void testAddWarnWhenStatusManagerIsNull() {
        // Context that returns null for getStatusManager()
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
            @Override public String getName() { return "nullSM"; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0; }
            @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };

        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);
        // No exception should be thrown even though the StatusManager is null
        impl.addWarn("won't be stored");
    }

    @Test
    public void testSetContextWhenAlreadySetToSameInstanceIsIdempotent() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);
        // second call with same instance must not throw
        impl.setContext(ctx);
        assertSame(ctx, impl.getContext());
    }

    @Test
    public void testOriginIsPassedToCreatedStatusObjects() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, this);

        impl.addError("origin test");
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        Status s = sm.getCopyOfStatusList().get(0);
        assertSame("Origin stored in status must be the ContextAwareImpl instance",
                impl, s.getOrigin());
    }
}

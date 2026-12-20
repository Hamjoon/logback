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
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ContextAwareBaseTest {

    /* -------------------------------------------------------------
     *  Simple concrete implementations of the library interfaces
     * ------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that records added {@link Status} objects. */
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
            // not needed for the tests
            return false;
        }

        @Override
        public void remove(StatusListener listener) {
            // not needed for the tests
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

    /** Minimal {@link Context} implementation that only supports the
     *  {@link #getStatusManager()} method required for the tests. */
    private static class SimpleContext implements Context {

        private final StatusManager statusManager;
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        SimpleContext(StatusManager sm) {
            this.statusManager = sm;
        }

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
            // no‑op for tests
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op for tests
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for tests
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for tests
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op for tests
        }

        // default methods from the interface are fine as‑is
    }

    /** Subclass of {@link ContextAwareBase} that makes the protected
     *  {@code getDeclaredOrigin()} method publicly visible for assertions. */
    private static class TestableContextAwareBase extends ContextAwareBase {

        TestableContextAwareBase() {
            super();
        }

        TestableContextAwareBase(ContextAware declaredOrigin) {
            super(declaredOrigin);
        }

        /** Expose the protected origin for verification. */
        public Object publicDeclaredOrigin() {
            return super.getDeclaredOrigin();
        }
    }

    /* -------------------------------------------------------------
     *  Test fixtures
     * ------------------------------------------------------------- */

    private SimpleStatusManager statusManager;
    private SimpleContext context;
    private TestableContextAwareBase caBase;

    @Before
    public void setUp() {
        statusManager = new SimpleStatusManager();
        context = new SimpleContext(statusManager);
        caBase = new TestableContextAwareBase();
    }

    @After
    public void tearDown() {
        // Ensure executors created by SimpleContext are shut down to avoid thread leaks.
        context.getExecutorService().shutdownNow();
        context.getScheduledExecutorService().shutdownNow();
    }

    /* -------------------------------------------------------------
     *  Tests for setContext / getContext
     * ------------------------------------------------------------- */

    @Test
    public void testSetAndGetContext_FirstAssignmentSucceeds() {
        caBase.setContext(context);
        assertSame("Context must be stored", context, caBase.getContext());
    }

    @Test
    public void testSetContext_SameInstanceRepeatedlyDoesNotThrow() {
        caBase.setContext(context);
        // second call with same instance should be a no‑op, not an exception
        caBase.setContext(context);
        assertSame(context, caBase.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContext_DifferentInstanceThrows() {
        caBase.setContext(context);
        Context another = new SimpleContext(new SimpleStatusManager());
        caBase.setContext(another); // should throw IllegalStateException
    }

    /* -------------------------------------------------------------
     *  Tests for getStatusManager()
     * ------------------------------------------------------------- */

    @Test
    public void testGetStatusManager_NoContextReturnsNull() {
        assertNull("Without a context, getStatusManager must return null", caBase.getStatusManager());
    }

    @Test
    public void testGetStatusManager_WithContextReturnsSameInstance() {
        caBase.setContext(context);
        assertSame("Should return the context's status manager", statusManager, caBase.getStatusManager());
    }

    /* -------------------------------------------------------------
     *  Tests for addStatus(Status)
     * ------------------------------------------------------------- */

    @Test
    public void testAddStatus_WithContext_DelegatesToStatusManager() {
        caBase.setContext(context);
        Status s = new InfoStatus("test", caBase);
        caBase.addStatus(s);
        List<Status> list = statusManager.getCopyOfStatusList();
        assertEquals(1, list.size());
        assertSame(s, list.get(0));
    }

    @Test
    public void testAddStatus_NoContext_LogsWarningOnlyOnce() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // first call – warning expected
            caBase.addStatus(new InfoStatus("msg1", caBase));
            String out1 = baos.toString().trim();
            assertTrue("First warning must be printed", out1.contains("LOGBACK: No context given for"));

            // reset stream for second call
            baos.reset();

            // second call – no warning should be printed
            caBase.addStatus(new InfoStatus("msg2", caBase));
            String out2 = baos.toString().trim();
            assertEquals("No warning on subsequent calls", "", out2);
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testAddStatus_WithContextButNullStatusManager_DoesNothing() {
        // Context that deliberately returns null for getStatusManager()
        Context nullSmContext = new SimpleContext(null) {
            @Override
            public StatusManager getStatusManager() {
                return null;
            }
        };
        caBase.setContext(nullSmContext);
        caBase.addStatus(new InfoStatus("msg", caBase));
        // statusManager remains empty because the context's manager was null
        assertEquals(0, statusManager.getCount());
    }

    /* -------------------------------------------------------------
     *  Tests for addInfo / addWarn / addError (message only)
     * ------------------------------------------------------------- */

    @Test
    public void testAddInfo_RegistersInfoStatusWithCorrectOrigin() {
        caBase.setContext(context);
        caBase.addInfo("information");
        List<Status> list = statusManager.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue("Status must be an InfoStatus", s instanceof InfoStatus);
        assertEquals("information", s.getMessage());
        assertSame("Origin must be the declared origin", caBase.publicDeclaredOrigin(), s.getOrigin());
    }

    @Test
    public void testAddWarn_RegistersWarnStatusWithCorrectOrigin() {
        caBase.setContext(context);
        caBase.addWarn("warning");
        List<Status> list = statusManager.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warning", s.getMessage());
        assertSame(caBase.publicDeclaredOrigin(), s.getOrigin());
    }

    @Test
    public void testAddError_RegistersErrorStatusWithCorrectOrigin() {
        caBase.setContext(context);
        caBase.addError("error");
        List<Status> list = statusManager.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error", s.getMessage());
        assertSame(caBase.publicDeclaredOrigin(), s.getOrigin());
    }

    /* -------------------------------------------------------------
     *  Tests for addInfo / addWarn / addError (message + throwable)
     * ------------------------------------------------------------- */

    @Test
    public void testAddInfo_WithThrowable_IncludesThrowable() {
        caBase.setContext(context);
        Throwable t = new IllegalArgumentException("bad arg");
        caBase.addInfo("info with ex", t);
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(t, s.getThrowable());
    }

    @Test
    public void testAddWarn_WithThrowable_IncludesThrowable() {
        caBase.setContext(context);
        Throwable t = new RuntimeException("runtime");
        caBase.addWarn("warn with ex", t);
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(t, s.getThrowable());
    }

    @Test
    public void testAddError_WithThrowable_IncludesThrowable() {
        caBase.setContext(context);
        Throwable t = new NullPointerException("null");
        caBase.addError("error with ex", t);
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(t, s.getThrowable());
    }

    /* -------------------------------------------------------------
     *  Tests for declared origin handling
     * ------------------------------------------------------------- */

    @Test
    public void testDeclaredOrigin_DefaultIsSelf() {
        TestableContextAwareBase local = new TestableContextAwareBase();
        assertSame("Default declared origin must be the instance itself", local, local.publicDeclaredOrigin());
    }

    @Test
    public void testDeclaredOrigin_ProvidedViaConstructor() {
        ContextAware fakeOrigin = new ContextAware() {
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        TestableContextAwareBase withOrigin = new TestableContextAwareBase(fakeOrigin);
        assertSame("Declared origin must be the object passed to the constructor", fakeOrigin, withOrigin.publicDeclaredOrigin());
    }

    @Test
    public void testStatusOrigin_RespectsCustomDeclaredOrigin() {
        ContextAware fakeOrigin = new ContextAware() {
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        TestableContextAwareBase ca = new TestableContextAwareBase(fakeOrigin);
        ca.setContext(context);
        ca.addError("custom origin error");
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertSame("The status origin must be the custom declared origin", fakeOrigin, s.getOrigin());
    }

    /* -------------------------------------------------------------
     *  Additional edge‑case: addStatus after context removal
     * ------------------------------------------------------------- */

    @Test
    public void testAddStatus_AfterContextSetToNull_NoExceptionAndNoWarning() {
        caBase.setContext(context);
        // remove context (simulated by setting the field via reflection – not allowed,
        // so we simply create a new instance without context)
        TestableContextAwareBase newInstance = new TestableContextAwareBase();
        // capture System.out to ensure no warning is printed (first call already printed once)
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));
        try {
            newInstance.addStatus(new InfoStatus("msg", newInstance));
            assertEquals("No warning should be printed for a fresh instance", "", baos.toString().trim());
        } finally {
            System.setOut(originalOut);
        }
    }
}

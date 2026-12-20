package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextAwareImplTest {

    /** Simple in‑memory StatusManager used only for the tests. */
    private static class InMemoryStatusManager implements StatusManager {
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

        @Override
        public boolean add(ch.qos.logback.core.status.StatusListener listener) {
            // not needed for these tests
            return false;
        }

        @Override
        public void remove(ch.qos.logback.core.status.StatusListener listener) {
            // not needed for these tests
        }

        @Override
        public void clear() {
            list.clear();
        }

        @Override
        public List<ch.qos.logback.core.status.StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** Minimal Context implementation that only supports status manager handling. */
    private static class DummyContext implements Context {
        private final InMemoryStatusManager statusManager = new InMemoryStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "dummy";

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
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // default implementation – ignore
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op for tests
        }
    }

    /** Helper subclass exposing the protected getOrigin() for assertions. */
    private static class TestableContextAwareImpl extends ContextAwareImpl {
        TestableContextAwareImpl(Context ctx, Object origin) {
            super(ctx, origin);
        }

        @Override
        public Object getOrigin() {
            return super.getOrigin();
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

    /* --------------------------------------------------------------------- */
    /*  Basic constructor / getter tests                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_initialisesContextAndOrigin() {
        DummyContext ctx = new DummyContext();
        String origin = "myOrigin";
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx, origin);

        assertSame("context should be stored", ctx, ca.getContext());
        assertEquals("origin should be stored", origin, ca.getOrigin());
    }

    /* --------------------------------------------------------------------- */
    /*  setContext behaviour                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void setContext_whenCurrentIsNull_setsNewContext() {
        TestableContextAwareImpl ca = new TestableContextAwareImpl(null, "origin");
        DummyContext newCtx = new DummyContext();

        ca.setContext(newCtx);
        assertSame(newCtx, ca.getContext());
    }

    @Test
    public void setContext_whenSameInstance_isNoOp() {
        DummyContext ctx = new DummyContext();
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx, "origin");

        // should not throw
        ca.setContext(ctx);
        assertSame(ctx, ca.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void setContext_whenDifferentInstance_throws() {
        DummyContext ctx1 = new DummyContext();
        DummyContext ctx2 = new DummyContext();
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx1, "origin");

        ca.setContext(ctx2); // expect IllegalStateException
    }

    /* --------------------------------------------------------------------- */
    /*  getStatusManager                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void getStatusManager_returnsNullWhenNoContext() {
        TestableContextAwareImpl ca = new TestableContextAwareImpl(null, "origin");
        assertNull(ca.getStatusManager());
    }

    @Test
    public void getStatusManager_returnsContextStatusManager() {
        DummyContext ctx = new DummyContext();
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx, "origin");
        assertSame(ctx.getStatusManager(), ca.getStatusManager());
    }

    /* --------------------------------------------------------------------- */
    /*  addStatus – no context (warning printed only once)                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void addStatus_withoutContext_printsWarningOnlyOnce() {
        TestableContextAwareImpl ca = new TestableContextAwareImpl(null, "origin");
        Status dummy = new InfoStatus("msg", "origin");

        // first call – warning should be printed
        ca.addStatus(dummy);
        String firstOutput = outContent.toString();
        assertTrue(firstOutput.contains("LOGBACK: No context given for"));

        // reset capture and call again – no additional warning
        outContent.reset();
        ca.addStatus(dummy);
        assertEquals("No warning should be printed the second time", "", outContent.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  addStatus – with context (delegates to StatusManager)               */
    /* --------------------------------------------------------------------- */

    @Test
    public void addStatus_withContext_delegatesToStatusManager() {
        DummyContext ctx = new DummyContext();
        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx, "origin");

        Status status = new WarnStatus("warn msg", "origin");
        ca.addStatus(status);

        assertEquals(1, sm.getCount());
        assertSame(status, sm.getCopyOfStatusList().get(0));
    }

    /* --------------------------------------------------------------------- */
    /*  addInfo / addInfo(Throwable)                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void addInfo_createsInfoStatusAndAddsToManager() {
        DummyContext ctx = new DummyContext();
        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx, "myOrigin");

        ca.addInfo("information");

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof InfoStatus);
        assertEquals("information", stored.getMessage());
        assertEquals("myOrigin", stored.getOrigin());
        assertNull(stored.getThrowable());
    }

    @Test
    public void addInfo_withThrowable_createsInfoStatusWithThrowable() {
        DummyContext ctx = new DummyContext();
        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx, this);

        RuntimeException ex = new RuntimeException("boom");
        ca.addInfo("info with ex", ex);

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof InfoStatus);
        assertEquals("info with ex", stored.getMessage());
        assertSame(this, stored.getOrigin());
        assertSame(ex, stored.getThrowable());
    }

    /* --------------------------------------------------------------------- */
    /*  addWarn / addWarn(Throwable)                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void addWarn_createsWarnStatusAndAddsToManager() {
        DummyContext ctx = new DummyContext();
        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx, 12345);

        ca.addWarn("warning");

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof WarnStatus);
        assertEquals("warning", stored.getMessage());
        assertEquals(12345, stored.getOrigin());
        assertNull(stored.getThrowable());
    }

    @Test
    public void addWarn_withThrowable_createsWarnStatusWithThrowable() {
        DummyContext ctx = new DummyContext();
        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx, "originObj");

        IllegalStateException ex = new IllegalStateException("illegal");
        ca.addWarn("warn with ex", ex);

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof WarnStatus);
        assertEquals("warn with ex", stored.getMessage());
        assertEquals("originObj", stored.getOrigin());
        assertSame(ex, stored.getThrowable());
    }

    /* --------------------------------------------------------------------- */
    /*  addError / addError(Throwable)                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void addError_createsErrorStatusAndAddsToManager() {
        DummyContext ctx = new DummyContext();
        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx, new Object());

        ca.addError("error occurred");

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof ErrorStatus);
        assertEquals("error occurred", stored.getMessage());
        assertNotNull(stored.getOrigin());
        assertNull(stored.getThrowable());
    }

    @Test
    public void addError_withThrowable_createsErrorStatusWithThrowable() {
        DummyContext ctx = new DummyContext();
        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        TestableContextAwareImpl ca = new TestableContextAwareImpl(ctx, "origin");

        NullPointerException ex = new NullPointerException("null");
        ca.addError("error with ex", ex);

        assertEquals(1, sm.getCount());
        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof ErrorStatus);
        assertEquals("error with ex", stored.getMessage());
        assertEquals("origin", stored.getOrigin());
        assertSame(ex, stored.getThrowable());
    }
}

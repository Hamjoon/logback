package ch.qos.logback.core.spi;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ContextAwareImpl}.
 *
 * The tests are organised in three logical parts:
 *
 * 1. **Public API extraction** – a comment block listing all public methods.
 * 2. **Basic functionality tests** – one test per method exercising the
 *    normal (happy‑path) behaviour.
 * 3. **Edge‑case / exception tests** – additional tests that provoke
 *    boundary conditions, illegal arguments and the special “no‑context”
 *    warning logic.
 *
 * All auxiliary objects (a minimal {@link Context} implementation and a
 * minimal {@link StatusManager} implementation) are defined as static
 * inner classes so that no external library classes are required and no
 * mocking framework is used, respecting the constraints of the task.
 */
public class ContextAwareImplTest {

    /* --------------------------------------------------------------
     * 1. Public methods of ContextAwareImpl (extracted from the source)
     * --------------------------------------------------------------
     *
     * public ContextAwareImpl(Context context, Object origin)
     * protected Object getOrigin()
     * public void setContext(Context context)
     * public Context getContext()
     * public StatusManager getStatusManager()
     * public void addStatus(Status status)
     * public void addInfo(String msg)
     * public void addInfo(String msg, Throwable ex)
     * public void addWarn(String msg)
     * public void addWarn(String msg, Throwable ex)
     * public void addError(String msg)
     * public void addError(String msg, Throwable ex)
     *
     */

    // -----------------------------------------------------------------
    // Helper stub implementations (real objects, not mocks)
    // -----------------------------------------------------------------

    /**
     * Very small {@link StatusManager} implementation that only stores
     * the added {@link Status} objects in a list.
     */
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

    /**
     * Minimal {@link Context} implementation. Only the methods required
     * by the tests are given real behaviour; the rest are stubs that
     * either return {@code null} or reasonable defaults.
     */
    private static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple";
        private final long birthTime = System.currentTimeMillis();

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
            return birthTime;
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
        public ExecutorService getAlternateExecutorService() {
            return null; // default implementation is acceptable
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op for test purposes
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op for test purposes
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for test purposes
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for test purposes
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // default method – not needed for tests
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op for test purposes
        }
    }

    // -----------------------------------------------------------------
    // Test fixtures
    // -----------------------------------------------------------------

    private SimpleContext context;
    private ContextAwareImpl ca;

    @Before
    public void setUp() {
        context = new SimpleContext();
        ca = new ContextAwareImpl(context, this);
    }

    // -----------------------------------------------------------------
    // 2. Basic functionality tests (one per public method)
    // -----------------------------------------------------------------

    @Test
    public void constructor_and_getContext_shouldReturnSuppliedContext() {
        assertSame(context, ca.getContext());
    }

    @Test
    public void getOrigin_shouldReturnObjectPassedToConstructor() {
        assertSame(this, ca.getOrigin());
    }

    @Test
    public void setContext_whenContextIsNull_shouldAcceptNewContext() {
        ContextAwareImpl caNoContext = new ContextAwareImpl(null, "origin");
        Context newCtx = new SimpleContext();
        caNoContext.setContext(newCtx);
        assertSame(newCtx, caNoContext.getContext());
    }

    @Test
    public void setContext_whenSameContextIsPassedAgain_shouldDoNothing() {
        Context same = ca.getContext();
        ca.setContext(same); // should not throw
        assertSame(same, ca.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void setContext_whenDifferentContextIsPassed_shouldThrow() {
        Context other = new SimpleContext();
        ca.setContext(other);
    }

    @Test
    public void getStatusManager_withNonNullContext_shouldReturnManagerFromContext() {
        assertSame(context.getStatusManager(), ca.getStatusManager());
    }

    @Test
    public void getStatusManager_withNullContext_shouldReturnNull() {
        ContextAwareImpl caNull = new ContextAwareImpl(null, "origin");
        assertNull(caNull.getStatusManager());
    }

    @Test
    public void addStatus_withValidContext_andManager_shouldStoreStatus() {
        Status s = new InfoStatus("test", this);
        ca.addStatus(s);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertSame(s, stored.get(0));
    }

    @Test
    public void addInfo_shouldCreateInfoStatusAndAddIt() {
        String msg = "info message";
        ca.addInfo(msg);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ca.getOrigin(), s.getOrigin());
    }

    @Test
    public void addInfoWithThrowable_shouldCreateInfoStatusWithThrowable() {
        String msg = "info with ex";
        Throwable ex = new RuntimeException("boom");
        ca.addInfo(msg, ex);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void addWarn_shouldCreateWarnStatusAndAddIt() {
        String msg = "warn message";
        ca.addWarn(msg);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
    }

    @Test
    public void addWarnWithThrowable_shouldCreateWarnStatusWithThrowable() {
        String msg = "warn with ex";
        Throwable ex = new IllegalArgumentException("bad arg");
        ca.addWarn(msg, ex);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void addError_shouldCreateErrorStatusAndAddIt() {
        String msg = "error message";
        ca.addError(msg);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
    }

    @Test
    public void addErrorWithThrowable_shouldCreateErrorStatusWithThrowable() {
        String msg = "error with ex";
        Throwable ex = new NullPointerException("null");
        ca.addError(msg, ex);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    // -----------------------------------------------------------------
    // 3. Edge‑case / exception tests
    // -----------------------------------------------------------------

    @Test
    public void addStatus_withNullContext_shouldPrintWarningOnlyOnce() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ContextAwareImpl caNull = new ContextAwareImpl(null, "origin");
            // first call – warning expected
            caNull.addStatus(new InfoStatus("msg1", null));
            // second call – no further warning
            caNull.addStatus(new InfoStatus("msg2", null));

            String output = baos.toString();
            // The warning contains the text "LOGBACK: No context given for"
            assertTrue(output.contains("LOGBACK: No context given for"));
            // Ensure it appears only once
            int firstIdx = output.indexOf("LOGBACK: No context given for");
            int secondIdx = output.indexOf("LOGBACK: No context given for", firstIdx + 1);
            assertEquals(-1, secondIdx);
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void addStatus_withNullStatus_shouldThrowNullPointerException() {
        try {
            ca.addStatus(null);
            fail("Expected NullPointerException when adding null status");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void setContext_withNullArgumentWhenAlreadySet_shouldThrow() {
        try {
            ca.setContext(null);
            fail("Expected IllegalStateException when setting null after a context is already present");
        } catch (IllegalStateException expected) {
            // expected
        }
    }

    @Test
    public void addInfo_withNullMessage_shouldCreateStatusWithNullMessage() {
        ca.addInfo(null);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertNull(stored.get(0).getMessage());
    }

    @Test
    public void addInfoWithNullThrowable_shouldCreateStatusWithNullThrowable() {
        ca.addInfo("msg", null);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertNull(stored.get(0).getThrowable());
    }

    @Test
    public void addWarn_withNullMessage_shouldCreateStatusWithNullMessage() {
        ca.addWarn(null);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertNull(stored.get(0).getMessage());
    }

    @Test
    public void addError_withNullMessage_shouldCreateStatusWithNullMessage() {
        ca.addError(null);
        List<Status> stored = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertNull(stored.get(0).getMessage());
    }

}

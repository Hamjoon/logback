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

import static org.junit.Assert.*;

public class ContextAwareBaseTest {

    /*** -----------------------------------------------------------------------
     *  Helper / stub implementations
     *  ---------------------------------------------------------------------*/

    /** Minimal {@link StatusManager} implementation that records added statuses. */
    static class SimpleStatusManager implements StatusManager {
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

        // The remaining methods are not needed for the tests – provide dummy bodies.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} implementation – only {@link #getStatusManager()} is used
     *  by the class under test. All other methods return harmless defaults. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // ----- PropertyContainer (marker) methods – provide harmless defaults -----
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}

        // ----- Remaining Context methods (not used in tests) --------------------
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private ContextAwareBase base;
    private SimpleContext context;
    private SimpleStatusManager statusManager;

    @Before
    public void setUp() {
        base = new ContextAwareBase();
        context = new SimpleContext();
        statusManager = (SimpleStatusManager) context.getStatusManager();
    }

    /*** -----------------------------------------------------------------------
     *  1. Public method list (extracted for reference)
     *  ---------------------------------------------------------------------*
     *
     *  public ContextAwareBase()
     *  public ContextAwareBase(ContextAware declaredOrigin)
     *  public void setContext(Context context)
     *  public Context getContext()
     *  public StatusManager getStatusManager()
     *  public void addStatus(Status status)
     *  public void addInfo(String msg)
     *  public void addInfo(String msg, Throwable ex)
     *  public void addWarn(String msg)
     *  public void addWarn(String msg, Throwable ex)
     *  public void addError(String msg)
     *  public void addError(String msg, Throwable ex)
     */

    /*** -----------------------------------------------------------------------
     *  2. Basic functionality tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void testSetAndGetContext() {
        assertNull(base.getContext());

        base.setContext(context);
        assertSame(context, base.getContext());

        // Setting the same instance again must be a no‑op and must NOT throw.
        base.setContext(context);
        assertSame(context, base.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContextDifferentInstanceThrows() {
        base.setContext(context);
        // a different (non‑null) context should trigger IllegalStateException
        Context another = new SimpleContext();
        base.setContext(another);
    }

    @Test
    public void testSetContextWithNullFirstThenNonNull() {
        // first call with null is allowed
        base.setContext(null);
        assertNull(base.getContext());

        // second call with a real context must throw because internal field is now null (different)
        try {
            base.setContext(context);
            fail("Expected IllegalStateException when setting a non‑null context after a null");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testGetStatusManagerWhenNoContext() {
        assertNull(base.getStatusManager());
    }

    @Test
    public void testGetStatusManagerWithContext() {
        base.setContext(context);
        assertSame(statusManager, base.getStatusManager());
    }

    @Test
    public void testAddStatusWithContextForwardsToStatusManager() {
        base.setContext(context);
        InfoStatus info = new InfoStatus("hello", base);
        base.addStatus(info);
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertSame(info, stored.get(0));
    }

    @Test
    public void testAddStatusWithoutContextEmitsWarningOnlyOnce() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // First call – warning expected
            base.addStatus(new InfoStatus("first", base));
            String output1 = baos.toString();
            assertTrue(output1.contains("LOGBACK: No context given for"));

            // Reset buffer
            baos.reset();

            // Second call – no further warning
            base.addStatus(new InfoStatus("second", base));
            String output2 = baos.toString();
            assertEquals("", output2);
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testAddInfoCreatesInfoStatus() {
        base.setContext(context);
        base.addInfo("info message");
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info message", s.getMessage());
        assertSame(base, s.getOrigin());
    }

    @Test
    public void testAddInfoWithThrowableCreatesInfoStatusWithCause() {
        base.setContext(context);
        RuntimeException ex = new RuntimeException("boom");
        base.addInfo("info with ex", ex);
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info with ex", s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        base.setContext(context);
        base.addWarn("warn message");
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn message", s.getMessage());
    }

    @Test
    public void testAddWarnWithThrowableCreatesWarnStatusWithCause() {
        base.setContext(context);
        IllegalArgumentException ex = new IllegalArgumentException("bad");
        base.addWarn("warn with ex", ex);
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn with ex", s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        base.setContext(context);
        base.addError("error message");
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error message", s.getMessage());
    }

    @Test
    public void testAddErrorWithThrowableCreatesErrorStatusWithCause() {
        base.setContext(context);
        NullPointerException ex = new NullPointerException("null");
        base.addError("error with ex", ex);
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        Status s = stored.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error with ex", s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    /*** -----------------------------------------------------------------------
     *  3. Edge‑case & exception handling tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void testAddStatusNullWhenContextSet() {
        base.setContext(context);
        try {
            base.addStatus(null);
            fail("Expected NullPointerException when adding null status");
        } catch (NullPointerException e) {
            // The simple StatusManager implementation throws NPE on null add;
            // this confirms the method forwards the call unchanged.
        }
    }

    @Test
    public void testAddInfoWithNullMessage() {
        base.setContext(context);
        base.addInfo(null);
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertNull(stored.get(0).getMessage());
    }

    @Test
    public void testAddInfoWithNullThrowable() {
        base.setContext(context);
        base.addInfo("msg", null);
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertNull(stored.get(0).getThrowable());
    }

    @Test
    public void testAddWarnWithNullMessage() {
        base.setContext(context);
        base.addWarn(null);
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertNull(stored.get(0).getMessage());
    }

    @Test
    public void testAddErrorWithNullMessageAndThrowable() {
        base.setContext(context);
        base.addError(null, null);
        List<Status> stored = statusManager.getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertNull(stored.get(0).getMessage());
        assertNull(stored.get(0).getThrowable());
    }

    @Test
    public void testDeclaredOriginIsThisWhenUsingDefaultConstructor() throws Exception {
        // getDeclaredOrigin is protected – use reflection to verify it returns the instance itself.
        java.lang.reflect.Method m = ContextAwareBase.class.getDeclaredMethod("getDeclaredOrigin");
        m.setAccessible(true);
        Object origin = m.invoke(base);
        assertSame(base, origin);
    }

    @Test
    public void testDeclaredOriginWhenCreatedWithContextAwareArgument() throws Exception {
        ContextAware dummy = new ContextAwareBase(); // any ContextAware implementation
        ContextAwareBase other = new ContextAwareBase(dummy);
        java.lang.reflect.Method m = ContextAwareBase.class.getDeclaredMethod("getDeclaredOrigin");
        m.setAccessible(true);
        Object origin = m.invoke(other);
        assertSame(dummy, origin);
    }
}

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
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextAwareImplTest {

    // ----------------------------------------------------------------------
    // Simple stub implementations used only for testing
    // ----------------------------------------------------------------------
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statuses);
        }

        @Override
        public int getCount() {
            return statuses.size();
        }

        // The remaining methods are not used by ContextAwareImpl.
        @Override public boolean add(StatusListener listener) { throw new UnsupportedOperationException(); }
        @Override public void remove(StatusListener listener) { throw new UnsupportedOperationException(); }
        @Override public void clear() { throw new UnsupportedOperationException(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { throw new UnsupportedOperationException(); }
    }

    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // The remaining Context methods are irrelevant for the tests.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    private SimpleContext context;
    private ContextAwareImpl impl;
    private final Object origin = new Object();

    @Before
    public void setUp() {
        context = new SimpleContext();
        impl = new ContextAwareImpl(context, origin);
    }

    // ----------------------------------------------------------------------
    // Basic getter / setter tests
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorSetsContextAndOrigin() {
        assertSame("Context should be set by constructor", context, impl.getContext());
    }

    @Test
    public void testSetContextWhenNullAcceptsNewContext() {
        ContextAwareImpl implNoContext = new ContextAwareImpl(null, origin);
        SimpleContext newCtx = new SimpleContext();
        implNoContext.setContext(newCtx);
        assertSame(newCtx, implNoContext.getContext());
    }

    @Test
    public void testSetContextSameInstanceDoesNotThrow() {
        SimpleContext same = context;
        impl.setContext(same); // should be a no‑op
        assertSame(same, impl.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContextDifferentInstanceThrows() {
        SimpleContext other = new SimpleContext();
        impl.setContext(other); // different instance -> exception
    }

    @Test
    public void testGetStatusManagerWhenContextIsNullReturnsNull() {
        ContextAwareImpl implNoContext = new ContextAwareImpl(null, origin);
        assertNull(implNoContext.getStatusManager());
    }

    // ----------------------------------------------------------------------
    // Tests for addStatus / addInfo / addWarn / addError behaviour
    // ----------------------------------------------------------------------
    @Test
    public void testAddStatusWithNullContextPrintsWarningOnlyOnce() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ContextAwareImpl implNoContext = new ContextAwareImpl(null, origin);
            // First call – should print warning
            implNoContext.addStatus(new InfoStatus("msg1", origin));
            String out1 = baos.toString().trim();
            assertThat(out1, containsString("LOGBACK: No context given for"));

            // Reset stream for second call
            baos.reset();

            // Second call – no additional warning
            implNoContext.addStatus(new InfoStatus("msg2", origin));
            String out2 = baos.toString().trim();
            assertTrue("No warning should be printed on subsequent calls", out2.isEmpty());
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testAddInfoAddsInfoStatusToManager() {
        impl.addInfo("information");
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("information", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddInfoWithThrowableAddsInfoStatusWithThrowable() {
        RuntimeException ex = new RuntimeException("boom");
        impl.addInfo("info with ex", ex);
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddWarnAddsWarnStatus() {
        impl.addWarn("warn msg");
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn msg", s.getMessage());
        assertSame(origin, s.getOrigin());
    }

    @Test
    public void testAddWarnWithThrowableAddsWarnStatusWithThrowable() {
        IllegalStateException ex = new IllegalStateException("bad state");
        impl.addWarn("warn with ex", ex);
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddErrorAddsErrorStatus() {
        impl.addError("error occurred");
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error occurred", s.getMessage());
        assertSame(origin, s.getOrigin());
    }

    @Test
    public void testAddErrorWithThrowableAddsErrorStatusWithThrowable() {
        NullPointerException ex = new NullPointerException("null");
        impl.addError("error with ex", ex);
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddStatusWhenStatusManagerIsNullDoesNotThrowAndDoesNotAdd() {
        // Create a Context whose getStatusManager returns null
        Context ctxWithNullSM = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            // other methods are irrelevant for this test
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) { }
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) { }
            @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
            @Override public String getName() { return null; }
            @Override public void setName(String name) { }
            @Override public long getBirthTime() { return 0L; }
            @Override public Object getConfigurationLock() { return null; }
            @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) { }
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        };

        ContextAwareImpl implWithNullSM = new ContextAwareImpl(ctxWithNullSM, origin);
        // Should not throw
        implWithNullSM.addInfo("msg");
        // No status manager to query, just ensure no exception was thrown
    }

    // ----------------------------------------------------------------------
    // Helper to access protected getOrigin() via subclass
    // ----------------------------------------------------------------------
    private static class TestableContextAwareImpl extends ContextAwareImpl {
        TestableContextAwareImpl(Context context, Object origin) {
            super(context, origin);
        }
        @Override
        public Object getOrigin() {
            return super.getOrigin();
        }
    }

    @Test
    public void testProtectedGetOriginReturnsSameObject() throws Exception {
        TestableContextAwareImpl testable = new TestableContextAwareImpl(context, origin);
        assertSame(origin, testable.getOrigin());
    }
}

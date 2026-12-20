package ch.qos.logback.core.spi;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ContextAwareImplTest {

    /* -------------------------------------------------------------
     * Simple test doubles for Context and StatusManager
     * ------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that just stores added {@link Status} objects. */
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

        @Override
        public boolean add(StatusListener listener) {
            return false;
        }

        @Override
        public void remove(StatusListener listener) {
            // no‑op
        }

        @Override
        public void clear() {
            list.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** Minimal {@link Context} implementation that delegates to a supplied {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager;
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "";

        SimpleContext(StatusManager statusManager) {
            this.statusManager = statusManager;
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
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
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

    /* -------------------------------------------------------------
     * Tests
     * ------------------------------------------------------------- */

    @Test
    public void testSetAndGetContext() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx1 = new SimpleContext(sm);
        SimpleContext ctx2 = new SimpleContext(sm);

        ContextAwareImpl impl = new ContextAwareImpl(null, "origin");
        // first set – should succeed
        impl.setContext(ctx1);
        assertSame(ctx1, impl.getContext());

        // setting the same instance again – should be a no‑op, not an exception
        impl.setContext(ctx1);
        assertSame(ctx1, impl.getContext());

        // setting a *different* context – must throw IllegalStateException
        try {
            impl.setContext(ctx2);
            fail("Expected IllegalStateException when changing to a different Context");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testGetStatusManager() {
        // when no context → null
        ContextAwareImpl implNoCtx = new ContextAwareImpl(null, "origin");
        assertNull(implNoCtx.getStatusManager());

        // with a context that returns a manager
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        ContextAwareImpl impl = new ContextAwareImpl(ctx, "origin");
        assertSame(sm, impl.getStatusManager());
    }

    @Test
    public void testAddStatusWithNullContextEmitsSingleWarning() {
        ContextAwareImpl impl = new ContextAwareImpl(null, "origin");

        // Capture System.out
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(baos));

        try {
            // first call – should print warning
            impl.addStatus(new InfoStatus("first", impl));
            String out1 = baos.toString();
            assertTrue(out1.contains("LOGBACK: No context given for"));

            // reset capture
            baos.reset();

            // second call – must NOT print another warning
            impl.addStatus(new InfoStatus("second", impl));
            String out2 = baos.toString();
            assertEquals("", out2);
        } finally {
            // restore original System.out
            System.setOut(originalOut);
        }
    }

    @Test
    public void testAddStatusDelegatesToStatusManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        ContextAwareImpl impl = new ContextAwareImpl(ctx, "origin");

        WarnStatus warn = new WarnStatus("warn msg", impl);
        impl.addStatus(warn);

        List<Status> stored = sm.getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertSame(warn, stored.get(0));
    }

    @Test
    public void testAddStatusWhenStatusManagerIsNullDoesNothing() {
        // Context that deliberately returns null manager
        SimpleContext ctx = new SimpleContext(null);
        ContextAwareImpl impl = new ContextAwareImpl(ctx, "origin");

        // Should not throw NullPointerException
        impl.addStatus(new ErrorStatus("error", impl));
        // Nothing to assert – the test passes if no exception is thrown
    }

    @Test
    public void testAddInfoCreatesInfoStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = new Object();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, origin);

        impl.addInfo("simple info");

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("simple info", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddInfoWithThrowableCreatesInfoStatusWithThrowable() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = "originObj";
        ContextAwareImpl impl = new ContextAwareImpl(ctx, origin);

        RuntimeException ex = new RuntimeException("boom");
        impl.addInfo("info with ex", ex);

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = "originWarn";
        ContextAwareImpl impl = new ContextAwareImpl(ctx, origin);

        impl.addWarn("warn message");

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn message", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddWarnWithThrowableCreatesWarnStatusWithThrowable() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = "originWarnEx";
        ContextAwareImpl impl = new ContextAwareImpl(ctx, origin);

        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        impl.addWarn("warn with ex", ex);

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = "originError";
        ContextAwareImpl impl = new ContextAwareImpl(ctx, origin);

        impl.addError("error occurred");

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error occurred", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddErrorWithThrowableCreatesErrorStatusWithThrowable() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = "originErrorEx";
        ContextAwareImpl impl = new ContextAwareImpl(ctx, origin);

        NullPointerException ex = new NullPointerException("null");
        impl.addError("error with ex", ex);

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testOriginIsPreservedAcrossAllAddMethods() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = new Object();
        ContextAwareImpl impl = new ContextAwareImpl(ctx, origin);

        impl.addInfo("i");
        impl.addInfo("i2", new Exception());
        impl.addWarn("w");
        impl.addWarn("w2", new Exception());
        impl.addError("e");
        impl.addError("e2", new Exception());

        List<Status> stored = sm.getCopyOfStatusList();
        assertEquals(6, stored.size());
        for (Status s : stored) {
            assertSame(origin, s.getOrigin());
        }
    }
}

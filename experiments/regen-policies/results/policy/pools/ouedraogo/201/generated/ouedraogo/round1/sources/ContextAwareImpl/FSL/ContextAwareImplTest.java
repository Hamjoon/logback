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

import static org.junit.Assert.*;

public class ContextAwareImplTest {

    /** Simple in‑memory {@link StatusManager} used only for the tests. */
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

        // The remaining methods are not needed for the current test suite.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { list.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} implementation that only returns a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager = new InMemoryStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    @Test
    public void testSetContextAllowsFirstSetAndIgnoresSameInstance() {
        SimpleContext ctx = new SimpleContext();
        Object origin = new Object();
        ContextAwareImpl ca = new ContextAwareImpl(null, origin);

        // first set – should succeed
        ca.setContext(ctx);
        assertSame(ctx, ca.getContext());

        // setting the *same* instance again must be a no‑op, not an exception
        ca.setContext(ctx);
        assertSame(ctx, ca.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContextThrowsWhenDifferentContextIsProvided() {
        SimpleContext ctx1 = new SimpleContext();
        SimpleContext ctx2 = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx1, new Object());

        // second, different context → IllegalStateException
        ca.setContext(ctx2);
    }

    @Test
    public void testGetStatusManagerReturnsNullWhenContextIsMissing() {
        ContextAwareImpl ca = new ContextAwareImpl(null, new Object());
        assertNull("StatusManager should be null when no context is set", ca.getStatusManager());
    }

    @Test
    public void testAddStatusDelegatesToStatusManager() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin");

        InfoStatus status = new InfoStatus("test-message", "origin");
        ca.addStatus(status);

        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());
        assertSame(status, sm.getCopyOfStatusList().get(0));
    }

    @Test
    public void testAddStatusWhenNoContextPrintsOnlyOnce() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ContextAwareImpl ca = new ContextAwareImpl(null, "origin");
            // first call – should emit a warning
            ca.addStatus(new InfoStatus("first", "origin"));
            String outFirst = baos.toString();
            assertTrue(outFirst.contains("LOGBACK: No context given for"));

            // reset buffer
            baos.reset();

            // second call – no additional warning
            ca.addStatus(new InfoStatus("second", "origin"));
            String outSecond = baos.toString();
            assertTrue("No further warning should be printed", outSecond.isEmpty());
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testAddInfoCreatesInfoStatus() {
        SimpleContext ctx = new SimpleContext();
        String origin = "myOrigin";
        ContextAwareImpl ca = new ContextAwareImpl(ctx, origin);

        ca.addInfo("info-message");

        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());

        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof InfoStatus);
        assertEquals("info-message", stored.getMessage());
        assertEquals(origin, stored.getOrigin());
        assertNull(stored.getThrowable());
    }

    @Test
    public void testAddInfoWithThrowableCreatesInfoStatus() {
        SimpleContext ctx = new SimpleContext();
        RuntimeException ex = new RuntimeException("boom");
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "originObj");

        ca.addInfo("msg-with-ex", ex);

        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());

        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof InfoStatus);
        assertEquals("msg-with-ex", stored.getMessage());
        assertEquals("originObj", stored.getOrigin());
        assertSame(ex, stored.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, this);

        ca.addWarn("warn-message");

        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());

        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof WarnStatus);
        assertEquals("warn-message", stored.getMessage());
        assertEquals(this, stored.getOrigin());
        assertNull(stored.getThrowable());
    }

    @Test
    public void testAddWarnWithThrowableCreatesWarnStatus() {
        SimpleContext ctx = new SimpleContext();
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        ContextAwareImpl ca = new ContextAwareImpl(ctx, "origin-2");

        ca.addWarn("warn-with-ex", ex);

        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());

        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof WarnStatus);
        assertEquals("warn-with-ex", stored.getMessage());
        assertEquals("origin-2", stored.getOrigin());
        assertSame(ex, stored.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl ca = new ContextAwareImpl(ctx, 12345);

        ca.addError("error-message");

        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());

        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof ErrorStatus);
        assertEquals("error-message", stored.getMessage());
        assertEquals(12345, stored.getOrigin());
        assertNull(stored.getThrowable());
    }

    @Test
    public void testAddErrorWithThrowableCreatesErrorStatus() {
        SimpleContext ctx = new SimpleContext();
        NullPointerException ex = new NullPointerException("null");
        ContextAwareImpl ca = new ContextAwareImpl(ctx, new Object());

        ca.addError("error-with-ex", ex);

        InMemoryStatusManager sm = (InMemoryStatusManager) ctx.getStatusManager();
        assertEquals(1, sm.getCount());

        Status stored = sm.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof ErrorStatus);
        assertEquals("error-with-ex", stored.getMessage());
        assertEquals(ca.getOrigin(), stored.getOrigin());
        assertSame(ex, stored.getThrowable());
    }

    @Test
    public void testAddInfoWhenContextIsNullDoesNotThrowAndPrintsOnlyOnce() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ContextAwareImpl ca = new ContextAwareImpl(null, "origin");
            // first call – prints warning
            ca.addInfo("msg1");
            String out1 = baos.toString();
            assertTrue(out1.contains("LOGBACK: No context given for"));

            // reset buffer
            baos.reset();

            // second call – no extra warning
            ca.addInfo("msg2");
            String out2 = baos.toString();
            assertTrue(out2.isEmpty());
        } finally {
            System.setOut(originalOut);
        }
    }
}

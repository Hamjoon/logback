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
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class ContextAwareImplTest {

    /** Simple in‑memory StatusManager used only for testing. */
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

        // The remaining methods are not needed for the tests – provide minimal stubs.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) {}
        @Override public void clear() { statuses.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Minimal Context implementation that returns a SimpleStatusManager. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager sm = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }

        // Stub out the rest of the Context API – they are not exercised by the tests.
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
    public void testSetAndGetContext() {
        SimpleContext ctx1 = new SimpleContext();
        SimpleContext ctx2 = new SimpleContext();

        ContextAwareImpl cia = new ContextAwareImpl(null, this);
        // first set – should succeed
        cia.setContext(ctx1);
        assertSame(ctx1, cia.getContext());

        // setting the same instance again is a no‑op, no exception
        cia.setContext(ctx1);
        assertSame(ctx1, cia.getContext());

        // setting a different instance must fail
        try {
            cia.setContext(ctx2);
            fail("Expected IllegalStateException when changing context");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testGetStatusManagerWhenContextIsNull() {
        ContextAwareImpl cia = new ContextAwareImpl(null, this);
        assertNull("StatusManager should be null when context is null", cia.getStatusManager());
    }

    @Test
    public void testAddInfoCreatesInfoStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl cia = new ContextAwareImpl(ctx, "origin-object");

        cia.addInfo("information");
        List<Status> list = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("information", s.getMessage());
        assertEquals("origin-object", s.getOrigin());
        assertNull(s.getThrowable());

        // addInfo with throwable
        Exception ex = new IllegalArgumentException("bad");
        cia.addInfo("info with ex", ex);
        assertEquals(2, ctx.getStatusManager().getCount());
        Status s2 = ctx.getStatusManager().getCopyOfStatusList().get(1);
        assertTrue(s2 instanceof InfoStatus);
        assertEquals("info with ex", s2.getMessage());
        assertSame(ex, s2.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl cia = new ContextAwareImpl(ctx, this);

        cia.addWarn("warning");
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warning", s.getMessage());
        assertEquals(this, s.getOrigin());
        assertNull(s.getThrowable());

        RuntimeException rex = new RuntimeException("boom");
        cia.addWarn("warn with ex", rex);
        assertEquals(2, ctx.getStatusManager().getCount());
        Status s2 = ctx.getStatusManager().getCopyOfStatusList().get(1);
        assertTrue(s2 instanceof WarnStatus);
        assertEquals(rex, s2.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl cia = new ContextAwareImpl(ctx, new Object());

        cia.addError("error occurred");
        Status s = ctx.getStatusManager().getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error occurred", s.getMessage());
        assertNotNull(s.getOrigin());

        IllegalStateException ise = new IllegalStateException("state");
        cia.addError("error with ex", ise);
        assertEquals(2, ctx.getStatusManager().getCount());
        Status s2 = ctx.getStatusManager().getCopyOfStatusList().get(1);
        assertTrue(s2 instanceof ErrorStatus);
        assertSame(ise, s2.getThrowable());
    }

    @Test
    public void testAddStatusWhenContextIsNullPrintsWarningOnlyOnce() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ContextAwareImpl cia = new ContextAwareImpl(null, "origin");
            // First call – should print warning
            cia.addInfo("first");
            String out1 = baos.toString();
            assertTrue(out1.contains("LOGBACK: No context given for"));

            // Reset buffer
            baos.reset();

            // Second call – no additional warning
            cia.addWarn("second");
            String out2 = baos.toString();
            assertEquals("", out2);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }

    @Test
    public void testAddStatusDelegatesToStatusManager() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl cia = new ContextAwareImpl(ctx, this);
        Status custom = new InfoStatus("custom", this);
        cia.addStatus(custom);
        assertEquals(1, ctx.getStatusManager().getCount());
        assertSame(custom, ctx.getStatusManager().getCopyOfStatusList().get(0));
    }
}

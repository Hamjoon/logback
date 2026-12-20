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

public class ContextAwareImplTest {

    /** Simple in‑memory implementation of {@link StatusManager}. */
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
            throw new UnsupportedOperationException();
        }

        @Override
        public void remove(StatusListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            list.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            throw new UnsupportedOperationException();
        }
    }

    /** Minimal {@link Context} implementation that only supports a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager;

        SimpleContext(StatusManager sm) {
            this.statusManager = sm;
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not required for the tests.
        // They are implemented as “unsupported” to keep the stub minimal.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { throw new UnsupportedOperationException(); }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public Object getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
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

    @Test
    public void testSetContextInitialAndDuplicate() {
        Object origin = new Object();
        ContextAwareImpl cai = new ContextAwareImpl(null, origin);

        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx1 = new SimpleContext(sm);
        SimpleContext ctx2 = new SimpleContext(sm);

        // first set – should succeed
        cai.setContext(ctx1);
        assertSame(ctx1, cai.getContext());

        // setting the same instance again – no exception
        cai.setContext(ctx1);
        assertSame(ctx1, cai.getContext());

        // setting a different instance – must throw IllegalStateException
        try {
            cai.setContext(ctx2);
            fail("Expected IllegalStateException when changing to a different Context");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testGetStatusManagerReturnsNullWhenNoContext() {
        ContextAwareImpl cai = new ContextAwareImpl(null, new Object());
        assertNull("StatusManager should be null when context is null", cai.getStatusManager());
    }

    @Test
    public void testAddStatusNoContextPrintsWarningOnlyOnce() {
        ContextAwareImpl cai = new ContextAwareImpl(null, "origin");
        // first call – warning should be printed
        cai.addInfo("first message");
        String firstOutput = outContent.toString().trim();
        assertTrue("First warning should be emitted", firstOutput.contains("LOGBACK: No context given for"));

        // reset stream capture
        outContent.reset();

        // second call – no additional warning
        cai.addInfo("second message");
        assertEquals("No further warning should be printed on subsequent calls", "", outContent.toString().trim());
    }

    @Test
    public void testAddInfoAddsInfoStatusToManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = "myOrigin";
        ContextAwareImpl cai = new ContextAwareImpl(ctx, origin);

        String msg = "information message";
        cai.addInfo(msg);

        List<Status> statuses = sm.getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddInfoWithThrowable() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = new Object();
        ContextAwareImpl cai = new ContextAwareImpl(ctx, origin);

        String msg = "info with exception";
        RuntimeException ex = new RuntimeException("boom");
        cai.addInfo(msg, ex);

        List<Status> statuses = sm.getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddWarnAddsWarnStatusToManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = "originWarn";
        ContextAwareImpl cai = new ContextAwareImpl(ctx, origin);

        String msg = "warning message";
        cai.addWarn(msg);

        List<Status> statuses = sm.getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddWarnWithThrowable() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = new Object();
        ContextAwareImpl cai = new ContextAwareImpl(ctx, origin);

        String msg = "warn with exception";
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        cai.addWarn(msg, ex);

        List<Status> statuses = sm.getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddErrorAddsErrorStatusToManager() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = "originError";
        ContextAwareImpl cai = new ContextAwareImpl(ctx, origin);

        String msg = "error occurred";
        cai.addError(msg);

        List<Status> statuses = sm.getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddErrorWithThrowable() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        Object origin = new Object();
        ContextAwareImpl cai = new ContextAwareImpl(ctx, origin);

        String msg = "error with exception";
        NullPointerException ex = new NullPointerException("null");
        cai.addError(msg, ex);

        List<Status> statuses = sm.getCopyOfStatusList();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddStatusWhenContextHasNullStatusManagerDoesNothing() {
        // Context that deliberately returns null for getStatusManager()
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            // other methods throw UnsupportedOperationException (they are never called)
            @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
            @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
            @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
            @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
            @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
            @Override public String getName() { throw new UnsupportedOperationException(); }
            @Override public void setName(String name) { throw new UnsupportedOperationException(); }
            @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
            @Override public Object getConfigurationLock() { throw new UnsupportedOperationException(); }
            @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
            @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
            @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
            @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
        };

        ContextAwareImpl cai = new ContextAwareImpl(ctx, "origin");
        // No exception should be thrown even though there is no StatusManager
        cai.addInfo("msg");
        // nothing to assert – test passes if no NPE occurs
    }

    @Test
    public void testAddStatusWithNullMessage() {
        SimpleStatusManager sm = new SimpleStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        ContextAwareImpl cai = new ContextAwareImpl(ctx, "origin");

        // Passing null message – the status objects should accept it
        cai.addError(null);
        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        assertNull(list.get(0).getMessage());
    }
}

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ContextAwareImplTest {

    /** Simple concrete Context used only for the tests. */
    private static class TestContext implements Context {
        private final StatusManager statusManager = new TestStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // The remaining methods are not needed for the current test suite.
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { throw new UnsupportedOperationException(); }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** Simple concrete StatusManager that records added Status objects. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> added = new ArrayList<>();

        @Override
        public void add(Status status) {
            added.add(status);
        }

        List<Status> getAdded() {
            return Collections.unmodifiableList(added);
        }

        // The remaining methods are not required for the current tests.
        @Override public List<Status> getCopyOfStatusList() { throw new UnsupportedOperationException(); }
        @Override public int getCount() { throw new UnsupportedOperationException(); }
        @Override public boolean add(StatusListener listener) { throw new UnsupportedOperationException(); }
        @Override public void remove(StatusListener listener) { throw new UnsupportedOperationException(); }
        @Override public void clear() { throw new UnsupportedOperationException(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { throw new UnsupportedOperationException(); }
    }

    private final Object origin = "myOrigin";
    private TestContext context;
    private ContextAwareImpl impl;

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    @Before
    public void setUp() {
        context = new TestContext();
        impl = new ContextAwareImpl(context, origin);
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void tearDown() {
        System.setOut(originalOut);
    }

    // -------------------------------------------------------------------------
    //  Public method list (extracted from the class)
    // -------------------------------------------------------------------------
    // void setContext(Context context)
    // Context getContext()
    // StatusManager getStatusManager()
    // void addStatus(Status status)
    // void addInfo(String msg)
    // void addInfo(String msg, Throwable ex)
    // void addWarn(String msg)
    // void addWarn(String msg, Throwable ex)
    // void addError(String msg)
    // void addError(String msg, Throwable ex)

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testSetAndGetContext_initialSet() {
        ContextAwareImpl local = new ContextAwareImpl(null, origin);
        assertNull("initial context should be null", local.getContext());

        Context newCtx = new TestContext();
        local.setContext(newCtx);
        assertSame("context after setContext must be the same instance", newCtx, local.getContext());
    }

    @Test
    public void testSetContext_sameInstanceNoException() {
        Context same = context;
        // already set in setUp()
        impl.setContext(same); // should be a no‑op, no exception
        assertSame(context, impl.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContext_differentInstanceThrows() {
        Context other = new TestContext();
        // impl already has 'context' set in setUp()
        impl.setContext(other); // expect IllegalStateException
    }

    @Test
    public void testGetStatusManager_withContext() {
        StatusManager sm = impl.getStatusManager();
        assertNotNull("StatusManager should be returned when context is present", sm);
        assertSame("Returned StatusManager must be the one from the Context", context.getStatusManager(), sm);
    }

    @Test
    public void testGetStatusManager_withoutContextReturnsNull() {
        ContextAwareImpl noCtx = new ContextAwareImpl(null, origin);
        assertNull("StatusManager should be null when no context is set", noCtx.getStatusManager());
    }

    @Test
    public void testAddStatus_delegatesToStatusManager() {
        InfoStatus info = new InfoStatus("test", origin);
        impl.addStatus(info);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertEquals("Exactly one status must have been added", 1, sm.getAdded().size());
        assertSame("Added status must be the same instance passed to addStatus", info, sm.getAdded().get(0));
    }

    @Test
    public void testAddStatus_withoutContextPrintsWarningOnlyOnce() {
        ContextAwareImpl noCtx = new ContextAwareImpl(null, origin);

        // first call – should produce a warning
        noCtx.addStatus(new InfoStatus("first", origin));
        String firstOutput = outContent.toString().trim();
        assertTrue("First call should print a warning", firstOutput.contains("LOGBACK: No context given for"));

        // reset capture
        outContent.reset();

        // second call – no further warning
        noCtx.addStatus(new InfoStatus("second", origin));
        String secondOutput = outContent.toString().trim();
        assertEquals("Second call must not print any warning", "", secondOutput);
    }

    @Test
    public void testAddInfo_createsInfoStatusWithCorrectOriginAndMessage() {
        impl.addInfo("info message");

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertEquals(1, sm.getAdded().size());
        Status s = sm.getAdded().get(0);
        assertTrue("Status must be an InfoStatus", s instanceof InfoStatus);
        assertEquals("Message must match", "info message", s.getMessage());
        assertSame("Origin must match the one supplied to ContextAwareImpl", origin, s.getOrigin());
        assertNull("Throwable should be null when not supplied", s.getThrowable());
    }

    @Test
    public void testAddInfo_withThrowable() {
        Throwable t = new RuntimeException("boom");
        impl.addInfo("info with ex", t);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertEquals(1, sm.getAdded().size());
        Status s = sm.getAdded().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(t, s.getThrowable());
    }

    @Test
    public void testAddWarn_createsWarnStatus() {
        impl.addWarn("warn message");

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertEquals(1, sm.getAdded().size());
        Status s = sm.getAdded().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn message", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddWarn_withThrowable() {
        Throwable t = new IllegalArgumentException("bad arg");
        impl.addWarn("warn with ex", t);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertEquals(1, sm.getAdded().size());
        Status s = sm.getAdded().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(t, s.getThrowable());
    }

    @Test
    public void testAddError_createsErrorStatus() {
        impl.addError("error message");

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertEquals(1, sm.getAdded().size());
        Status s = sm.getAdded().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error message", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddError_withThrowable() {
        Throwable t = new NullPointerException("null");
        impl.addError("error with ex", t);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertEquals(1, sm.getAdded().size());
        Status s = sm.getAdded().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(t, s.getThrowable());
    }

    // -------------------------------------------------------------------------
    //  Edge‑case tests
    // -------------------------------------------------------------------------

    @Test
    public void testAddInfo_nullMessageHandledGracefully() {
        impl.addInfo(null);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertEquals(1, sm.getAdded().size());
        Status s = sm.getAdded().get(0);
        assertTrue(s instanceof InfoStatus);
        assertNull("Message may be null", s.getMessage());
    }

    @Test
    public void testAddStatus_nullStatusDoesNotThrow() {
        // According to the implementation, a null status will be passed to
        // StatusManager.add which we have implemented to accept it (it will be stored).
        impl.addStatus(null);

        TestStatusManager sm = (TestStatusManager) context.getStatusManager();
        assertEquals(1, sm.getAdded().size());
        assertNull("The stored status should be null", sm.getAdded().get(0));
    }

    @Test
    public void testSetContext_nullWhenAlreadySetThrows() {
        // Context is already set (non‑null) in setUp().
        // Trying to set it to null should be considered a different reference and thus throw.
        try {
            impl.setContext(null);
            fail("Expected IllegalStateException when attempting to replace existing context with null");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}

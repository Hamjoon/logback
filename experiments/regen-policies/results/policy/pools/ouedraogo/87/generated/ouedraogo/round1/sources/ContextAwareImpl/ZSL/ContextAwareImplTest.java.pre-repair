package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ContextAwareImplTest {

    /** Simple in‑memory implementation of {@link StatusManager} used only for testing. */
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

        // The remaining methods are not needed for the tests – provide no‑op implementations.
        @Override public boolean add(ch.qos.logback.core.status.StatusListener listener) { return false; }
        @Override public void remove(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void clear() { statuses.clear(); }
        @Override public List<ch.qos.logback.core.status.StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** Very small {@link Context} implementation that only returns a {@link SimpleStatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager sm = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }

        // ----- methods required by the Context interface (returning dummy values) -----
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
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    private Object origin;
    private SimpleContext context;
    private ContextAwareImpl impl;

    @Before
    public void setUp() {
        origin = new Object();
        context = new SimpleContext();
        impl = new ContextAwareImpl(context, origin);
    }

    // ----------------------------------------------------------------------
    // Helper assertions
    // ----------------------------------------------------------------------
    private void assertStatus(Class<? extends Status> expectedClass,
                               String expectedMessage,
                               Object expectedOrigin,
                               Throwable expectedThrowable) {
        List<Status> list = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, list.size());
        Status s = list.get(0);
        assertTrue("Status should be instance of " + expectedClass.getSimpleName(),
                expectedClass.isInstance(s));
        assertEquals(expectedMessage, s.getMessage());
        assertEquals(expectedOrigin, s.getOrigin());
        assertEquals(expectedThrowable, s.getThrowable());
    }

    // ----------------------------------------------------------------------
    // Tests for setContext / getContext
    // ----------------------------------------------------------------------
    @Test
    public void testSetContextWhenNullAndSameInstance() {
        ContextAwareImpl i = new ContextAwareImpl(null, origin);
        SimpleContext c1 = new SimpleContext();
        i.setContext(c1);
        assertSame(c1, i.getContext());

        // Setting the same instance again must be a no‑op, not an exception
        i.setContext(c1);
        assertSame(c1, i.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContextDifferentInstanceThrows() {
        SimpleContext c1 = new SimpleContext();
        SimpleContext c2 = new SimpleContext();
        ContextAwareImpl i = new ContextAwareImpl(c1, origin);
        // This should throw because the context is already set to a different instance
        i.setContext(c2);
    }

    // ----------------------------------------------------------------------
    // Tests for getStatusManager
    // ----------------------------------------------------------------------
    @Test
    public void testGetStatusManagerReturnsNullWhenNoContext() {
        ContextAwareImpl i = new ContextAwareImpl(null, origin);
        assertNull(i.getStatusManager());
    }

    @Test
    public void testGetStatusManagerReturnsContextManager() {
        assertSame(context.getStatusManager(), impl.getStatusManager());
    }

    // ----------------------------------------------------------------------
    // Tests for addStatus (delegation and no‑context warning)
    // ----------------------------------------------------------------------
    @Test
    public void testAddStatusDelegatesToStatusManager() {
        InfoStatus status = new InfoStatus("delegated", origin);
        impl.addStatus(status);
        List<Status> stored = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList();
        assertEquals(1, stored.size());
        assertSame(status, stored.get(0));
    }

    @Test
    public void testAddStatusWithoutContextPrintsOnlyOnce() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            ContextAwareImpl i = new ContextAwareImpl(null, origin);
            i.addStatus(new InfoStatus("first", origin));
            i.addStatus(new InfoStatus("second", origin));

            String output = baos.toString();
            // The warning should appear only once
            int occurrences = output.split("LOGBACK: No context given for").length - 1;
            assertEquals("Warning should be printed exactly once", 1, occurrences);
            assertTrue(output.contains("LOGBACK: No context given for"));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }

    // ----------------------------------------------------------------------
    // Tests for addInfo / addWarn / addError (message only)
    // ----------------------------------------------------------------------
    @Test
    public void testAddInfoCreatesInfoStatus() {
        impl.addInfo("info message");
        assertStatus(InfoStatus.class, "info message", origin, null);
    }

    @Test
    public void testAddInfoWithThrowableCreatesInfoStatus() {
        RuntimeException ex = new RuntimeException("boom");
        impl.addInfo("info with ex", ex);
        assertStatus(InfoStatus.class, "info with ex", origin, ex);
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        impl.addWarn("warn message");
        assertStatus(WarnStatus.class, "warn message", origin, null);
    }

    @Test
    public void testAddWarnWithThrowableCreatesWarnStatus() {
        IllegalArgumentException ex = new IllegalArgumentException("bad");
        impl.addWarn("warn with ex", ex);
        assertStatus(WarnStatus.class, "warn with ex", origin, ex);
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        impl.addError("error message");
        assertStatus(ErrorStatus.class, "error message", origin, null);
    }

    @Test
    public void testAddErrorWithThrowableCreatesErrorStatus() {
        NullPointerException ex = new NullPointerException("null");
        impl.addError("error with ex", ex);
        assertStatus(ErrorStatus.class, "error with ex", origin, ex);
    }

    // ----------------------------------------------------------------------
    // Verify that the origin supplied in the constructor is used for all statuses
    // ----------------------------------------------------------------------
    @Test
    public void testOriginIsPreservedAcrossAllStatusTypes() {
        Object customOrigin = new Object();
        ContextAwareImpl customImpl = new ContextAwareImpl(context, customOrigin);

        customImpl.addInfo("msg1");
        customImpl.addWarn("msg2");
        customImpl.addError("msg3");

        List<Status> stored = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList();
        assertEquals(3, stored.size());
        for (Status s : stored) {
            assertSame("Origin must be the one supplied at construction", customOrigin, s.getOrigin());
        }
    }
}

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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ContextAwareBaseTest {

    /** Simple in‑memory implementation of {@link StatusManager} used only for the tests. */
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
            statuses.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return Collections.emptyList();
        }
    }

    /** Minimal {@link Context} implementation that only supplies a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // ----- the remaining methods are not required for the current test suite -----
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

    /** Exposes the protected {@code getDeclaredOrigin()} for assertions. */
    private static class TestableContextAwareBase extends ContextAwareBase {
        TestableContextAwareBase() { super(); }
        TestableContextAwareBase(ContextAware declaredOrigin) { super(declaredOrigin); }

        Object getOrigin() {
            return super.getDeclaredOrigin();
        }
    }

    private TestableContextAwareBase subject;
    private SimpleContext context;
    private SimpleStatusManager statusManager;

    @Before
    public void setUp() {
        subject = new TestableContextAwareBase();
        context = new SimpleContext();
        statusManager = (SimpleStatusManager) context.getStatusManager();
    }

    /** 1. Verify that the default constructor sets the declared origin to the instance itself. */
    @Test
    public void testDeclaredOriginIsSelf() {
        assertSame(subject, subject.getOrigin());
    }

    /** 2. Basic setContext / getContext behaviour. */
    @Test
    public void testSetAndGetContext() {
        assertNull(subject.getContext());
        subject.setContext(context);
        assertSame(context, subject.getContext());
    }

    /** 3. setContext may be called a second time with the *same* Context instance without error. */
    @Test
    public void testSetContextSameInstanceTwice() {
        subject.setContext(context);
        // second call with the same instance must not throw
        subject.setContext(context);
        assertSame(context, subject.getContext());
    }

    /** 4. setContext with a different Context after one has already been set must throw IllegalStateException. */
    @Test(expected = IllegalStateException.class)
    public void testSetContextDifferentInstanceThrows() {
        subject.setContext(context);
        Context another = new SimpleContext();
        subject.setContext(another); // should fail
    }

    /** 5. getStatusManager returns null when no Context has been set. */
    @Test
    public void testGetStatusManagerWhenNoContext() {
        assertNull(subject.getStatusManager());
    }

    /** 6. getStatusManager returns the manager supplied by the attached Context. */
    @Test
    public void testGetStatusManagerWhenContextSet() {
        subject.setContext(context);
        assertSame(statusManager, subject.getStatusManager());
    }

    /** 7. addStatus forwards the status to the StatusManager when a Context is present. */
    @Test
    public void testAddStatusWithContext() {
        subject.setContext(context);
        Status dummy = new InfoStatus("dummy", subject);
        subject.addStatus(dummy);
        assertEquals(1, statusManager.getCount());
        assertSame(dummy, statusManager.getCopyOfStatusList().get(0));
    }

    /** 8. addStatus without a Context prints a warning only once. */
    @Test
    public void testAddStatusWithoutContextPrintsWarningOnce() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // first call – warning should be printed
            subject.addInfo("first message");
            String firstOutput = baos.toString();
            assertTrue(firstOutput.contains("LOGBACK: No context given for"));

            // reset stream for second call
            baos.reset();

            // second call – no additional warning
            subject.addInfo("second message");
            String secondOutput = baos.toString();
            assertEquals("", secondOutput);
        } finally {
            System.setOut(originalOut);
        }
    }

    /** 9. addInfo creates an InfoStatus with the correct message and origin. */
    @Test
    public void testAddInfoCreatesInfoStatus() {
        subject.setContext(context);
        String msg = "information";
        subject.addInfo(msg);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame(subject.getOrigin(), s.getOrigin());
        assertNull(s.getThrowable());
    }

    /** 10. addInfo(msg, throwable) creates an InfoStatus that stores the throwable. */
    @Test
    public void testAddInfoWithThrowable() {
        subject.setContext(context);
        String msg = "info with exception";
        RuntimeException ex = new RuntimeException("boom");
        subject.addInfo(msg, ex);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    /** 11. addWarn creates a WarnStatus with correct data. */
    @Test
    public void testAddWarnCreatesWarnStatus() {
        subject.setContext(context);
        String msg = "warning";
        subject.addWarn(msg);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(subject.getOrigin(), s.getOrigin());
        assertNull(s.getThrowable());
    }

    /** 12. addWarn(msg, throwable) stores the throwable inside the WarnStatus. */
    @Test
    public void testAddWarnWithThrowable() {
        subject.setContext(context);
        String msg = "warn with ex";
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        subject.addWarn(msg, ex);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    /** 13. addError creates an ErrorStatus with correct data. */
    @Test
    public void testAddErrorCreatesErrorStatus() {
        subject.setContext(context);
        String msg = "error occurred";
        subject.addError(msg);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(subject.getOrigin(), s.getOrigin());
        assertNull(s.getThrowable());
    }

    /** 14. addError(msg, throwable) stores the throwable inside the ErrorStatus. */
    @Test
    public void testAddErrorWithThrowable() {
        subject.setContext(context);
        String msg = "critical failure";
        NullPointerException ex = new NullPointerException("null");
        subject.addError(msg, ex);

        assertEquals(1, statusManager.getCount());
        Status s = statusManager.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
    }
}

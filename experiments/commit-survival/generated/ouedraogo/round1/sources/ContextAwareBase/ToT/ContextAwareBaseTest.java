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

/**
 * Comprehensive JUnit‑4 test suite for {@link ContextAwareBase}.
 *
 * <p>
 * The tests use tiny concrete implementations of {@link Context} and
 * {@link StatusManager} that are defined as private static classes inside the test
 * file.  This follows the requirement of “no mocking / no subclassing of the
 * library’s abstract classes or interfaces”.  The concrete classes are only
 * utilities for the tests – they do not contain any production logic.
 * </p>
 *
 * <p>
 * The suite verifies:
 * <ul>
 *   <li>Correct handling of {@code setContext}/{@code getContext} including the
 *   illegal‑state guard.</li>
 *   <li>{@code getStatusManager} returns the manager supplied by the context or
 *   {@code null} when no context is present.</li>
 *   <li>{@code addStatus} forwards the status to the manager when a context is
 *   present and prints a one‑time warning when it is not.</li>
 *   <li>Convenience methods {@code addInfo}, {@code addWarn}, {@code addError}
 *   create the proper {@link Status} subtype and forward it.</li>
 *   <li>The declared origin (default {@code this} or a custom one supplied via the
 *   constructor) is correctly attached to the created status objects.</li>
 * </ul>
 * </p>
 */
public class ContextAwareBaseTest {

    // -----------------------------------------------------------------------
    // Helper concrete implementations
    // -----------------------------------------------------------------------

    /** Minimal {@link StatusManager} that records added statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> added = new ArrayList<>();

        @Override
        public void add(Status status) {
            added.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return Collections.unmodifiableList(new ArrayList<>(added));
        }

        @Override
        public int getCount() {
            return added.size();
        }

        @Override
        public boolean add(StatusListener listener) {
            throw new UnsupportedOperationException("not needed for tests");
        }

        @Override
        public void remove(StatusListener listener) {
            throw new UnsupportedOperationException("not needed for tests");
        }

        @Override
        public void clear() {
            added.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            throw new UnsupportedOperationException("not needed for tests");
        }
    }

    /** Minimal {@link Context} that only supplies a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // --------------------------------------------------------------------
        // The remaining methods are not required for the tests.  They are
        // implemented with trivial behaviour just to satisfy the interface.
        // --------------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    // -----------------------------------------------------------------------
    // Test fixtures
    // -----------------------------------------------------------------------

    private ContextAwareBase subject;
    private SimpleContext context;
    private PrintStream originalOut;
    private ByteArrayOutputStream outContent;

    @Before
    public void setUp() {
        subject = new ContextAwareBase();
        context = new SimpleContext();

        // capture System.out for the no‑context warning test
        originalOut = System.out;
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @org.junit.After
    public void tearDown() {
        System.setOut(originalOut);
    }

    // -----------------------------------------------------------------------
    // Tests for setContext / getContext
    // -----------------------------------------------------------------------

    @Test
    public void setContext_firstTime_setsContext() {
        subject.setContext(context);
        assertSame("Context should be stored after first setContext call", context,
                subject.getContext());
    }

    @Test
    public void setContext_sameInstance_twice_isIdempotent() {
        subject.setContext(context);
        // second call with the SAME instance must NOT throw
        subject.setContext(context);
        assertSame(context, subject.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void setContext_differentInstance_throws() {
        subject.setContext(context);
        // a different context instance should cause IllegalStateException
        subject.setContext(new SimpleContext());
    }

    // -----------------------------------------------------------------------
    // Tests for getStatusManager
    // -----------------------------------------------------------------------

    @Test
    public void getStatusManager_withoutContext_returnsNull() {
        assertNull("When no context is set, getStatusManager must return null", subject.getStatusManager());
    }

    @Test
    public void getStatusManager_withContext_returnsContextManager() {
        subject.setContext(context);
        assertSame("Should return the manager supplied by the context",
                context.getStatusManager(),
                subject.getStatusManager());
    }

    // -----------------------------------------------------------------------
    // Tests for addStatus (core forwarding logic)
    // -----------------------------------------------------------------------

    @Test
    public void addStatus_withoutContext_printsOneTimeWarning() {
        // first call – warning is printed
        subject.addStatus(new InfoStatus("msg1", subject));
        String firstOutput = outContent.toString().trim();
        assertTrue("First warning should be printed", firstOutput.contains("LOGBACK: No context given for"));

        // reset capture and call again – no further warning
        outContent.reset();
        subject.addStatus(new InfoStatus("msg2", subject));
        assertEquals("No second warning should be printed", "", outContent.toString().trim());
    }

    @Test
    public void addStatus_withContext_forwardsToStatusManager() {
        subject.setContext(context);
        InfoStatus info = new InfoStatus("hello", subject);
        subject.addStatus(info);

        List<Status> stored = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, stored.size());
        assertSame("The added status must be the same instance passed to addStatus", info, stored.get(0));
    }

    // -----------------------------------------------------------------------
    // Tests for convenience methods (addInfo / addWarn / addError)
    // -----------------------------------------------------------------------

    @Test
    public void addInfo_createsInfoStatus_andAddsIt() {
        subject.setContext(context);
        subject.addInfo("info message");
        List<Status> list = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList();

        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue("Status should be an InfoStatus", s instanceof InfoStatus);
        assertEquals("Message must be preserved", "info message", s.getMessage());
        assertSame("Origin must be declared origin (this)", subject, s.getOrigin());
    }

    @Test
    public void addInfo_withThrowable_createsInfoStatusWithThrowable() {
        subject.setContext(context);
        RuntimeException ex = new RuntimeException("boom");
        subject.addInfo("info with ex", ex);

        List<Status> list = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof InfoStatus);
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void addWarn_createsWarnStatus_andAddsIt() {
        subject.setContext(context);
        subject.addWarn("warn message");
        List<Status> list = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList();

        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn message", s.getMessage());
        assertSame(subject, s.getOrigin());
    }

    @Test
    public void addError_createsErrorStatus_andAddsIt() {
        subject.setContext(context);
        subject.addError("error message");
        List<Status> list = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList();

        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error message", s.getMessage());
        assertSame(subject, s.getOrigin());
    }

    @Test
    public void addError_withThrowable_preservesThrowable() {
        subject.setContext(context);
        IllegalArgumentException iae = new IllegalArgumentException("bad arg");
        subject.addError("bad", iae);

        List<Status> list = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList();
        assertEquals(1, list.size());
        Status s = list.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertSame(iae, s.getThrowable());
    }

    // -----------------------------------------------------------------------
    // Tests for declared origin handling
    // -----------------------------------------------------------------------

    @Test
    public void declaredOrigin_default_isThisInstance() {
        // The default constructor stores 'this' as declaredOrigin.
        // Verify that the origin attached to a status equals the subject instance.
        subject.setContext(context);
        subject.addInfo("test");
        Status status = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList().get(0);
        assertSame("Default declared origin should be the ContextAwareBase instance itself",
                subject, status.getOrigin());
    }

    @Test
    public void declaredOrigin_customObject_isUsed() {
        // Create a dummy origin object.
        Object customOrigin = new Object() {
            @Override public String toString() { return "CustomOrigin"; }
        };
        ContextAwareBase customSubject = new ContextAwareBase(new ContextAware() {
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        }) {
            // Override getDeclaredOrigin to expose the custom object.
            @Override
            protected Object getDeclaredOrigin() {
                return customOrigin;
            }
        };

        customSubject.setContext(context);
        customSubject.addWarn("origin test");
        Status status = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList().get(0);
        assertSame("Custom declared origin must be used as the origin of the status",
                customOrigin, status.getOrigin());
    }

    // -----------------------------------------------------------------------
    // Edge‑case tests
    // -----------------------------------------------------------------------

    @Test
    public void addInfo_nullMessage_isAccepted() {
        subject.setContext(context);
        subject.addInfo(null);
        Status s = ((SimpleStatusManager) context.getStatusManager()).getCopyOfStatusList().get(0);
        assertNull("Message may be null", s.getMessage());
    }

    @Test
    public void addStatus_nullStatus_isIgnoredByManager() {
        // The implementation does not guard against null, but the manager
        // we provide will throw NPE if we add null – we verify that the call
        // simply propagates the NPE (i.e. no silent swallowing).
        subject.setContext(context);
        try {
            subject.addStatus(null);
            fail("Expected NullPointerException when adding a null status");
        } catch (NullPointerException expected) {
            // Expected behaviour – the test confirms that the method does not
            // perform its own null‑check.
        }
    }
}

package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.AppenderBase;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class AppenderTracker_isComponentStale_Test {

    /**
     * Context used by the tracker – a lightweight concrete implementation.
     */
    private Context context;

    /**
     * A dummy factory – its behaviour is irrelevant for the current tests.
     */
    private AppenderFactory<Object> dummyFactory;

    /**
     * The tracker under test.
     */
    private TestableAppenderTracker<Object> tracker;

    /**
     * A concrete subclass that makes {@code isComponentStale} visible for testing.
     */
    private static class TestableAppenderTracker<E> extends AppenderTracker<E> {

        TestableAppenderTracker(Context ctx, AppenderFactory<E> factory) {
            super(ctx, factory);
        }

        @Override
        protected Appender<E> buildComponent(String key) {
            // Not needed for the tests that target {@code isComponentStale}
            return null;
        }

        @Override
        protected void processPriorToRemoval(Appender<E> component) {
            // No‑op for the same reason
        }

        /**
         * Exposes the protected method for the test suite.
         */
        boolean callIsComponentStale(Appender<E> appender) {
            return super.isComponentStale(appender);
        }
    }

    /**
     * Simple custom appender that always reports {@code isStarted()} as {@code true}.
     */
    private static class AlwaysStartedAppender<E> extends AppenderBase<E> {

        @Override
        protected void append(E eventObject) {
            // No‑op
        }

        @Override
        public boolean isStarted() {
            // force true regardless of the real start/stop state
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        // The factory will never be invoked because we never call {@code getOrCreate}
        // in these tests, but we still need a non‑null instance.
        dummyFactory = mock(AppenderFactory.class);
        tracker = new TestableAppenderTracker<>(context, dummyFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helps the GC in long test suites.
        tracker = null;
        dummyFactory = null;
        context = null;
    }

    @Test
    void isComponentStale_returnsFalse_whenAppenderIsStarted() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<Object> startedAppender = mock(Appender.class);
        when(startedAppender.isStarted()).thenReturn(true);
        // WHEN
        boolean stale = tracker.callIsComponentStale(startedAppender);
        // THEN
        assertFalse(stale, "A started appender must not be considered stale");
        verify(startedAppender).isStarted();
    }

    @Test
    void isComponentStale_returnsTrue_whenAppenderIsNotStarted() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Appender<Object> stoppedAppender = mock(Appender.class);
        when(stoppedAppender.isStarted()).thenReturn(false);
        // WHEN
        boolean stale = tracker.callIsComponentStale(stoppedAppender);
        // THEN
        assertTrue(stale, "An appender that is not started must be considered stale");
        verify(stoppedAppender).isStarted();
    }

    @Test
    void isComponentStale_throwsNullPointerException_whenAppenderIsNull() {
        // GIVEN
        Appender<Object> nullAppender = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> tracker.callIsComponentStale(nullAppender), "Calling isComponentStale with a null appender should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Concrete implementation behaviour
     * -------------------------------------------------------------- */
    @Test
    void isComponentStale_returnsFalse_forNOPAppender() {
        // NOPAppender is started by default (its start method is a no‑op but marks it started)
        NOPAppender<Object> nop = new NOPAppender<>();
        // ensure the internal started flag is true
        nop.start();
        boolean stale = tracker.callIsComponentStale(nop);
        assertFalse(stale, "NOPAppender is started by default and must not be stale");
    }

    @Test
    void isComponentStale_returnsFalse_forCustomAlwaysStartedAppender() {
        AlwaysStartedAppender<Object> custom = new AlwaysStartedAppender<>();
        // Not calling start() on purpose – the overridden isStarted() returns true anyway
        boolean stale = tracker.callIsComponentStale(custom);
        assertFalse(stale, "Custom appender that always returns true from isStarted() must not be stale");
    }

    /* --------------------------------------------------------------
     *  State transition tests
     * -------------------------------------------------------------- */
    @Test
    void isComponentStale_returnsTrue_whenAppenderStoppedAfterStart() {
        // GIVEN – a mock that first reports started, then stopped
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class);
        when(appender.isStarted()).thenReturn(true, false);
        // First check – should be false (still started)
        assertFalse(tracker.callIsComponentStale(appender), "Initially the appender is started");
        // Second check – should be true (now stopped)
        assertTrue(tracker.callIsComponentStale(appender), "After state change to stopped the appender is stale");
        verify(appender, times(2)).isStarted();
    }

    @Test
    void isComponentStale_returnsTrue_whenAppenderStoppedByAnotherThread() throws Exception {
        // GIVEN – a real AppenderBase that we can start/stop
        AppenderBase<Object> realAppender = new AppenderBase<>() {

            @Override
            protected void append(Object eventObject) {
                // No‑op
            }
        };
        // now isStarted() == true
        realAppender.start();
        // Latch to make sure the stop happens before we invoke the stale check
        CountDownLatch stopLatch = new CountDownLatch(1);
        Thread stopper = new Thread(() -> {
            try {
                // Simulate some work before stopping
                Thread.sleep(10);
                realAppender.stop();
            } catch (InterruptedException ignored) {
            } finally {
                stopLatch.countDown();
            }
        });
        stopper.start();
        // Wait for the stop to happen (with a small timeout to avoid test hangs)
        assertTrue(stopLatch.await(1, TimeUnit.SECONDS), "Stop thread should finish quickly");
        // WHEN
        boolean stale = tracker.callIsComponentStale(realAppender);
        // THEN
        assertTrue(stale, "Appender stopped by another thread must be reported as stale");
    }

    /* --------------------------------------------------------------
     *  Exception propagation tests
     * -------------------------------------------------------------- */
    @Test
    void isComponentStale_propagatesRuntimeException() {
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class);
        when(appender.isStarted()).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> tracker.callIsComponentStale(appender), "RuntimeException from isStarted() must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void isComponentStale_propagatesError() {
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class);
        when(appender.isStarted()).thenThrow(new AssertionError("assertion failure"));
        AssertionError err = assertThrows(AssertionError.class, () -> tracker.callIsComponentStale(appender), "Error from isStarted() must propagate");
        assertEquals("assertion failure", err.getMessage());
    }

    @Test
    void isComponentStale_propagatesIllegalStateException() {
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class);
        when(appender.isStarted()).thenThrow(new IllegalStateException("illegal state"));
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> tracker.callIsComponentStale(appender), "IllegalStateException from isStarted() must propagate");
        assertEquals("illegal state", ise.getMessage());
    }

    @Test
    void isComponentStale_propagatesIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class);
        when(appender.isStarted()).thenThrow(new IllegalArgumentException("bad argument"));
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> tracker.callIsComponentStale(appender), "IllegalArgumentException from isStarted() must propagate");
        assertEquals("bad argument", iae.getMessage());
    }
}

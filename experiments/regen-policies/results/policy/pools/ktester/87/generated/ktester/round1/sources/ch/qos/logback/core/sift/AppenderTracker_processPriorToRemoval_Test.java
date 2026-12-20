package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.AppenderBase;

@ExtendWith(MockitoExtension.class)
class AppenderTracker_processPriorToRemoval_Test {

    private static Context context;

    private TestableAppenderTracker<Object> tracker;

    @Mock
    private AppenderFactory<Object> // not used directly in these tests
    mockFactory;

    /**
     * Minimal concrete subclass that makes the protected method public for the test.
     */
    private static class TestableAppenderTracker<E> extends AppenderTracker<E> {

        TestableAppenderTracker(Context context, AppenderFactory<E> appenderFactory) {
            super(context, appenderFactory);
        }

        /**
         * Delegates to the superclass implementation.
         */
        void invokeProcessPriorToRemoval(Appender<E> component) {
            super.processPriorToRemoval(component);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a real Context implementation is sufficient for the tracker constructor
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh tracker for each test to avoid cross‑test state leakage
        tracker = new TestableAppenderTracker<>(context, mockFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to release, but verify that no unexpected interactions happened
        // on the mock factory (it should never be called in these tests)
        verifyNoInteractions(mockFactory);
    }

    @Test
    void processPriorToRemovalStopsAppender() {
        // GIVEN: a mock appender that we can verify interactions on
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        // WHEN: the protected method is invoked via the testable subclass
        tracker.invokeProcessPriorToRemoval(mockAppender);
        // THEN: the appender's stop() method must have been called exactly once
        verify(mockAppender, times(1)).stop();
        verifyNoMoreInteractions(mockAppender);
    }

    @Test
    void processPriorToRemovalWithNullAppenderThrowsNPE() {
        // GIVEN: a null reference
        Appender<Object> nullAppender = null;
        // WHEN / THEN: invoking the method should throw a NullPointerException
        Assertions.assertThrows(NullPointerException.class, () -> tracker.invokeProcessPriorToRemoval(nullAppender));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void processPriorToRemovalWhenStopThrowsRuntimeExceptionPropagates() {
        // GIVEN: an appender whose stop() throws a RuntimeException
        Appender<Object> throwingAppender = new AppenderBase<Object>() {

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // ensure proper lifecycle handling
                super.stop();
                throw new RuntimeException("boom");
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op
            }
        };
        // WHEN / THEN: the RuntimeException should be propagated
        RuntimeException ex = Assertions.assertThrows(RuntimeException.class, () -> tracker.invokeProcessPriorToRemoval(throwingAppender));
        Assertions.assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void processPriorToRemovalWhenStopThrowsErrorPropagates() {
        // GIVEN: an appender whose stop() throws an AssertionError
        Appender<Object> errorAppender = new AppenderBase<Object>() {

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                super.stop();
                throw new AssertionError("assertion failed");
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op
            }
        };
        // WHEN / THEN: the AssertionError should be propagated
        AssertionError err = Assertions.assertThrows(AssertionError.class, () -> tracker.invokeProcessPriorToRemoval(errorAppender));
        Assertions.assertEquals("assertion failed", err.getMessage());
    }
}

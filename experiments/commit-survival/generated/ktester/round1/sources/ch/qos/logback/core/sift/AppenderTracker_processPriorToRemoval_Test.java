package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.helpers.NOPAppender;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AppenderTracker_processPriorToRemoval_Test {

    private static Context context;

    private TestAppenderTracker<Object> tracker;

    @Mock
    private AppenderFactory<Object> // not used in this test
    mockFactory;

    /**
     * Minimal concrete subclass that makes the protected method reachable.
     */
    private static class TestAppenderTracker<E> extends AppenderTracker<E> {

        TestAppenderTracker(Context context, AppenderFactory<E> factory) {
            super(context, factory);
        }

        /**
         * Delegates to the protected {@code processPriorToRemoval}.
         */
        void invokeProcessPriorToRemoval(Appender<E> appender) {
            super.processPriorToRemoval(appender);
        }
    }

    /**
     * Custom unchecked exception used for one of the test cases.
     */
    static class MyRuntimeException extends RuntimeException {

        MyRuntimeException(String msg) {
            super(msg);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Shared immutable resources can be created here.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh tracker instance for each test to avoid cross‑test contamination.
        tracker = new TestAppenderTracker<>(context, mockFactory);
    }

    @Test
    void processPriorToRemovalStopsGivenAppender() {
        // GIVEN: a mock appender that is not started/stopped yet.
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        // WHEN: the protected method is invoked via the test subclass.
        tracker.invokeProcessPriorToRemoval(mockAppender);
        // THEN: the appender's stop() method must be called exactly once.
        verify(mockAppender, times(1)).stop();
        // No other interactions should have occurred.
        verifyNoMoreInteractions(mockAppender);
    }

    /* --------------------------------------------------------------
     *  Null component – should result in NPE (the natural outcome of
     *  invoking a method on a null reference).
     * -------------------------------------------------------------- */
    @Test
    void processPriorToRemoval_nullComponent_throwsNPE() {
        // GIVEN: a null reference.
        Appender<Object> nullAppender = null;
        // WHEN / THEN: invoking the method must throw NullPointerException.
        assertThrows(NullPointerException.class, () -> tracker.invokeProcessPriorToRemoval(nullAppender));
    }

    /* --------------------------------------------------------------
     *  NOPAppender – its stop() is a no‑op, no exception should be thrown.
     * -------------------------------------------------------------- */
    @Test
    void processPriorToRemoval_NOPAppender_noException() {
        // GIVEN: a real NOPAppender instance.
        NOPAppender<Object> nopAppender = new NOPAppender<>();
        // WHEN: invoke the method – it should simply return.
        assertDoesNotThrow(() -> tracker.invokeProcessPriorToRemoval(nopAppender));
        // THEN: NOPAppender should be marked as stopped after stop().
        // NOPAppender inherits the 'started' flag from AppenderBase.
        assertFalse(nopAppender.isStarted(), "NOPAppender should be stopped after stop()");
    }

    /* --------------------------------------------------------------
     *  stop() throws various unchecked exceptions / errors – they must
     *  propagate unchanged.
     * -------------------------------------------------------------- */
    @Test
    void processPriorToRemoval_stopThrowsIllegalStateException_propagates() {
        // GIVEN: mock whose stop() throws IllegalStateException.
        @SuppressWarnings("unchecked")
        Appender<Object> mock = mock(Appender.class);
        doThrow(new IllegalStateException("illegal state")).when(mock).stop();
        // WHEN / THEN: the exception propagates.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> tracker.invokeProcessPriorToRemoval(mock));
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    void processPriorToRemoval_stopThrowsNullPointerException_propagates() {
        @SuppressWarnings("unchecked")
        Appender<Object> mock = mock(Appender.class);
        doThrow(new NullPointerException("null pointer")).when(mock).stop();
        NullPointerException ex = assertThrows(NullPointerException.class, () -> tracker.invokeProcessPriorToRemoval(mock));
        assertEquals("null pointer", ex.getMessage());
    }

    @Test
    void processPriorToRemoval_stopThrowsAssertionError_propagates() {
        @SuppressWarnings("unchecked")
        Appender<Object> mock = mock(Appender.class);
        doThrow(new AssertionError("assertion failed")).when(mock).stop();
        AssertionError err = assertThrows(AssertionError.class, () -> tracker.invokeProcessPriorToRemoval(mock));
        assertEquals("assertion failed", err.getMessage());
    }

    @Test
    void processPriorToRemoval_stopThrowsOutOfMemoryError_propagates() {
        @SuppressWarnings("unchecked")
        Appender<Object> mock = mock(Appender.class);
        doThrow(new OutOfMemoryError("oom")).when(mock).stop();
        OutOfMemoryError err = assertThrows(OutOfMemoryError.class, () -> tracker.invokeProcessPriorToRemoval(mock));
        assertEquals("oom", err.getMessage());
    }

    @Test
    void processPriorToRemoval_stopThrowsCustomRuntimeException_propagates() {
        @SuppressWarnings("unchecked")
        Appender<Object> mock = mock(Appender.class);
        doThrow(new MyRuntimeException("my runtime")).when(mock).stop();
        MyRuntimeException ex = assertThrows(MyRuntimeException.class, () -> tracker.invokeProcessPriorToRemoval(mock));
        assertEquals("my runtime", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Verify that stop() is invoked exactly once even when it throws.
     * -------------------------------------------------------------- */
    @Test
    void processPriorToRemoval_stopThrowsButCalledExactlyOnce() {
        @SuppressWarnings("unchecked")
        Appender<Object> mock = mock(Appender.class);
        doThrow(new IllegalStateException("boom")).when(mock).stop();
        assertThrows(IllegalStateException.class, () -> tracker.invokeProcessPriorToRemoval(mock));
        // stop() must still have been called only once.
        verify(mock, times(1)).stop();
        verifyNoMoreInteractions(mock);
    }
}

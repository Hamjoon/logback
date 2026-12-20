package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderTracker_isComponentStale_Test {

    // -----------------------------------------------------------------------
    static Context context;

    static AppenderFactory<Object> dummyFactory;

    AppenderTracker<Object> tracker;

    @Mock
    Appender<Object> // will return true for isStarted()
    startedAppender;

    @Mock
    Appender<Object> // will return false for isStarted()
    stoppedAppender;

    /**
     * A minimal concrete subclass that simply forwards the protected
     * {@code isComponentStale} method as a public one.
     */
    static class TestableAppenderTracker<E> extends AppenderTracker<E> {

        TestableAppenderTracker(Context context, AppenderFactory<E> factory) {
            super(context, factory);
        }

        @Override
        protected Appender<E> buildComponent(String key) {
            // Not needed for the current tests – return null.
            return null;
        }

        @Override
        protected void processPriorToRemoval(Appender<E> component) {
            // No‑op for the current tests.
        }

        /**
         * Expose the protected method for testing.
         */
        public boolean isComponentStalePublic(Appender<E> appender) {
            return super.isComponentStale(appender);
        }
    }

    /**
     * Helper holder for parameterised exception tests.
     */
    private static class ExceptionCase {

        final Class<? extends Exception> exceptionClass;

        final Exception exception;

        ExceptionCase(Class<? extends Exception> exceptionClass, Exception exception) {
            this.exceptionClass = exceptionClass;
            this.exception = exception;
        }

        @Override
        public String toString() {
            return exceptionClass.getSimpleName();
        }
    }

    // -----------------------------------------------------------------------
    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        // A dummy factory that never gets called in these tests.
        dummyFactory = new AppenderFactory<Object>() {

            @Override
            public Appender<Object> buildAppender(Context ctx, String discriminatingValue) throws JoranException {
                // Return a simple NOP appender – it will never be used.
                return new NOPAppender<>();
            }
        };
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the tracker with the dummy factory.
        tracker = new TestableAppenderTracker<>(context, dummyFactory);
        // Configure mock behaviour using lenient stubbing so that tests
        // which do not touch a particular mock do not trigger
        // UnnecessaryStubbingException.
        lenient().when(startedAppender.isStarted()).thenReturn(true);
        lenient().when(stoppedAppender.isStarted()).thenReturn(false);
    }

    // -----------------------------------------------------------------------
    private static Stream<ExceptionCase> exceptionProvider() {
        return Stream.of(new ExceptionCase(RuntimeException.class, new RuntimeException("boom")), new ExceptionCase(IllegalStateException.class, new IllegalStateException("illegal")));
    }

    // -----------------------------------------------------------------------
    @Test
    void whenAppenderIsStarted_isComponentStaleReturnsFalse() {
        // GIVEN – a started appender (mocked above)
        // WHEN
        boolean stale = ((TestableAppenderTracker<Object>) tracker).isComponentStalePublic(startedAppender);
        // THEN
        assertFalse(stale, "A started appender must not be considered stale");
        // Verify that the tracker does not call any other method on the mock.
        verify(startedAppender, times(1)).isStarted();
        verifyNoMoreInteractions(startedAppender);
    }

    @Test
    void whenAppenderIsNotStarted_isComponentStaleReturnsTrue() {
        // GIVEN – a stopped appender (mocked above)
        // WHEN
        boolean stale = ((TestableAppenderTracker<Object>) tracker).isComponentStalePublic(stoppedAppender);
        // THEN
        assertTrue(stale, "An appender that is not started must be considered stale");
        verify(stoppedAppender, times(1)).isStarted();
        verifyNoMoreInteractions(stoppedAppender);
    }

    @Test
    void isComponentStaleDoesNotAlterTrackerState() {
        // GIVEN
        int initialCount = tracker.getComponentCount();
        // WHEN – invoke the method with both kinds of appenders
        ((TestableAppenderTracker<Object>) tracker).isComponentStalePublic(startedAppender);
        ((TestableAppenderTracker<Object>) tracker).isComponentStalePublic(stoppedAppender);
        // THEN – the internal component map must remain untouched
        assertEquals(initialCount, tracker.getComponentCount(), "Calling isComponentStale must not modify the tracker's component collection");
    }

    /**
     * Null input must result in a NullPointerException because the method dereferences the argument.
     */
    @Test
    void whenAppenderIsNull_throwsNullPointerException() {
        // GIVEN a null reference
        Appender<Object> nullAppender = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ((TestableAppenderTracker<Object>) tracker).isComponentStalePublic(nullAppender), "Passing null should raise NPE");
    }

    /**
     * A freshly created NOPAppender is not started → stale.
     */
    @Test
    void nopAppenderFreshlyCreated_isStaleTrue() {
        // GIVEN a brand‑new NOPAppender (not started)
        NOPAppender<Object> nop = new NOPAppender<>();
        // WHEN
        boolean stale = ((TestableAppenderTracker<Object>) tracker).isComponentStalePublic(nop);
        // THEN
        assertTrue(stale, "A newly created NOPAppender must be considered stale");
    }

    /**
     * After explicitly starting a NOPAppender it reports started → not stale.
     */
    @Test
    void nopAppenderStarted_isStaleFalse() {
        // GIVEN a NOPAppender that has been started
        NOPAppender<Object> nop = new NOPAppender<>();
        // required before start()
        nop.setContext(context);
        nop.start();
        // WHEN
        boolean stale = ((TestableAppenderTracker<Object>) tracker).isComponentStalePublic(nop);
        // THEN
        assertFalse(stale, "A started NOPAppender must not be considered stale");
    }

    @ParameterizedTest(name = "{index} ⇒ throws {0}")
    @MethodSource("exceptionProvider")
    void whenAppenderThrowsException_isPropagated(ExceptionCase ec) {
        // GIVEN a mock that throws the supplied exception from isStarted()
        @SuppressWarnings("unchecked")
        Appender<Object> throwingAppender = mock(Appender.class);
        when(throwingAppender.isStarted()).thenThrow(ec.exception);
        // WHEN / THEN
        Exception thrown = assertThrows(ec.exceptionClass, () -> ((TestableAppenderTracker<Object>) tracker).isComponentStalePublic(throwingAppender), "Exception from appender.isStarted() must propagate unchanged");
        assertSame(ec.exception, thrown, "The same exception instance should be propagated");
    }
}

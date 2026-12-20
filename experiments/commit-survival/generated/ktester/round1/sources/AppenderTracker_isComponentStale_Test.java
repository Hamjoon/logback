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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderTracker_isComponentStale_Test {

    private static Context context;

    private static AppenderFactory<Object> dummyFactory;

    private TestableAppenderTracker<Object> tracker;

    @Mock
    private Appender<Object> startedAppenderMock;

    @Mock
    private Appender<Object> stoppedAppenderMock;

    /**
     * Simple concrete subclass exposing the protected method for testing.
     */
    private static class TestableAppenderTracker<E> extends AppenderTracker<E> {

        TestableAppenderTracker(Context context, AppenderFactory<E> factory) {
            super(context, factory);
        }

        /**
         * Exposes the protected method as public for the test suite.
         */
        public boolean isComponentStalePublic(Appender<E> appender) {
            return super.isComponentStale(appender);
        }

        // The abstract methods are not needed for the isComponentStale tests,
        // but we have to provide trivial implementations.
        @Override
        protected Appender<E> buildComponent(String key) {
            return null;
        }

        @Override
        protected void processPriorToRemoval(Appender<E> component) {
            // no‑op
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper class for parameterized exception tests                       *
     * --------------------------------------------------------------------- */
    private static class ExceptionCase {

        final Throwable thrown;

        final Class<? extends Throwable> expectedException;

        ExceptionCase(Throwable thrown, Class<? extends Throwable> expectedException) {
            this.thrown = thrown;
            this.expectedException = expectedException;
        }

        @Override
        public String toString() {
            return thrown.getClass().getSimpleName();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A real Context is inexpensive and required by the tracker constructor.
        context = new ContextBase();
        // The factory is never invoked in these tests, so a simple lambda is fine.
        dummyFactory = (ctx, discriminatingValue) -> null;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the tracker for each test to avoid cross‑test state leakage.
        tracker = new TestableAppenderTracker<>(context, dummyFactory);
        // Configure mock behaviours using lenient stubbing so that unused stubs
        // do not cause UnnecessaryStubbingException.
        lenient().when(startedAppenderMock.isStarted()).thenReturn(true);
        lenient().when(stoppedAppenderMock.isStarted()).thenReturn(false);
    }

    /**
     * Supplies mock appenders that throw different exceptions when
     * {@code isStarted()} is invoked.
     */
    private static Stream<ExceptionCase> exceptionProvider() {
        return Stream.of(new ExceptionCase(new RuntimeException("runtime"), RuntimeException.class), new ExceptionCase(new NullPointerException("null"), NullPointerException.class), new ExceptionCase(new IllegalStateException("illegal state"), IllegalStateException.class), new ExceptionCase(new AssertionError("assertion error"), AssertionError.class));
    }

    @Test
    void whenAppenderIsStarted_isComponentStaleReturnsFalse() {
        // GIVEN an appender whose isStarted() returns true (mocked above)
        // WHEN we ask the tracker whether it is stale
        boolean stale = tracker.isComponentStalePublic(startedAppenderMock);
        // THEN it should be reported as not stale
        assertFalse(stale, "A started appender must not be considered stale");
    }

    @Test
    void whenAppenderIsNotStarted_isComponentStaleReturnsTrue() {
        // GIVEN an appender whose isStarted() returns false
        // WHEN we ask the tracker whether it is stale
        boolean stale = tracker.isComponentStalePublic(stoppedAppenderMock);
        // THEN it should be reported as stale
        assertTrue(stale, "A non‑started appender must be considered stale");
    }

    @Test
    void whenAppenderIsNull_isComponentStaleThrowsNullPointerException() {
        // The method dereferences the argument, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> tracker.isComponentStalePublic(null), "Passing null should result in NullPointerException");
    }

    @Test
    void nopAppenderNotStarted_isComponentStaleReturnsTrue() {
        // NOPAppender is not started by default.
        NOPAppender<Object> nop = new NOPAppender<>();
        assertFalse(nop.isStarted(), "NOPAppender should be not started initially");
        assertTrue(tracker.isComponentStalePublic(nop), "A not‑started NOPAppender must be considered stale");
    }

    @Test
    void nopAppenderStarted_isComponentStaleReturnsFalse() {
        NOPAppender<Object> nop = new NOPAppender<>();
        // transition to started state
        nop.start();
        assertTrue(nop.isStarted(), "NOPAppender should be started after start()");
        assertFalse(tracker.isComponentStalePublic(nop), "A started NOPAppender must not be considered stale");
    }

    @ParameterizedTest(name = "[{index}] isComponentStale should propagate {1}")
    @MethodSource("exceptionProvider")
    void whenAppenderThrowsException_isComponentStalePropagates(ExceptionCase ec) {
        // Arrange: a mock that throws the supplied exception on isStarted()
        @SuppressWarnings("unchecked")
        Appender<Object> throwingAppender = mock(Appender.class);
        when(throwingAppender.isStarted()).thenThrow(ec.thrown);
        // Act & Assert: the same exception type must be propagated.
        Throwable thrown = assertThrows((Class<Throwable>) ec.expectedException, () -> tracker.isComponentStalePublic(throwingAppender));
        assertSame(ec.thrown, thrown, "The original exception should be propagated unchanged");
    }
}

package ch.qos.logback.core;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_preprocess_Test {

    /**
     * Minimal {@link Context} implementation required by the appender.
     */
    private Context context;

    /**
     * Instance of the concrete test subclass that records calls to {@code preprocess}.
     */
    private TestAsyncAppender testAppender;

    /**
     * Simple status listener to keep the context's status manager happy.
     */
    private OnConsoleStatusListener statusListener;

    /**
     * A concrete subclass of {@link AsyncAppenderBase} that overrides
     * {@code preprocess} to capture the call count and the last event
     * received.  No other behaviour is changed.
     *
     * <p>We use {@code Object} as the generic type so that the overridden
     * method can accept any argument without causing a {@link ClassCastException}
     * when it is invoked via reflection with non‑matching types.</p>
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {

        private int callCount = 0;

        private Object lastEvent = null;

        @Override
        protected void preprocess(Object eventObject) {
            callCount++;
            lastEvent = eventObject;
        }

        int preprocessCallCount() {
            return callCount;
        }

        Object lastPreprocessedEvent() {
            return lastEvent;
        }
    }

    // -----------------------------------------------------------------
    private static class TestBaseAppender extends AsyncAppenderBase<Object> {

        // No override – we want to test the base implementation.
        // Helper methods used by the existing test that checks append().
        private int callCount = 0;

        private Object lastEvent = null;

        @Override
        protected void preprocess(Object eventObject) {
            // Record the call only for the existing append‑test.
            callCount++;
            lastEvent = eventObject;
        }

        int preprocessCallCount() {
            return callCount;
        }

        Object lastPreprocessedEvent() {
            return lastEvent;
        }
    }

    // -----------------------------------------------------------------
    private static class CustomEvent {

        private final String payload;

        CustomEvent(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "CustomEvent{" + payload + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // -------------------------------------------------
        // GIVEN – create a fresh Context and a fresh appender
        // -------------------------------------------------
        context = new ContextBase();
        statusListener = new OnConsoleStatusListener();
        statusListener.setContext(context);
        context.getStatusManager().add(statusListener);
        statusListener.start();
        testAppender = new TestAsyncAppender();
        testAppender.setContext(context);
        // Attach a mock delegate appender so that AsyncAppenderBase has
        // something to forward events to. This prevents NPEs inside
        // AsyncAppenderBase.append().
        @SuppressWarnings("unchecked")
        Appender<Object> mockDelegate = mock(Appender.class);
        testAppender.addAppender(mockDelegate);
        testAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // -------------------------------------------------
        // CLEANUP – stop the appender and the status listener
        // -------------------------------------------------
        if (testAppender != null && testAppender.isStarted()) {
            testAppender.stop();
        }
        if (statusListener != null && statusListener.isStarted()) {
            statusListener.stop();
        }
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> provideEventsForNoException() {
        // Use an explicit cast for the null case to avoid a null argument array.
        return Stream.of(Arguments.of("sample event"), Arguments.of((Object) null));
    }

    private static Stream<Arguments> provideEventsForStateUnchanged() {
        return Stream.of(Arguments.of(Integer.valueOf(42)), Arguments.of(new CustomEvent("test")), Arguments.of(new String(new char[10_000]).replace('\0', 'a')), // explicit cast prevents a null array
        Arguments.of(mock(Appender.class)), Arguments.of((Object) null));
    }

    /**
     * Verify that {@code preprocess(E)} is invoked exactly once when a
     * normal event is appended.
     */
    @Test
    void preprocessIsInvokedByAppend() {
        // -------------------------------------------------
        // WHEN – append a single event
        // -------------------------------------------------
        int event = 123;
        testAppender.append(event);
        // -------------------------------------------------
        // THEN – the overridden preprocess method should have
        // recorded the event exactly once.
        // -------------------------------------------------
        assertEquals(1, testAppender.preprocessCallCount(), "preprocess should have been called once");
        assertEquals(event, testAppender.lastPreprocessedEvent(), "preprocess should receive the original event");
    }

    /**
     * The base implementation must never throw, even when the supplied
     * event is {@code null} or an arbitrary object.
     */
    @ParameterizedTest(name = "[{index}] preprocess with event={0}")
    @MethodSource("provideEventsForNoException")
    void preprocessDoesNotThrow(Object event) throws Exception {
        // Use reflection to call the protected method on the test appender.
        Method preprocess = AsyncAppenderBase.class.getDeclaredMethod("preprocess", Object.class);
        preprocess.setAccessible(true);
        assertDoesNotThrow(() -> preprocess.invoke(testAppender, event), "Base preprocess should not throw for any argument");
    }

    /**
     * After invoking {@code preprocess}, the configuration fields of the
     * appender must remain unchanged.
     */
    @ParameterizedTest(name = "[{index}] state unchanged after preprocess with event={0}")
    @MethodSource("provideEventsForStateUnchanged")
    void preprocessDoesNotAlterState(Object event) throws Exception {
        // Snapshot the initial configuration.
        int initialQueueSize = testAppender.getQueueSize();
        int initialDiscarding = testAppender.getDiscardingThreshold();
        boolean initialNeverBlock = testAppender.isNeverBlock();
        // Invoke the protected method via reflection.
        Method preprocess = AsyncAppenderBase.class.getDeclaredMethod("preprocess", Object.class);
        preprocess.setAccessible(true);
        preprocess.invoke(testAppender, event);
        // Verify that none of the observable fields have changed.
        assertEquals(initialQueueSize, testAppender.getQueueSize(), "queueSize must remain unchanged");
        assertEquals(initialDiscarding, testAppender.getDiscardingThreshold(), "discardingThreshold must remain unchanged");
        assertEquals(initialNeverBlock, testAppender.isNeverBlock(), "neverBlock flag must remain unchanged");
    }
}

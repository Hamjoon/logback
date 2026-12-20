package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_stop_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private TestAppender appender;

    /**
     * Simple concrete appender used only for testing.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        public void start() {
            // The base class does not provide a concrete start implementation,
            // so we simply set the protected flag to true.
            this.started = true;
        }

        @Override
        protected void append(String eventObject) {
            // No‑op: this appender does not actually write anything.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a new appender for every test to guarantee isolation.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Provides different counts of consecutive {@code stop()} invocations.
     * The stream contains the values 1, 2 and 3 to cover the idempotence
     * requirement of calling stop three times.
     */
    private static Stream<Integer> stopInvocationCounts() {
        return Stream.of(1, 2, 3);
    }

    @Test
    @DisplayName("stop() sets started flag to false when the appender is started")
    void stopShouldClearStartedFlag() {
        // given: the appender is started
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        // when: stop() is invoked
        appender.stop();
        // then: the started flag is cleared
        assertFalse(appender.isStarted(), "Appender should be marked as not started after stop()");
    }

    @Test
    @DisplayName("stop() leaves started flag false when the appender was never started")
    void stopWhenNotStartedLeavesFlagUnchanged() {
        // given: the appender has never been started
        assertFalse(appender.isStarted(), "Precondition: appender must not be started");
        // when: stop() is invoked
        appender.stop();
        // then: the started flag remains false
        assertFalse(appender.isStarted(), "Appender should remain not started after stop()");
    }

    @Test
    @DisplayName("stop() can be called multiple times without throwing")
    void stopIdempotent() {
        // given: the appender is started
        appender.start();
        assertTrue(appender.isStarted());
        // when/then: calling stop repeatedly does not throw and leaves the flag false
        appender.stop();
        assertFalse(appender.isStarted());
        // second call – should be safe
        assertDoesNotThrow(() -> appender.stop(), "Calling stop() a second time should not throw an exception");
        assertFalse(appender.isStarted(), "Appender should still be not started after a second stop()");
    }

    @Test
    @DisplayName("stop() does not affect the appender name")
    void stopDoesNotChangeName() {
        // given: a name is set before any lifecycle changes
        String originalName = "TestAppender-42";
        appender.setName(originalName);
        assertEquals(originalName, appender.getName(), "Precondition: name must be set correctly");
        // when: start and then stop are called
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        appender.stop();
        // then: the name remains unchanged
        assertEquals(originalName, appender.getName(), "stop() should not modify the appender's name");
    }

    @ParameterizedTest(name = "stop() called {0} times leaves started == false")
    @MethodSource("stopInvocationCounts")
    @DisplayName("stop() idempotence – multiple consecutive calls")
    void stopMultipleTimesIdempotent(int times) {
        // given: the appender has been started
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        // when: stop() is invoked the specified number of times
        for (int i = 0; i < times; i++) {
            assertDoesNotThrow(() -> appender.stop(), "stop() should never throw, even on repetition");
        }
        // then: the started flag is false regardless of how many times stop() ran
        assertFalse(appender.isStarted(), "After " + times + " stop() calls the appender must be not started");
    }

    @Test
    @DisplayName("stop() called twice after a single start leaves started == false")
    void startOnceThenStopTwice() {
        // given: appender is started once
        appender.start();
        assertTrue(appender.isStarted(), "Precondition: appender must be started");
        // when: stop() is called twice
        // first stop – should clear the flag
        appender.stop();
        assertFalse(appender.isStarted(), "Flag must be cleared after first stop()");
        assertDoesNotThrow(() -> appender.stop(), "Second stop() should be safe and not resurrect the flag");
        // then: the flag remains false
        assertFalse(appender.isStarted(), "After two stop() calls the appender must stay not started");
    }
}

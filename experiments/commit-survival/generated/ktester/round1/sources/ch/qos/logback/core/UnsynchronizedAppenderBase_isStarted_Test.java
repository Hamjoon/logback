package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_isStarted_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation of the abstract {@link UnsynchronizedAppenderBase}.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we only need a concrete class to test the base behaviour.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the pattern clear.
        appender = null;
    }

    /**
     * Supplies the edge‑case scenarios described in the JSON test definition.
     *
     * @return a stream of arguments: actions, expected result, description
     */
//     private static Stream<Arguments> edgeCaseProvider() {
//         return Stream.of(// 1. start() twice consecutively – should stay true
//         Arguments.of(List.of(Action.START, Action.START), true, "Calling start() twice consecutively on a fresh appender should keep isStarted() true"), // 2. stop() twice on never‑started appender – should stay false
//         Arguments.of(List.of(Action.STOP, Action.STOP), false, "Calling stop() twice on an appender that has never been started should keep isStarted() false"), // 3. start, stop, start again – should be true after the second start
//         Arguments.of(List.of(Action.START, Action.STOP, Action.START), true, "Start, stop, then start again – isStarted() should be true after the second start"), // 4. start, start (redundant), then stop – should be false after stop
//         Arguments.of(List.of(Action.START, Action.START, Action.STOP), false, "Start, redundant start, then stop – isStarted() should be false after stop"), // 5. stop (never started) then stop again – should stay false
//         Arguments.of(List.of(Action.STOP, Action.STOP), false, "Stop on a never‑started appender, then stop again – isStarted() should remain false"), // 6. start three times – should stay true
//         Arguments.of(List.of(Action.START, Action.START, Action.START), true, "Calling start() three times should leave isStarted() true (idempotent start)"));
//     }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // given – a freshly created appender (already done in @BeforeEach)
        // when
        boolean started = appender.isStarted();
        // then
        assertFalse(started, "Appender should not be started immediately after construction");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // given
        // when
        appender.start();
        // then
        assertTrue(appender.isStarted(), "Appender should be started after invoking start()");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // given
        // ensure it is started first
        appender.start();
        // when
        appender.stop();
        // then
        assertFalse(appender.isStarted(), "Appender should not be started after invoking stop()");
    }

    /**
     * Executes a series of {@link Action}s on a fresh {@code TestAppender}
     * and asserts the final value of {@code isStarted()}.
     *
     * @param actions     the sequence of lifecycle calls to perform
     * @param expected    the expected result of {@code isStarted()} after the sequence
     * @param description a human‑readable description for the test case
     */
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("edgeCaseProvider")
//     void isStarted_EdgeCases(List<Action> actions, boolean expected, String description) {
//         // Execute the provided actions in order.
//         for (Action a : actions) {
//             switch(a) {
//                 case START ->
//                     appender.start();
//                 case STOP ->
//                     appender.stop();
//                 default ->
//                     throw new IllegalArgumentException("Unsupported action: " + a);
//             }
//         }
//         // Verify the final state matches the expectation.
//         assertEquals(expected, appender.isStarted(), () -> "After actions %s, expected isStarted() = %s".formatted(actions, expected));
//     }
}
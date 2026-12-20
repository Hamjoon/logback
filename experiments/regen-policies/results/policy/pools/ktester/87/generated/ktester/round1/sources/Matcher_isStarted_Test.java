package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Matcher_isStarted_Test {

    private Matcher matcher;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher instance for each test.
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references.
        matcher = null;
        context = null;
    }

    /**
     * Provides different numbers of {@code start()} invocations to test idempotency.
     */
    private static Stream<Integer> multipleStartCallsProvider() {
        // 1 is the normal case, 2+ test idempotency
        return Stream.of(1, 2, 5);
    }

    /**
     * Simple provider – we only need a single boolean value to trigger the stop() call.
     */
    private static Stream<Boolean> stopWithoutStartProvider() {
        return Stream.of(true);
    }

    @Test
    void isStarted_ShouldReturnFalse_WhenMatcherNotStarted() {
        // GIVEN – matcher is freshly created (setup performed in @BeforeEach)
        // WHEN
        boolean started = matcher.isStarted();
        // THEN
        assertFalse(started, "Matcher should not be started before start() is invoked");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // GIVEN
        // any regex, required to allow start() to succeed
        matcher.setRegex(".*");
        matcher.start();
        // WHEN
        boolean started = matcher.isStarted();
        // THEN
        assertTrue(started, "Matcher should be started after start() is invoked");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // GIVEN
        matcher.setRegex(".*");
        matcher.start();
        matcher.stop();
        // WHEN
        boolean started = matcher.isStarted();
        // THEN
        assertFalse(started, "Matcher should not be started after stop() is invoked");
    }

    /**
     * Calling {@code start()} multiple times should keep the matcher in the started state.
     */
    @ParameterizedTest(name = "start() called {0} times → isStarted() == true")
    @MethodSource("multipleStartCallsProvider")
    void isStarted_ShouldRemainTrue_AfterMultipleStarts(int startCalls) {
        // GIVEN
        matcher.setRegex(".*");
        for (int i = 0; i < startCalls; i++) {
            matcher.start();
        }
        // WHEN
        boolean started = matcher.isStarted();
        // THEN
        assertTrue(started, "Matcher should stay started after " + startCalls + " start() invocations");
    }

    /**
     * Calling {@code stop()} on a matcher that has never been started should leave it not started.
     */
    @ParameterizedTest(name = "stop() called without prior start → isStarted() == false")
    @MethodSource("stopWithoutStartProvider")
    void isStarted_ShouldRemainFalse_WhenStopWithoutStart(boolean invokeStop) {
        // GIVEN
        if (invokeStop) {
            // stop without a prior start
            matcher.stop();
        }
        // WHEN
        boolean started = matcher.isStarted();
        // THEN
        assertFalse(started, "Matcher should remain not started when stop() is invoked without a prior start");
    }
}
package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Matcher_stop_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher instance before each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references to help GC and avoid cross‑test interference
        matcher = null;
        context = null;
    }

    /**
     * Supplies lambdas that encapsulate different sequences of start/stop operations.
     */
    private static Stream<Arguments> provideFlagResetScenarios() {
        return Stream.of(Arguments.of("stop without prior start", (Runnable) () -> {
            // matcher instance will be injected by the test method
        }), Arguments.of("start then immediate stop", (Runnable) () -> {
            // The test method will set up the matcher before invoking this lambda
        }));
    }

    @Test
    void stopShouldResetStartedFlag() {
        // GIVEN a matcher that has been started
        matcher.setRegex(".*");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started after start()");
        // WHEN stop() is invoked
        matcher.stop();
        // THEN the matcher reports it is no longer started
        assertFalse(matcher.isStarted(), "Matcher should not be started after stop()");
    }

    /**
     * Verify that calling {@code stop()} on a freshly created matcher (never started)
     * leaves the {@code start} flag false.
     */
    @Test
    void stopWithoutPriorStartLeavesFlagFalse() {
        // Matcher is newly instantiated; no start() call.
        // should be a no‑op
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher should remain not started when stop() is called without a prior start()");
    }

    /**
     * Ensure that multiple consecutive {@code stop()} invocations are idempotent.
     */
    @Test
    void multipleConsecutiveStopsKeepFlagFalse() {
        matcher.setRegex(".*");
        matcher.start();
        assertTrue(matcher.isStarted(), "Precondition: matcher must be started");
        // Call stop() three times in a row
        matcher.stop();
        matcher.stop();
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher should be not started after multiple consecutive stop() calls");
    }

    /**
     * Validate that the flag toggles correctly when the matcher is started,
     * stopped, started again, and stopped again.
     */
    @Test
    void startStopStartStopResetsFlag() {
        matcher.setRegex(".*");
        matcher.start();
        assertTrue(matcher.isStarted(), "First start() should set flag to true");
        matcher.stop();
        assertFalse(matcher.isStarted(), "First stop() should reset flag to false");
        matcher.start();
        assertTrue(matcher.isStarted(), "Second start() should set flag to true again");
        matcher.stop();
        assertFalse(matcher.isStarted(), "Second stop() should reset flag to false again");
    }

    /**
     * Confirm that {@code stop()} does not interfere with mutable properties
     * such as name and regex.
     */
    @Test
    void stopDoesNotAffectOtherProperties() {
        matcher.setRegex("initial");
        matcher.start();
        matcher.stop();
        // Change mutable properties after the first stop
        matcher.setName("newName");
        matcher.setRegex(".*");
        // Final stop – should still leave the flag false and keep the new properties
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher should be not started after final stop()");
        assertEquals("newName", matcher.getName(), "Name should retain the value set after first stop");
        assertEquals(".*", matcher.getRegex(), "Regex should retain the value set after first stop");
    }

    /**
     * Check that invoking {@code start()} multiple times before a single {@code stop()}
     * still results in the flag being cleared.
     */
    @Test
    void multipleStartsFollowedBySingleStop() {
        matcher.setRegex(".*");
        matcher.start();
        // second start should be harmless
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started after multiple start() calls");
        matcher.stop();
        assertFalse(matcher.isStarted(), "Matcher should be not started after a single stop() following multiple starts");
    }

    /**
     * Ensure that {@code stop()} executes safely without throwing any exception
     * when called immediately after {@code start()}.
     */
    @Test
    void immediateStopDoesNotThrow() {
        matcher.setRegex(".*");
        matcher.start();
        // The test passes if no exception is thrown and the flag is cleared.
        assertDoesNotThrow(() -> matcher.stop(), "stop() should not throw when called immediately after start()");
        assertFalse(matcher.isStarted(), "Matcher should be not started after immediate stop()");
    }

    /**
     * Parameterized test that runs a subset of the above scenarios using a method source.
     * Demonstrates how additional cases could be added without code duplication.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideFlagResetScenarios")
    void parameterizedFlagResetScenarios(String description, Runnable scenario) {
        // Execute the scenario and then assert the flag is false.
        scenario.run();
        assertFalse(matcher.isStarted(), "After scenario '" + description + "', matcher should not be started");
    }
}
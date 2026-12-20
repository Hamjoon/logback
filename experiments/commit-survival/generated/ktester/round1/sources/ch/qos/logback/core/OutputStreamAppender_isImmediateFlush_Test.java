package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_isImmediateFlush_Test {

    private OutputStreamAppender<Object> appender;

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and assign a context.
        appender = new OutputStreamAppender<>();
        context = new ContextBase();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources.
        appender.stop();
    }

    /**
     * Group: isImmediateFlush behavior **
     */
    static Stream<Arguments> behaviorProvider() {
        return Stream.of(// No interaction – default value should be true.
        arguments("default value (true)", (Consumer<OutputStreamAppender<Object>>) a -> {
        }, true), // Set to false once.
        arguments("set false", (Consumer<OutputStreamAppender<Object>>) a -> a.setImmediateFlush(false), false), // Set false then true again.
        arguments("set false then true", (Consumer<OutputStreamAppender<Object>>) a -> {
            a.setImmediateFlush(false);
            a.setImmediateFlush(true);
        }, true));
    }

    /**
     * Group: isImmediateFlush after lifecycle **
     */
    static Stream<Arguments> lifecycleProvider() {
        return Stream.of(// Start with default flag (true) – should stay true.
        arguments("start after default (true)", (Consumer<OutputStreamAppender<Object>>) a -> a.start(), true), // Set false, stop, then start – flag must stay false.
        arguments("set false, stop, start (false)", (Consumer<OutputStreamAppender<Object>>) a -> {
            a.setImmediateFlush(false);
            a.stop();
            a.start();
        }, false), // Set true, stop, then start – flag must stay true.
        arguments("set true, stop, start (true)", (Consumer<OutputStreamAppender<Object>>) a -> {
            a.setImmediateFlush(true);
            a.stop();
            a.start();
        }, true));
    }

    /**
     * Group: isImmediateFlush idempotent set **
     */
    static Stream<Arguments> idempotentProvider() {
        return Stream.of(// Call set true when already true.
        arguments("idempotent set true (already true)", (Consumer<OutputStreamAppender<Object>>) a -> {
            a.setImmediateFlush(true);
            a.setImmediateFlush(true);
        }, // already true by default
        true), // Call set false twice.
        arguments("idempotent set false (twice)", (Consumer<OutputStreamAppender<Object>>) a -> {
            a.setImmediateFlush(false);
            a.setImmediateFlush(false);
        }, false), // Toggle three times: true → false → true.
        arguments("toggle three times (true→false→true)", (Consumer<OutputStreamAppender<Object>>) a -> {
            a.setImmediateFlush(false);
            a.setImmediateFlush(true);
        }, true));
    }

    @Test
    void defaultImmediateFlushIsTrue() {
        // By specification the field `immediateFlush` defaults to true.
        assertTrue(appender.isImmediateFlush(), "The default value of immediateFlush should be true.");
    }

    @Test
    void setImmediateFlushToFalse() {
        // Change the flag and verify the getter reflects the change.
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush(), "After setting immediateFlush to false, the getter should return false.");
    }

    @Test
    void setImmediateFlushToTrueAfterFalse() {
        // Toggle the flag twice and verify the final state.
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush(), "ImmediateFlush should be false after first set to false.");
        appender.setImmediateFlush(true);
        assertTrue(appender.isImmediateFlush(), "ImmediateFlush should be true after setting it back to true.");
    }

    @Test
    void immediateFlushRetainsValueAfterStartStop() {
        // Ensure that starting and stopping the appender does not alter the flag.
        appender.setImmediateFlush(false);
        // start may perform internal initialisation
        appender.start();
        assertFalse(appender.isImmediateFlush(), "ImmediateFlush should remain false after start.");
        // stop may clean up resources
        appender.stop();
        assertFalse(appender.isImmediateFlush(), "ImmediateFlush should remain false after stop.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("behaviorProvider")
    void testIsImmediateFlushBehavior(String description, Consumer<OutputStreamAppender<Object>> action, boolean expected) {
        // Apply the scenario‑specific actions.
        action.accept(appender);
        // Verify the getter reflects the expected state.
        assertEquals(expected, appender.isImmediateFlush(), () -> "Scenario '" + description + "' failed.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("lifecycleProvider")
    void testIsImmediateFlushAfterLifecycle(String description, Consumer<OutputStreamAppender<Object>> action, boolean expected) {
        action.accept(appender);
        assertEquals(expected, appender.isImmediateFlush(), () -> "Lifecycle scenario '" + description + "' failed.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("idempotentProvider")
    void testIsImmediateFlushIdempotentSet(String description, Consumer<OutputStreamAppender<Object>> action, boolean expected) {
        action.accept(appender);
        assertEquals(expected, appender.isImmediateFlush(), () -> "Idempotent scenario '" + description + "' failed.");
    }
}

package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.function.Consumer;
import java.util.stream.Stream;

class AsyncAppenderBase_isNeverBlock_Test {

    /**
     * Shared context for all tests.
     */
    private static ContextBase sharedContext;

    /**
     * Instance under test.
     */
    private AsyncAppenderBase<Integer> asyncAppender;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a single ContextBase that can be reused.
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid state leakage.
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(sharedContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any worker thread started by the appender is stopped.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to release, but the method is kept for symmetry.
        sharedContext = null;
    }

    /**
     * Scenarios that only exercise the getter / setter without involving the
     * appender lifecycle.
     */
    private static Stream<Arguments> basicBehaviorScenarios() {
        return Stream.of(// default value right after construction
        Arguments.of("default value is false", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
        }, /* no config */
        false), // set true → true
        Arguments.of("setNeverBlock(true) makes isNeverBlock() true", (Consumer<AsyncAppenderBase<Integer>>) appender -> appender.setNeverBlock(true), true), // set false → false
        Arguments.of("setNeverBlock(false) makes isNeverBlock() false", (Consumer<AsyncAppenderBase<Integer>>) appender -> appender.setNeverBlock(false), false), // toggle true → false
        Arguments.of("toggle: true then false results in false", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
            appender.setNeverBlock(true);
            appender.setNeverBlock(false);
        }, false));
    }

    private static Stream<Arguments> lifecycleScenarios() {
        return Stream.of(// after start() with no prior configuration
        Arguments.of("after start() default is false", (Consumer<AsyncAppenderBase<Integer>>) appender -> appender.start(), false), // set true before start, then start
        Arguments.of("set true before start, persists after start", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
            appender.setNeverBlock(true);
            appender.start();
        }, true), // set false before start, then start
        Arguments.of("set false before start, persists after start", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
            appender.setNeverBlock(false);
            appender.start();
        }, false), // set true, start, then set false while running
        Arguments.of("set true → start → set false while running", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
            appender.setNeverBlock(true);
            appender.start();
            appender.setNeverBlock(false);
        }, false), // start, then set true while running
        Arguments.of("start → set true while running", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
            appender.start();
            appender.setNeverBlock(true);
        }, true), // start, stop, then set false
        Arguments.of("start → stop → set false", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
            appender.start();
            appender.stop();
            appender.setNeverBlock(false);
        }, // explicit stop
        false));
    }

    private static Stream<Arguments> idempotentScenarios() {
        return Stream.of(// true twice before start
        Arguments.of("setNeverBlock(true) twice before start", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
            appender.setNeverBlock(true);
            appender.setNeverBlock(true);
        }, true), // false twice before start
        Arguments.of("setNeverBlock(false) twice before start", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
            appender.setNeverBlock(false);
            appender.setNeverBlock(false);
        }, false), // true twice, with start in between
        Arguments.of("set true, start, set true again", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
            appender.setNeverBlock(true);
            appender.start();
            appender.setNeverBlock(true);
        }, true), // false twice, with start in between
        Arguments.of("set false, start, set false again", (Consumer<AsyncAppenderBase<Integer>>) appender -> {
            appender.setNeverBlock(false);
            appender.start();
            appender.setNeverBlock(false);
        }, false));
    }

    @Test
    void defaultNeverBlockIsFalse() {
        // GIVEN a newly created AsyncAppenderBase (no configuration)
        // WHEN we query the flag
        boolean result = asyncAppender.isNeverBlock();
        // THEN it should be false by default
        assertFalse(result, "neverBlock should be false by default");
    }

    @Test
    void setNeverBlockTrueIsReflected() {
        // GIVEN an appender where we set neverBlock to true
        asyncAppender.setNeverBlock(true);
        // WHEN we query the flag
        boolean result = asyncAppender.isNeverBlock();
        // THEN it should be true
        assertTrue(result, "neverBlock should be true after calling setNeverBlock(true)");
    }

    @Test
    void setNeverBlockFalseIsReflected() {
        // GIVEN an appender where we explicitly set neverBlock to false
        asyncAppender.setNeverBlock(false);
        // WHEN we query the flag
        boolean result = asyncAppender.isNeverBlock();
        // THEN it should be false
        assertFalse(result, "neverBlock should be false after calling setNeverBlock(false)");
    }

    @Test
    void neverBlockFlagPersistsAfterStart() {
        // GIVEN an appender configured before start
        asyncAppender.setNeverBlock(true);
        // start may create the worker thread
        asyncAppender.start();
        // WHEN we query the flag after start
        boolean result = asyncAppender.isNeverBlock();
        // THEN the value should remain true
        assertTrue(result, "neverBlock flag should retain its value after start()");
    }

    @Test
    void neverBlockFlagCanBeChangedAfterStart() {
        // GIVEN an appender that has been started with the default flag (false)
        asyncAppender.start();
        // WHEN we change the flag after start
        asyncAppender.setNeverBlock(true);
        // THEN the getter should reflect the new value
        assertTrue(asyncAppender.isNeverBlock(), "neverBlock flag should reflect changes made after start()");
    }

    @ParameterizedTest(name = "[Basic] {0}")
    @MethodSource("basicBehaviorScenarios")
    void testBasicBehavior(String description, Consumer<AsyncAppenderBase<Integer>> config, boolean expected) {
        config.accept(asyncAppender);
        assertEquals(expected, asyncAppender.isNeverBlock(), "Unexpected neverBlock value for scenario: " + description);
    }

    @ParameterizedTest(name = "[Lifecycle] {0}")
    @MethodSource("lifecycleScenarios")
    void testLifecycleImpact(String description, Consumer<AsyncAppenderBase<Integer>> config, boolean expected) {
        config.accept(asyncAppender);
        assertEquals(expected, asyncAppender.isNeverBlock(), "Unexpected neverBlock value after lifecycle scenario: " + description);
    }

    @ParameterizedTest(name = "[Idempotent] {0}")
    @MethodSource("idempotentScenarios")
    void testIdempotentAssignments(String description, Consumer<AsyncAppenderBase<Integer>> config, boolean expected) {
        config.accept(asyncAppender);
        assertEquals(expected, asyncAppender.isNeverBlock(), "Unexpected neverBlock value for idempotent scenario: " + description);
    }
}

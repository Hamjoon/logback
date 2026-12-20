package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;
import java.util.stream.Stream;

class FileAppender_isAppend_Test {

    /**
     * Instance under test – a concrete {@link FileAppender}.
     */
    private FileAppender<Object> appender;

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for every test to avoid state leakage.
        appender = new FileAppender<>();
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case it was started by a test.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Supplies all interaction scenarios required by the JSON test specification.
     */
    private static Stream<Arguments> appendInteractionScenarios() {
        return Stream.of(// 1. setAppend(false) → start() → stop()  (flag must persist)
        Arguments.of("After setAppend(false) then start/stop, isAppend() should still be false", (Consumer<FileAppender<Object>>) a -> {
            a.setAppend(false);
            a.start();
            a.stop();
        }, // no file set → no I/O
        false), // 2. setAppend(true) on a fresh appender (no prior toggle)
        Arguments.of("Calling setAppend(true) on a newly constructed appender should keep isAppend() true", (Consumer<FileAppender<Object>>) a -> a.setAppend(true), true), // 3. setAppend(false) → setAppend(true) (last assignment wins)
        Arguments.of("After a sequence setAppend(false) → setAppend(true), isAppend() must be true", (Consumer<FileAppender<Object>>) a -> {
            a.setAppend(false);
            a.setAppend(true);
        }, true), // 4. setFile does not affect the append flag
        Arguments.of("Setting the file name via setFile(...) does not affect the append flag; it should remain true", (Consumer<FileAppender<Object>>) a -> a.setFile("/tmp/log.txt"), true), // 5. Multiple consecutive setAppend(true) calls (idempotence)
        Arguments.of("Calling setAppend(true) three times consecutively should keep isAppend() true", (Consumer<FileAppender<Object>>) a -> {
            a.setAppend(true);
            a.setAppend(true);
            a.setAppend(true);
        }, true), // 6. Enabling prudent mode after setAppend(true) does not change the flag
        Arguments.of("When prudent mode is enabled after setAppend(true), isAppend() should still be true", (Consumer<FileAppender<Object>>) a -> {
            a.setAppend(true);
            a.setPrudent(true);
        }, true), // 7. Enabling prudent mode after setAppend(false) does not change the flag
        Arguments.of("When prudent mode is enabled after setAppend(false), isAppend() should still be false", (Consumer<FileAppender<Object>>) a -> {
            a.setAppend(false);
            a.setPrudent(true);
        }, false));
    }

    /**
     * The default value of {@code append} must be {@code true}.
     */
    @Test
    void defaultAppendIsTrue() {
        // given – a newly constructed appender (setup in @BeforeEach)
        // when
        boolean result = appender.isAppend();
        // then
        assertTrue(result, "The default value of append should be true");
    }

    /**
     * Setting {@code append} to {@code false} must be reflected by {@code isAppend()}.
     */
    @Test
    void setAppendToFalseIsReflected() {
        // given
        appender.setAppend(false);
        // when
        boolean result = appender.isAppend();
        // then
        assertFalse(result, "After setAppend(false) the getter should return false");
    }

    /**
     * Setting {@code append} back to {@code true} must be reflected by {@code isAppend()}.
     */
    @Test
    void setAppendToTrueIsReflected() {
        // given – first change the flag to false, then back to true
        appender.setAppend(false);
        appender.setAppend(true);
        // when
        boolean result = appender.isAppend();
        // then
        assertTrue(result, "After setAppend(true) the getter should return true");
    }

    /**
     * Parameterized test that runs a series of interaction scenarios.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>a description (used only for readability in the test report),</li>
     *   <li>a {@link Consumer} that performs the actions required for the scenario,</li>
     *   <li>the expected result of {@code isAppend()} after the actions.</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("appendInteractionScenarios")
    void appendFlagInteractions(String description, Consumer<FileAppender<Object>> actions, boolean expected) {
        // given – the fresh appender is already created by @BeforeEach
        // when – execute the scenario‑specific actions
        actions.accept(appender);
        // then – verify the flag reflects the last explicit assignment
        assertEquals(expected, appender.isAppend(), () -> "Scenario failed: " + description);
    }
}

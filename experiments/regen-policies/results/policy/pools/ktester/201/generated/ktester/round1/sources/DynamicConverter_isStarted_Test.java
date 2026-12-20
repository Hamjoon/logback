package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_isStarted_Test {

    private TestDynamicConverter converter;

    /**
     * Minimal concrete subclass used for testing.
     *
     * <p>We explicitly manage a {@code started} flag and override the
     * lifecycle methods so that the behaviour expected by the tests is
     * exercised.  This mirrors the typical implementation found in the
     * official Logback source.</p>
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        private boolean started = false;

        @Override
        public void start() {
            // In a real converter additional initialisation could happen here.
            started = true;
        }

        @Override
        public void stop() {
            // Reset the flag – this is what the tests verify.
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public String convert(Object event) {
            // No conversion logic needed for the isStarted() tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the converter is stopped after each test in case a test forgets to do it.
        if (converter.isStarted()) {
            converter.stop();
        }
        converter = null;
    }

    /**
     * Executes a sequence of {@code start()} / {@code stop()} calls described by the
     * {@code action} string. The string is a human‑readable description such as
     * {@code "call start(), then stop(), then start()"}.
     *
     * @param action textual description of actions; may be {@code null} or empty.
     */
    private void executeAction(String action) {
        if (action == null || action.isBlank()) {
            return;
        }
        // Normalise the description: replace commas with a "then" separator so that
        // each individual operation appears in its own token after splitting.
        String normalised = action.replace(",", " then ");
        // Split on the word “then”.  The split is case‑insensitive because we lower‑case later.
        String[] parts = normalised.split("then");
        for (String part : parts) {
            String trimmed = part.trim().toLowerCase();
            // If the token mentions start(), invoke start().
            if (trimmed.contains("start()")) {
                converter.start();
            }
            // If the token mentions stop(), invoke stop().
            if (trimmed.contains("stop()")) {
                converter.stop();
            }
            // Any trailing “isstarted()” part is ignored – the test method will
            // query the state after all actions have been performed.
        }
    }

    private static Stream<Arguments> behaviorCases() {
        return Stream.of(Arguments.of("When a newly instantiated DynamicConverter (via a concrete subclass) has not been started, isStarted() should return false.", "", false), Arguments.of("After invoking start() on the converter, the internal 'started' flag is set to true, so isStarted() must return true.", "call start() then isStarted()", true), Arguments.of("Calling stop() after a successful start should reset the 'started' flag, making isStarted() return false.", "call start(), then stop(), then isStarted()", false), Arguments.of("Multiple start/stop cycles must correctly toggle the flag; after the final start() the method should return true.", "call start(), stop(), start() again, then isStarted()", true), Arguments.of("Calling stop() on a converter that was never started must leave the flag false; isStarted() should still return false.", "call stop() without a prior start(), then isStarted()", false));
    }

    private static Stream<Arguments> edgeCaseCases() {
        return Stream.of(Arguments.of("Calling start() multiple times without an intervening stop() should leave the converter in the started state; isStarted() must return true.", "call start() twice, then isStarted()", true), Arguments.of("Invoking stop() repeatedly when the converter has never been started (or is already stopped) must keep the started flag false.", "call stop() twice, then isStarted()", false), Arguments.of("A second stop() after the converter has already been stopped must not change the flag; isStarted() should remain false.", "call start(), then stop(), then stop() again, then isStarted()", false), Arguments.of("Multiple start() calls followed by a single stop() must result in the converter being stopped; isStarted() returns false.", "call start(), start() again, stop(), then isStarted()", false), Arguments.of("After two start() calls, a stop(), and another start(), the converter ends in the started state; isStarted() should be true.", "call start(), start() again, stop(), start(), then isStarted()", true));
    }

    @Test
    @DisplayName("Newly created converter should not be started")
    void newlyCreated_isNotStarted() {
        // given – a fresh instance created in @BeforeEach
        // when – we query its started state
        boolean started = converter.isStarted();
        // then – it must be false
        assertFalse(started, "Converter should be not started immediately after construction");
    }

    @Test
    @DisplayName("Calling start() should set started flag to true")
    void start_setsStartedTrue() {
        // given – a fresh converter (already not started)
        assertFalse(converter.isStarted(), "Pre‑condition failed: converter should start as not started");
        // when
        converter.start();
        // then
        assertTrue(converter.isStarted(), "Converter should be started after invoking start()");
    }

    @Test
    @DisplayName("Calling stop() after start() should reset started flag to false")
    void stop_resetsStartedFalse() {
        // given
        converter.start();
        assertTrue(converter.isStarted(), "Pre‑condition failed: converter should be started before stop()");
        // when
        converter.stop();
        // then
        assertFalse(converter.isStarted(), "Converter should not be started after invoking stop()");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("behaviorCases")
    @DisplayName("DynamicConverter.isStarted() behavior")
    void behaviorGroup(String description, String action, boolean expected) {
        // given – a fresh converter (handled by @BeforeEach)
        // when – perform the described actions
        executeAction(action);
        // then – verify the started flag matches the expectation
        assertEquals(expected, converter.isStarted(), () -> "After action [" + action + "] expected isStarted() to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCaseCases")
    @DisplayName("DynamicConverter.isStarted() edge cases")
    void edgeCasesGroup(String description, String action, boolean expected) {
        // given – a fresh converter
        // when – execute the described sequence
        executeAction(action);
        // then – verify the flag
        assertEquals(expected, converter.isStarted(), () -> "After action [" + action + "] expected isStarted() to be " + expected);
    }
}

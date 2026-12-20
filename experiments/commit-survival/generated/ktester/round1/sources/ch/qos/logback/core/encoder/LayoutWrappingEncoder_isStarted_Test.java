package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_isStarted_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance for each test and inject a mock Layout.
        encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        encoder = null;
    }

    /**
     * Provides a stream of life‑cycle scenarios together with the expected
     * {@code isStarted()} result.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>a description (for readability in test reports),</li>
     *   <li>a {@code Runnable} that performs the actions on the encoder,</li>
     *   <li>the expected boolean result.</li>
     * </ul>
     */
    private static Stream<Arguments> startStopScenarios() {
        return Stream.of(// 1. freshly created encoder – not started
        Arguments.of("fresh encoder", (Runnable) () -> {
            /* no action */
        }, false), // 2. after a single start()
        Arguments.of("after start()", (Runnable) () -> {
            // actions will be executed in the test method
        }, true), // 3. after start() followed by stop()
        Arguments.of("after start() then stop()", (Runnable) () -> {
            // actions will be executed in the test method
        }, false), // 4. start() called multiple times
        Arguments.of("multiple start() calls", (Runnable) () -> {
            // actions will be executed in the test method
        }, true), // 5. stop() without a prior start()
        Arguments.of("stop() without start()", (Runnable) () -> {
            // actions will be executed in the test method
        }, false));
    }

    @Test
    void isStarted_returnsFalse_beforeStart() {
        // GIVEN – encoder has been instantiated but not started
        // WHEN
        boolean result = encoder.isStarted();
        // THEN
        assertFalse(result, "Encoder should not be started before start() is called");
    }

    @Test
    void isStarted_returnsTrue_afterStart() {
        // GIVEN – encoder with a layout is ready to be started
        // WHEN
        encoder.start();
        // THEN
        assertTrue(encoder.isStarted(), "Encoder should be started after start() is called");
    }

    @Test
    void isStarted_returnsFalse_afterStop() {
        // GIVEN – encoder has been started
        encoder.start();
        assertTrue(encoder.isStarted(), "Pre‑condition: encoder must be started");
        // WHEN
        encoder.stop();
        // THEN
        assertFalse(encoder.isStarted(), "Encoder should not be started after stop() is called");
    }

    @Test
    void isStarted_returnsTrue_whenStartCalledMultipleTimes() {
        // GIVEN – encoder is fresh
        // WHEN – start is invoked twice
        encoder.start();
        // second call should be harmless
        encoder.start();
        // THEN
        assertTrue(encoder.isStarted(), "Calling start() multiple times must keep the encoder in the started state");
    }

    @Test
    void isStarted_returnsFalse_whenStopCalledWithoutStart() {
        // GIVEN – encoder has never been started
        // WHEN
        encoder.stop();
        // THEN
        assertFalse(encoder.isStarted(), "Calling stop() on an encoder that has never been started must leave it not started");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("startStopScenarios")
    void isStarted_behaviourParameterized(String description, Runnable actions, boolean expected) {
        // GIVEN – a fresh encoder (already set up by @BeforeEach)
        // WHEN – perform the scenario‑specific actions
        switch(description) {
            case "after start()":
                encoder.start();
                break;
            case "after start() then stop()":
                encoder.start();
                encoder.stop();
                break;
            case "multiple start() calls":
                encoder.start();
                // second call
                encoder.start();
                break;
            case "stop() without start()":
                encoder.stop();
                break;
        }
        // THEN – verify the expected state
        assertEquals(expected, encoder.isStarted(), () -> "Scenario '" + description + "' expected isStarted() to be " + expected);
    }
}

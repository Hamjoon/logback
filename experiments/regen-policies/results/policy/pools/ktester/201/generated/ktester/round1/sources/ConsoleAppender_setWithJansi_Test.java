package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsoleAppender_setWithJansi_Test {

    /**
     * Instance under test – a generic {@code ConsoleAppender}.
     */
    private ConsoleAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid state leakage.
        appender = new ConsoleAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make the intent explicit.
        appender = null;
    }

    /**
     * Data provider for {@link #setWithJansi_singleCalls_behaveAsExpected}.
     */
    private static Stream<Arguments> provideSingleCallCases() {
        return Stream.of(// Default state – no call to setWithJansi()
        Arguments.of(List.of(), false), // Single true call
        Arguments.of(List.of(true), true), // Single false call (after default false, still false)
        Arguments.of(List.of(false), false));
    }

    /**
     * Data provider for {@link #setWithJansi_toggleSequences_behaveAsExpected}.
     */
    private static Stream<Arguments> provideToggleSequenceCases() {
        return Stream.of(// Idempotent true
        Arguments.of(List.of(true, true), true), // Idempotent false
        Arguments.of(List.of(false, false), false), // true → false → true
        Arguments.of(List.of(true, false, true), true), // false → true → false
        Arguments.of(List.of(false, true, false), false));
    }

    @Test
    @DisplayName("setWithJansi(true) should enable Jansi")
    void setWithJansi_true_enablesJansi() {
        // given
        assertFalse(appender.isWithJansi(), "Pre‑condition: Jansi should be disabled by default");
        // when
        appender.setWithJansi(true);
        // then
        assertTrue(appender.isWithJansi(), "Jansi flag should be true after calling setWithJansi(true)");
    }

    @Test
    @DisplayName("setWithJansi(false) should disable Jansi")
    void setWithJansi_false_disablesJansi() {
        // given
        // put the appender into a known true state first
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi(), "Pre‑condition: Jansi should be enabled before resetting to false");
        // when
        appender.setWithJansi(false);
        // then
        assertFalse(appender.isWithJansi(), "Jansi flag should be false after calling setWithJansi(false)");
    }

    @Test
    @DisplayName("setWithJansi can be called repeatedly without side effects")
    void setWithJansi_multiple_calls_behave_as_expected() {
        // when / then
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi(), "First call to true should set flag to true");
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi(), "Second call to true should keep flag true");
        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi(), "Call to false should set flag to false");
        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi(), "Second call to false should keep flag false");
    }

    /**
     * Verifies the default flag value and the effect of a single call to
     * {@code setWithJansi(boolean)}.
     *
     * @param calls   ordered list of boolean arguments to pass to
     *                {@code setWithJansi}. An empty list represents “no call”.
     * @param expected expected result of {@code isWithJansi()} after the calls.
     */
    @ParameterizedTest(name = "[{index}] calls={0} ⇒ expected={1}")
    @MethodSource("provideSingleCallCases")
    void setWithJansi_singleCalls_behaveAsExpected(List<Boolean> calls, boolean expected) {
        // Apply the supplied sequence of calls (if any).
        for (Boolean value : calls) {
            appender.setWithJansi(value);
        }
        // Verify that the flag matches the expectation.
        assertEquals(expected, appender.isWithJansi(), () -> "After calls " + calls + " the withJansi flag should be " + expected);
    }

    /**
     * Checks that repeated calls with the same value are idempotent and that
     * a sequence of toggles results in the correct final flag state.
     *
     * @param calls   ordered list of boolean arguments to pass to
     *                {@code setWithJansi}.
     * @param expected expected result of {@code isWithJansi()} after the sequence.
     */
    @ParameterizedTest(name = "[{index}] toggle sequence={0} ⇒ expected={1}")
    @MethodSource("provideToggleSequenceCases")
    void setWithJansi_toggleSequences_behaveAsExpected(List<Boolean> calls, boolean expected) {
        // Apply the full toggle sequence.
        for (Boolean value : calls) {
            appender.setWithJansi(value);
        }
        // Verify the final state.
        assertEquals(expected, appender.isWithJansi(), () -> "After toggle sequence " + calls + " the withJansi flag should be " + expected);
    }
}
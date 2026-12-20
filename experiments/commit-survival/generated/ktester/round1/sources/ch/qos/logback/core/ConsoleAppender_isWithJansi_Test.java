package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConsoleAppender_isWithJansi_Test {

    /**
     * The instance under test.
     */
    private ConsoleAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test contamination.
        appender = new ConsoleAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in long test suites.
        appender = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> toggleSequencesProvider() {
        return Stream.of(// true → false → true  => true
        org.junit.jupiter.params.provider.Arguments.of(new boolean[] { true, false, true }, true), // false → false → false => false
        org.junit.jupiter.params.provider.Arguments.of(new boolean[] { false, false, false }, false), // true → true           => true
        org.junit.jupiter.params.provider.Arguments.of(new boolean[] { true, true }, true));
    }

    @Test
    @DisplayName("Default withJansi flag should be false")
    void defaultWithJansiIsFalse() {
        // given – the appender is freshly created in @BeforeEach
        // when
        boolean actual = appender.isWithJansi();
        // then
        assertFalse(actual, "ConsoleAppender should have withJansi == false by default");
    }

    @Test
    @DisplayName("Setter should change the value returned by isWithJansi()")
    void setWithJansiChangesFlag() {
        // given
        appender.setWithJansi(true);
        // when
        boolean actualTrue = appender.isWithJansi();
        // then
        assertTrue(actualTrue, "isWithJansi() must return true after setWithJansi(true)");
        // given – change back to false
        appender.setWithJansi(false);
        // when
        boolean actualFalse = appender.isWithJansi();
        // then
        assertFalse(actualFalse, "isWithJansi() must return false after setWithJansi(false)");
    }

    @Test
    @DisplayName("Multiple toggles – latest assignment wins")
    void toggleMultipleTimes() {
        // given – toggle the flag three times
        appender.setWithJansi(true);
        appender.setWithJansi(false);
        appender.setWithJansi(true);
        // when
        boolean actual = appender.isWithJansi();
        // then
        assertTrue(actual, "After toggling true → false → true, isWithJansi() should be true");
    }

    @Test
    @DisplayName("Changing console target does not affect withJansi flag")
    void setTargetDoesNotAffectWithJansi() {
        // given – enable Jansi first
        appender.setWithJansi(true);
        // change the console target (the API accepts a String)
        appender.setTarget("System.err");
        // when
        boolean actual = appender.isWithJansi();
        // then
        assertTrue(actual, "Changing the target should not modify the withJansi flag");
    }

    @Test
    @DisplayName("Calling start() does not implicitly enable Jansi")
    void startDoesNotEnableJansi() {
        // given – default state (withJansi == false)
        assertFalse(appender.isWithJansi(), "Pre‑condition: withJansi must be false before start()");
        // when – invoke the lifecycle start method
        appender.start();
        // then – the flag must remain false
        assertFalse(appender.isWithJansi(), "start() should not change withJansi; it must stay false");
    }

    @ParameterizedTest(name = "[{index}] toggle sequence {0} → expected {1}")
    @MethodSource("toggleSequencesProvider")
    void parameterisedToggleTest(boolean[] sequence, boolean expected) {
        // Apply each toggle in the supplied sequence
        for (boolean value : sequence) {
            appender.setWithJansi(value);
        }
        assertEquals(expected, appender.isWithJansi(), "After applying sequence " + java.util.Arrays.toString(sequence));
    }
}
package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class FormatInfo_isLeftTruncate_Test {

    /**
     * Instance used by the tests that need a fresh object for each test.
     */
    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // By default we create a no‑arg instance; its leftTruncate flag is true.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        formatInfo = null;
    }

    /**
     * Supplies the combinations described in the JSON test cases.
     *
     * @return a stream of arguments: (value to set, expected result)
     */
    private static Stream<Arguments> provideLeftTruncateValues() {
        return Stream.of(// Explicitly set to true
        Arguments.of(true, true), // Explicitly set to false
        Arguments.of(false, false));
    }

    @Test
    @DisplayName("Default constructor sets leftTruncate to true")
    void defaultConstructor_leftTruncateIsTrue() {
        // given – formatInfo is created in @BeforeEach using the no‑arg ctor
        // when
        boolean result = formatInfo.isLeftTruncate();
        // then
        assertTrue(result, "The no‑arg constructor should initialise leftTruncate to true");
    }

    @Test
    @DisplayName("Three‑arg constructor respects supplied leftTruncate value")
    void threeArgConstructor_respectsLeftTruncateFlag() {
        // given
        int min = 5;
        int max = 10;
        boolean leftPad = false;
        // we want false here
        boolean leftTruncate = false;
        FormatInfo customInfo = new FormatInfo(min, max, leftPad, leftTruncate);
        // when
        boolean result = customInfo.isLeftTruncate();
        // then
        assertFalse(result, "The three‑argument constructor should preserve the provided leftTruncate flag");
    }

    @Test
    @DisplayName("Setter changes leftTruncate flag")
    void setterChangesLeftTruncateFlag() {
        // given – default instance starts with true
        assertTrue(formatInfo.isLeftTruncate(), "Pre‑condition: default leftTruncate must be true");
        // when
        formatInfo.setLeftTruncate(false);
        // then
        assertFalse(formatInfo.isLeftTruncate(), "After calling setLeftTruncate(false) the flag should be false");
    }

    @Test
    @DisplayName("Setter can revert leftTruncate back to true")
    void setterCanRevertLeftTruncateFlag() {
        // given
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "Pre‑condition: leftTruncate should be false after setter");
        // when
        formatInfo.setLeftTruncate(true);
        // then
        assertTrue(formatInfo.isLeftTruncate(), "Setter should allow the flag to be set back to true");
    }

    /**
     * Parameterised test that covers the JSON‑driven scenarios:
     * <ul>
     *   <li>default value (already covered by the dedicated test),</li>
     *   <li>explicitly set to true,</li>
     *   <li>explicitly set to false.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setLeftTruncate({0}) → expected isLeftTruncate() = {1}")
    @MethodSource("provideLeftTruncateValues")
    @DisplayName("setLeftTruncate should reflect the supplied boolean")
    void setLeftTruncate_reflectsSuppliedValue(boolean valueToSet, boolean expected) {
        // when
        formatInfo.setLeftTruncate(valueToSet);
        // then
        assertEquals(expected, formatInfo.isLeftTruncate(), () -> "After setLeftTruncate(" + valueToSet + ") isLeftTruncate() should return " + expected);
    }
}

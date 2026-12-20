package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormatInfo_isLeftTruncate_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor which leaves leftTruncate at its default (true).
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        formatInfo = null;
    }

    @Test
    @DisplayName("Default leftTruncate should be true")
    void defaultLeftTruncateIsTrue() {
        // given – formatInfo created in @BeforeEach
        // when
        boolean result = formatInfo.isLeftTruncate();
        // then
        assertTrue(result, "leftTruncate should be true by default");
    }

    @Test
    @DisplayName("Setter changes leftTruncate to false")
    void setLeftTruncateToFalse() {
        // given
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: default is true");
        // when
        formatInfo.setLeftTruncate(false);
        // then
        assertFalse(formatInfo.isLeftTruncate(), "leftTruncate should reflect the value set via setLeftTruncate(false)");
    }

    @Test
    @DisplayName("Setter changes leftTruncate back to true")
    void setLeftTruncateBackToTrue() {
        // given
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "pre‑condition: should be false after setting false");
        // when
        formatInfo.setLeftTruncate(true);
        // then
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate should be true after setting true");
    }

    @Test
    @DisplayName("Constructor with explicit leftTruncate value")
    void constructorWithLeftTruncateFlag() {
        // given
        FormatInfo custom = new FormatInfo(1, 2, false, false);
        // when
        boolean result = custom.isLeftTruncate();
        // then
        assertFalse(result, "leftTruncate should be initialized to the value supplied to the constructor");
    }

    @Test
    @DisplayName("Idempotent setLeftTruncate(true) on default true")
    void idempotentSetLeftTruncateTrue() {
        // given – default is true
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: default true");
        // when
        formatInfo.setLeftTruncate(true);
        // then
        assertTrue(formatInfo.isLeftTruncate(), "Calling setLeftTruncate(true) when already true must leave it true");
    }

    @Test
    @DisplayName("Idempotent setLeftTruncate(false) on false")
    void idempotentSetLeftTruncateFalse() {
        // given
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "pre‑condition: already false");
        // when
        formatInfo.setLeftTruncate(false);
        // then
        assertFalse(formatInfo.isLeftTruncate(), "Calling setLeftTruncate(false) when already false must leave it false");
    }

    @ParameterizedTest(name = "setLeftPad({0}) does not affect leftTruncate")
    @ValueSource(booleans = { true, false })
    @DisplayName("setLeftPad does not affect leftTruncate")
    void setLeftPadDoesNotAffectLeftTruncate(boolean leftPad) {
        // given – default leftTruncate is true
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: default true");
        // when
        formatInfo.setLeftPad(leftPad);
        // then
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate must remain true after setLeftPad(" + leftPad + ")");
    }

    @ParameterizedTest(name = "setMax({0}) does not affect leftTruncate")
    @ValueSource(ints = { 10, 0, -5 })
    @DisplayName("setMax does not affect leftTruncate")
    void setMaxDoesNotAffectLeftTruncate(int max) {
        // given
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: default true");
        // when
        formatInfo.setMax(max);
        // then
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate must remain true after setMax(" + max + ")");
    }

    @ParameterizedTest(name = "setMin({0}) does not affect leftTruncate")
    @ValueSource(ints = { 5, 0, -3 })
    @DisplayName("setMin does not affect leftTruncate")
    void setMinDoesNotAffectLeftTruncate(int min) {
        // given
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: default true");
        // when
        formatInfo.setMin(min);
        // then
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate must remain true after setMin(" + min + ")");
    }

    @Test
    @DisplayName("Multiple state transitions – false → true → false")
    void multipleStateTransitionsFalseTrueFalse() {
        // given
        formatInfo.setLeftTruncate(false);
        formatInfo.setLeftTruncate(true);
        // when
        formatInfo.setLeftTruncate(false);
        // then
        assertFalse(formatInfo.isLeftTruncate(), "Final state after false→true→false must be false");
    }

    @Test
    @DisplayName("Multiple state transitions – false → true")
    void multipleStateTransitionsFalseTrue() {
        // given
        formatInfo.setLeftTruncate(false);
        // when
        formatInfo.setLeftTruncate(true);
        // then
        assertTrue(formatInfo.isLeftTruncate(), "Final state after false→true must be true");
    }

    @Test
    @DisplayName("valueOf parsing retains default leftTruncate when format does not specify truncation direction")
    void valueOfParsingRetainsDefaultLeftTruncate() {
        // The string "5" (or "%5c") does not contain a '-' which would indicate right‑truncate.
        // According to Logback's FormatInfo.valueOf contract, leftTruncate stays at its default.
        FormatInfo parsed = FormatInfo.valueOf("5");
        assertNotNull(parsed, "valueOf should return a non‑null instance");
        assertTrue(parsed.isLeftTruncate(), "Parsed FormatInfo must have leftTruncate == true when format does not specify direction");
    }
}
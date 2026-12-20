package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class FormatInfo_setLeftPad_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it leaves leftPad at its default value (true).
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental reuse.
        formatInfo = null;
    }

    private static Stream<Arguments> setLeftPadBasicCases() {
        return Stream.of(// input, expected
        // setLeftPad(true) keeps true
        Arguments.of(true, true), // setLeftPad(false) makes it false
        Arguments.of(false, false), // idempotent false
        // setLeftPad(false) again – still false
        Arguments.of(false, false), // toggle back to true
        // after false, setLeftPad(true) → true
        Arguments.of(true, true));
    }

    @Test
    @DisplayName("Default leftPad value should be true")
    void defaultLeftPadIsTrue() {
        // given – formatInfo is created in @BeforeEach
        // when
        boolean leftPad = formatInfo.isLeftPad();
        // then
        assertTrue(leftPad, "leftPad should be true by default");
    }

    @Test
    @DisplayName("setLeftPad(false) should disable left padding")
    void setLeftPadToFalse() {
        // given
        assertTrue(formatInfo.isLeftPad(), "pre‑condition: leftPad starts as true");
        // when
        formatInfo.setLeftPad(false);
        // then
        assertFalse(formatInfo.isLeftPad(), "leftPad should be false after setLeftPad(false)");
    }

    @Test
    @DisplayName("setLeftPad(true) should enable left padding")
    void setLeftPadToTrue() {
        // given
        // flip it first
        formatInfo.setLeftPad(false);
        assertFalse(formatInfo.isLeftPad(), "pre‑condition: leftPad is false");
        // when
        formatInfo.setLeftPad(true);
        // then
        assertTrue(formatInfo.isLeftPad(), "leftPad should be true after setLeftPad(true)");
    }

    @Test
    @DisplayName("setLeftPad does not affect min, max or leftTruncate")
    void setLeftPadDoesNotAlterOtherState() {
        // given – initialise with non‑default values
        // Assuming a constructor (min, max, leftPad, leftTruncate) exists.
        formatInfo = new FormatInfo(5, 10, true, true);
        assertEquals(5, formatInfo.getMin(), "pre‑condition: min");
        assertEquals(10, formatInfo.getMax(), "pre‑condition: max");
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: leftTruncate");
        // when – change only leftPad
        formatInfo.setLeftPad(false);
        // then – verify other fields unchanged
        assertEquals(5, formatInfo.getMin(), "min should remain unchanged");
        assertEquals(10, formatInfo.getMax(), "max should remain unchanged");
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate should remain unchanged");
    }

    /**
     * Parameterized test that covers the basic contract of {@code setLeftPad}.
     * Each row corresponds to a JSON test case from the *setLeftPad* group.
     */
    @ParameterizedTest(name = "[{index}] setLeftPad({0}) => isLeftPad() == {1}")
    @MethodSource("setLeftPadBasicCases")
    @DisplayName("setLeftPad basic behaviour")
    void setLeftPadBasicBehaviour(boolean input, boolean expected) {
        // given – pre‑condition is the default true, but we deliberately set a
        // different value first when the expected result is false to also test
        // idempotence.
        if (!expected) {
            // flip it once so we can verify that calling setLeftPad(false) really
            // changes the state.
            formatInfo.setLeftPad(true);
            assertTrue(formatInfo.isLeftPad(), "pre‑condition: leftPad should start as true");
        }
        // when
        formatInfo.setLeftPad(input);
        // then
        assertEquals(expected, formatInfo.isLeftPad(), () -> "after setLeftPad(" + input + "), isLeftPad() should be " + expected);
    }

    @Test
    @DisplayName("setLeftPad does not affect leftTruncate flag")
    void setLeftPadDoesNotAffectLeftTruncate() {
        // given – explicitly enable leftTruncate
        formatInfo.setLeftTruncate(true);
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: leftTruncate should be true");
        // when
        formatInfo.setLeftPad(false);
        // then
        assertFalse(formatInfo.isLeftPad(), "leftPad should be false after setLeftPad(false)");
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate must remain unchanged");
    }

    @Test
    @DisplayName("setLeftPad does not alter min / max values")
    void setLeftPadDoesNotAlterMinMax() {
        // given – initialise with non‑default min/max
        formatInfo.setMin(5);
        formatInfo.setMax(10);
        assertEquals(5, formatInfo.getMin(), "pre‑condition: min");
        assertEquals(10, formatInfo.getMax(), "pre‑condition: max");
        // when – change only leftPad
        formatInfo.setLeftPad(true);
        // then – verify min / max unchanged
        assertEquals(5, formatInfo.getMin(), "min should remain unchanged");
        assertEquals(10, formatInfo.getMax(), "max should remain unchanged");
        assertTrue(formatInfo.isLeftPad(), "leftPad should be true after setLeftPad(true)");
    }

    @Test
    @DisplayName("Stress‑test toggling leftPad multiple times")
    void stressTestToggleLeftPad() {
        // given – start from default (true)
        assertTrue(formatInfo.isLeftPad(), "pre‑condition: default leftPad true");
        // when – perform the toggle sequence described in the JSON case
        // false
        formatInfo.setLeftPad(false);
        // true
        formatInfo.setLeftPad(true);
        // false
        formatInfo.setLeftPad(false);
        // false again (idempotent)
        formatInfo.setLeftPad(false);
        // then
        assertFalse(formatInfo.isLeftPad(), "final leftPad should be false after the sequence");
    }

    @Test
    @DisplayName("Idempotent true assignments after a false")
    void idempotentTrueAssignments() {
        // given – start with false
        formatInfo.setLeftPad(false);
        assertFalse(formatInfo.isLeftPad(), "pre‑condition: leftPad false");
        // when – apply true three times
        formatInfo.setLeftPad(true);
        formatInfo.setLeftPad(true);
        formatInfo.setLeftPad(true);
        // then
        assertTrue(formatInfo.isLeftPad(), "leftPad should be true after repeated setLeftPad(true)");
    }

    @Test
    @DisplayName("setLeftPad works on FormatInfo created via valueOf")
    void setLeftPadOnValueOfInstance() {
        // given – create an instance using the static factory.
        // The pattern "%5.5" is a typical valid format string.
        FormatInfo fromFactory = FormatInfo.valueOf("%5.5");
        assertNotNull(fromFactory, "valueOf should return a non‑null instance");
        // The factory may set leftPad according to the pattern; we don't care
        // about its initial value, only that the setter works.
        boolean initial = fromFactory.isLeftPad();
        // when
        fromFactory.setLeftPad(false);
        // then
        assertFalse(fromFactory.isLeftPad(), "after setLeftPad(false) the flag must be false regardless of the initial state");
        // Ensure other fields are still accessible (no NPE) – we check min/max stay
        // whatever they were.
        assertDoesNotThrow(() -> {
            int min = fromFactory.getMin();
            int max = fromFactory.getMax();
        }, "getMin/getMax should remain callable after setLeftPad");
    }
}

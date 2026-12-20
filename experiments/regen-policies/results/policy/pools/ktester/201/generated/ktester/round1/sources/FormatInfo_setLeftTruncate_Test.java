package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class FormatInfo_setLeftTruncate_Test {

    private FormatInfo formatInfo;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor which sets leftTruncate to true.
        formatInfo = new FormatInfo();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        formatInfo = null;
    }

    static Stream<Arguments> multipleInvocationProvider() {
        return Stream.of(// true → false → true  => true
        Arguments.of(new boolean[] { true, false, true }, true), // false → false        => false
        Arguments.of(new boolean[] { false, false }, false));
    }

    static Stream<Arguments> leftPadInteractionProvider() {
        return Stream.of(Arguments.of(true, false), Arguments.of(false, true));
    }

    @Test
    @DisplayName("Default leftTruncate should be true")
    void defaultLeftTruncateIsTrue() {
        // given – formatInfo created in @BeforeEach
        // when
        boolean actual = formatInfo.isLeftTruncate();
        // then
        assertTrue(actual, "leftTruncate should be true by default");
    }

    @Test
    @DisplayName("setLeftTruncate(false) should change leftTruncate to false")
    void setLeftTruncateToFalse() {
        // pre‑condition
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: default is true");
        // when
        formatInfo.setLeftTruncate(false);
        // then
        assertFalse(formatInfo.isLeftTruncate(), "leftTruncate should be false after invoking setLeftTruncate(false)");
    }

    @Test
    @DisplayName("setLeftTruncate(true) should keep leftTruncate true")
    void setLeftTruncateToTrue() {
        // given
        // change state first
        formatInfo.setLeftTruncate(false);
        assertFalse(formatInfo.isLeftTruncate(), "pre‑condition: leftTruncate is false");
        // when
        formatInfo.setLeftTruncate(true);
        // then
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate should be true after invoking setLeftTruncate(true)");
    }

    @Test
    @DisplayName("setLeftTruncate works with constructor that sets initial value")
    void constructorWithInitialLeftTruncate() {
        // given a constructor that allows us to set leftTruncate to false
        FormatInfo custom = new FormatInfo(1, 2, false, false);
        assertFalse(custom.isLeftTruncate(), "initial leftTruncate should be false");
        // when
        custom.setLeftTruncate(true);
        // then
        assertTrue(custom.isLeftTruncate(), "leftTruncate should be true after setter call");
    }

    @Test
    @DisplayName("setLeftTruncate does not modify leftPad flag")
    void setLeftTruncateDoesNotAffectLeftPad() {
        // leftPad defaults to false; verify it stays unchanged
        boolean initialLeftPad = formatInfo.isLeftPad();
        formatInfo.setLeftTruncate(false);
        assertEquals(initialLeftPad, formatInfo.isLeftPad(), "leftPad must remain unchanged after setLeftTruncate");
    }

    @ParameterizedTest(name = "{index}: sequence={0} => expected={1}")
    @MethodSource("multipleInvocationProvider")
    @DisplayName("Multiple invocations of setLeftTruncate")
    void multipleInvocations(boolean[] sequence, boolean expected) {
        // Apply each value in the sequence
        for (boolean value : sequence) {
            formatInfo.setLeftTruncate(value);
        }
        // Verify final state
        assertEquals(expected, formatInfo.isLeftTruncate(), "Final leftTruncate does not match expected after sequence " + java.util.Arrays.toString(sequence));
    }

    @ParameterizedTest(name = "{index}: leftPad={0}, leftTruncate={1} => leftPad stays {0}")
    @MethodSource("leftPadInteractionProvider")
    @DisplayName("setLeftTruncate must not affect leftPad flag")
    void leftPadUnchanged(boolean initialLeftPad, boolean leftTruncateValue) {
        // set leftPad first
        formatInfo.setLeftPad(initialLeftPad);
        assertEquals(initialLeftPad, formatInfo.isLeftPad(), "pre‑condition: leftPad should be " + initialLeftPad);
        // invoke setter for leftTruncate
        formatInfo.setLeftTruncate(leftTruncateValue);
        // leftPad must remain unchanged
        assertEquals(initialLeftPad, formatInfo.isLeftPad(), "leftPad must remain " + initialLeftPad + " after setLeftTruncate(" + leftTruncateValue + ")");
    }

    @Test
    @DisplayName("setLeftTruncate does not modify min/max values")
    void leftTruncateDoesNotAffectMinMax() {
        // given explicit min and max
        formatInfo.setMin(5);
        formatInfo.setMax(10);
        assertEquals(5, formatInfo.getMin(), "pre‑condition: min should be 5");
        assertEquals(10, formatInfo.getMax(), "pre‑condition: max should be 10");
        // when
        formatInfo.setLeftTruncate(false);
        // then
        assertEquals(5, formatInfo.getMin(), "min must remain 5 after setLeftTruncate");
        assertEquals(10, formatInfo.getMax(), "max must remain 10 after setLeftTruncate");
    }

    @Test
    @DisplayName("FormatInfo with leftTruncate=false is not equal to default instance")
    void equalityAffectedByLeftTruncate() {
        // default instance (leftTruncate = true)
        FormatInfo defaultInfo = new FormatInfo();
        // instance with leftTruncate = false
        FormatInfo altered = new FormatInfo();
        altered.setLeftTruncate(false);
        // verify inequality
        assertNotEquals(defaultInfo, altered, "Instances differing only by leftTruncate should not be equal");
    }

    @Test
    @DisplayName("Repeated setLeftTruncate(true) after other mutations keeps state")
    void idempotentAfterOtherMutations() {
        // mutate max first
        formatInfo.setMax(20);
        assertEquals(20, formatInfo.getMax(), "pre‑condition: max = 20");
        // set leftTruncate to true (already true, but call for completeness)
        formatInfo.setLeftTruncate(true);
        assertTrue(formatInfo.isLeftTruncate(), "pre‑condition: leftTruncate = true");
        // mutate max again
        formatInfo.setMax(30);
        assertEquals(30, formatInfo.getMax(), "max should be updated to 30");
        // call setLeftTruncate(true) again
        formatInfo.setLeftTruncate(true);
        // final assertions
        assertTrue(formatInfo.isLeftTruncate(), "leftTruncate must stay true");
        assertEquals(30, formatInfo.getMax(), "max must retain the latest value 30");
    }
}

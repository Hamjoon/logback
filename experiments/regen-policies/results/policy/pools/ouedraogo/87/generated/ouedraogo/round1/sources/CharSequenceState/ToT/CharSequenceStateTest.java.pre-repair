package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CharSequenceState}.
 *
 * The tests are written from the perspective of three “experts”:
 * 1. **ConstructorExpert** – verifies proper initialization of fields.
 * 2. **IncrementExpert** – checks the behaviour of {@code incrementOccurrences()} under normal,
 *    repeated and overflow conditions.
 * 3. **IndependenceExpert** – ensures that separate instances do not interfere with each other
 *    and that edge‑case characters are handled correctly.
 *
 * All tests use only the API that is visible in the supplied source file.
 */
public class CharSequenceStateTest {

    /* --------------------------------------------------------------------- */
    /* ConstructorExpert – basic construction tests                           */
    /* --------------------------------------------------------------------- */

    /** Verify that the constructor stores the supplied character and
     *  initializes {@code occurrences} to 1. */
    @Test
    public void constructor_ShouldInitializeFieldsCorrectly() {
        char testChar = 'A';
        CharSequenceState state = new CharSequenceState(testChar);

        assertEquals("The stored character should match the argument", testChar, state.c);
        assertEquals("Occurrences must start at 1", 1, state.occurrences);
    }

    /** Edge‑case: the null character (U+0000) must be stored without alteration. */
    @Test
    public void constructor_ShouldHandleNullCharacter() {
        char nullChar = '\0';
        CharSequenceState state = new CharSequenceState(nullChar);

        assertEquals("Null character should be stored correctly", nullChar, state.c);
        assertEquals("Occurrences must start at 1 even for null char", 1, state.occurrences);
    }

    /** Edge‑case: a Unicode supplementary character (e.g., Greek omega) */
    @Test
    public void constructor_ShouldHandleUnicodeCharacter() {
        char greekOmega = '\u03A9'; // Ω
        CharSequenceState state = new CharSequenceState(greekOmega);

        assertEquals("Unicode character should be stored correctly", greekOmega, state.c);
        assertEquals("Occurrences must start at 1 for Unicode char", 1, state.occurrences);
    }

    /* --------------------------------------------------------------------- */
    /* IncrementExpert – tests for incrementOccurrences()                      */
    /* --------------------------------------------------------------------- */

    /** Single increment must raise the counter from 1 to 2. */
    @Test
    public void incrementOccurrences_ShouldIncreaseByOne() {
        CharSequenceState state = new CharSequenceState('x');
        state.incrementOccurrences();

        assertEquals("After one increment, occurrences should be 2", 2, state.occurrences);
    }

    /** Repeated increments must accumulate correctly. */
    @Test
    public void incrementOccurrences_MultipleCalls_ShouldAccumulate() {
        CharSequenceState state = new CharSequenceState('y');
        final int increments = 10;
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }
        // initial 1 + 10 increments = 11
        assertEquals("Occurrences should reflect 1 + number of increments", 1 + increments, state.occurrences);
    }

    /** Verify that integer overflow behaves as defined by Java (wrap‑around). */
    @Test
    public void incrementOccurrences_WhenOverflow_ShouldWrapToNegative() {
        CharSequenceState state = new CharSequenceState('z');
        // Directly set the package‑visible field to Integer.MAX_VALUE
        state.occurrences = Integer.MAX_VALUE;
        state.incrementOccurrences();

        assertEquals("After overflow, occurrences should wrap to Integer.MIN_VALUE",
                Integer.MIN_VALUE, state.occurrences);
    }

    /* --------------------------------------------------------------------- */
    /* IndependenceExpert – interaction between multiple instances            */
    /* --------------------------------------------------------------------- */

    /** Two distinct objects must maintain independent state. */
    @Test
    public void multipleInstances_ShouldMaintainSeparateCounters() {
        CharSequenceState stateA = new CharSequenceState('a');
        CharSequenceState stateB = new CharSequenceState('b');

        // Increment stateA three times, stateB once
        stateA.incrementOccurrences(); // 2
        stateA.incrementOccurrences(); // 3
        stateA.incrementOccurrences(); // 4
        stateB.incrementOccurrences();   // 2

        assertEquals("State A should have 4 occurrences", 4, stateA.occurrences);
        assertEquals("State B should have 2 occurrences", 2, stateB.occurrences);
    }

    /** Ensure that different characters do not affect each other's counters. */
    @Test
    public void differentCharacters_ShouldNotImpactOccurrences() {
        CharSequenceState stateNewline = new CharSequenceState('\n');
        CharSequenceState stateTab = new CharSequenceState('\t');

        // No increments – just verify initial state
        assertEquals("Newline state should start at 1", 1, stateNewline.occurrences);
        assertEquals("Tab state should start at 1", 1, stateTab.occurrences);
        assertEquals("Stored character should be newline", '\n', stateNewline.c);
        assertEquals("Stored character should be tab", '\t', stateTab.c);
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity checks                                               */
    /* --------------------------------------------------------------------- */

    /** The class is package‑private; the test resides in the same package,
     *  therefore direct field access is allowed and verified. */
    @Test
    public void directFieldAccess_ShouldBePossibleWithinPackage() {
        CharSequenceState state = new CharSequenceState('k');
        // Modify the mutable field directly
        state.occurrences = 42;
        assertEquals("Direct modification of occurrences should be reflected", 42, state.occurrences);
    }
}

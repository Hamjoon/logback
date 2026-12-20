package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit 4 test suite for {@link CharSequenceState}.
 *
 * <p>Tests cover:
 * <ul>
 *   <li>Constructor behavior with a variety of character inputs.</li>
 *   <li>Initial state of the {@code occurrences} field.</li>
 *   <li>Correctness of {@code incrementOccurrences()} after one or many calls.</li>
 *   <li>Independence of state between different instances.</li>
 * </ul>
 *
 * The class under test is package‑private; the test resides in the same package
 * to allow direct access to its members.
 */
public class CharSequenceStateTest {

    /**
     * Verify that the constructor stores the supplied character correctly
     * and initializes {@code occurrences} to 1.
     */
    @Test
    public void testConstructorInitialState() {
        char testChar = 'A';
        CharSequenceState state = new CharSequenceState(testChar);
        assertEquals("Stored character should match the argument", testChar, state.c);
        assertEquals("Occurrences should be initialised to 1", 1, state.occurrences);
    }

    /**
     * Constructor should work with a range of Unicode characters,
     * including whitespace, the null character and the maximum char value.
     */
    @Test
    public void testConstructorWithVariousChars() {
        char[] chars = { '\0', ' ', '\n', '\u00A9', '\uFFFF' };
        for (char ch : chars) {
            CharSequenceState state = new CharSequenceState(ch);
            assertEquals("Stored character should match the argument", ch, state.c);
            assertEquals("Occurrences should start at 1 for char " + Integer.toHexString(ch), 1, state.occurrences);
        }
    }

    /**
     * A single call to {@code incrementOccurrences()} must increase the counter by one.
     */
    @Test
    public void testSingleIncrement() {
        CharSequenceState state = new CharSequenceState('x');
        state.incrementOccurrences();
        assertEquals("Occurrences should be 2 after one increment", 2, state.occurrences);
    }

    /**
     * Multiple increments should accumulate correctly.
     */
    @Test
    public void testMultipleIncrements() {
        CharSequenceState state = new CharSequenceState('y');
        int increments = 5;
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }
        assertEquals("Occurrences should be initial 1 plus 5 increments", 1 + increments, state.occurrences);
    }

    /**
     * Ensure that separate instances maintain independent state.
     */
    @Test
    public void testIndependentInstances() {
        CharSequenceState stateA = new CharSequenceState('a');
        CharSequenceState stateB = new CharSequenceState('b');

        // Increment only stateA
        stateA.incrementOccurrences();
        stateA.incrementOccurrences();

        // Verify stateA
        assertEquals("StateA occurrences should be 3", 3, stateA.occurrences);
        assertEquals("StateA character should be 'a'", 'a', stateA.c);

        // Verify stateB remains untouched
        assertEquals("StateB occurrences should remain 1", 1, stateB.occurrences);
        assertEquals("StateB character should be 'b'", 'b', stateB.c);
    }

    /**
     * Edge case: calling {@code incrementOccurrences()} many times should continue to work
     * without throwing (int overflow is allowed by Java semantics). We perform a modest
     * number of increments to demonstrate stability.
     */
    @Test
    public void testManyIncrementsStability() {
        CharSequenceState state = new CharSequenceState('z');
        int increments = 10_000; // a large but reasonable number for a unit test
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }
        assertEquals("Occurrences should be initial 1 plus 10,000 increments", 1 + increments, state.occurrences);
    }
}

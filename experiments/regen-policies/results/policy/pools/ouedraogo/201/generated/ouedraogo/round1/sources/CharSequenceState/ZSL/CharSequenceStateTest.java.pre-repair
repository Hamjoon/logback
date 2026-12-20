package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceState;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link CharSequenceState}.
 * <p>
 * The tests verify:
 * <ul>
 *   <li>Constructor correctly initializes the character and the occurrence count.</li>
 *   <li>{@code incrementOccurrences()} correctly increments the counter.</li>
 *   <li>Multiple instances maintain independent state.</li>
 *   <li>Repeated increments behave as expected.</li>
 * </ul>
 * </p>
 */
public class CharSequenceStateTest {

    @Test
    public void testConstructorInitializesFields() {
        char testChar = 'A';
        CharSequenceState state = new CharSequenceState(testChar);

        // Verify that the stored character matches the constructor argument
        assertEquals("Character should be initialized by constructor", testChar, state.c);

        // Verify that occurrences starts at 1
        assertEquals("Occurrences should be initialized to 1", 1, state.occurrences);
    }

    @Test
    public void testIncrementOccurrencesOnce() {
        CharSequenceState state = new CharSequenceState('x');

        state.incrementOccurrences();

        // After a single increment the count should be 2
        assertEquals("Occurrences should be 2 after one increment", 2, state.occurrences);
    }

    @Test
    public void testIncrementOccurrencesMultipleTimes() {
        CharSequenceState state = new CharSequenceState('z');

        // Increment 5 times
        for (int i = 0; i < 5; i++) {
            state.incrementOccurrences();
        }

        // Initial 1 + 5 increments = 6
        assertEquals("Occurrences should reflect multiple increments", 6, state.occurrences);
    }

    @Test
    public void testInstancesMaintainIndependentState() {
        CharSequenceState first = new CharSequenceState('a');
        CharSequenceState second = new CharSequenceState('a');

        // Increment only the first instance several times
        for (int i = 0; i < 3; i++) {
            first.incrementOccurrences();
        }

        // Verify first instance count
        assertEquals("First instance should have 4 occurrences (1 + 3)", 4, first.occurrences);

        // Verify second instance remains untouched
        assertEquals("Second instance should still have initial occurrence", 1, second.occurrences);
    }

    @Test
    public void testLargeNumberOfIncrementsDoesNotAffectChar() {
        CharSequenceState state = new CharSequenceState('Ω'); // a non‑ASCII character

        int increments = 1000;
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }

        // Expected occurrences = initial 1 + increments
        int expected = 1 + increments;
        assertEquals("Occurrences should equal initial plus number of increments", expected, state.occurrences);

        // Ensure the stored character remains unchanged
        assertEquals("Stored character should stay unchanged after many increments", 'Ω', state.c);
    }

    @Test
    public void testOccurrencesUsingHamcrestMatcher() {
        CharSequenceState state = new CharSequenceState('b');
        state.incrementOccurrences(); // now 2
        state.incrementOccurrences(); // now 3

        // Using Hamcrest to demonstrate matcher usage
        assertThat("Occurrences should be greater than 2 after two increments", state.occurrences,
                Matchers.greaterThan(2));
        assertThat("Occurrences should be less than or equal to 3", state.occurrences,
                Matchers.lessThanOrEqualTo(3));
    }
}

package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceStateTest {

    /* -------------------------------------------------------------
     *  Basic tests – constructor and single increment
     * ------------------------------------------------------------- */

    @Test
    public void constructorInitialisesFieldsCorrectly() {
        CharSequenceState state = new CharSequenceState('a');
        assertEquals('a', state.c);
        assertEquals(1, state.occurrences);
    }

    @Test
    public void incrementOccurrencesIncreasesCountByOne() {
        CharSequenceState state = new CharSequenceState('b');
        state.incrementOccurrences(); // should become 2
        assertEquals(2, state.occurrences);
    }

    /* -------------------------------------------------------------
     *  Edge‑case tests
     * ------------------------------------------------------------- */

    @Test
    public void constructorShouldStoreLowestChar() {
        CharSequenceState state = new CharSequenceState('\u0000');
        assertEquals('\u0000', state.c);
        assertEquals(1, state.occurrences);
    }

    @Test
    public void constructorShouldStoreHighestChar() {
        CharSequenceState state = new CharSequenceState('\uFFFF');
        assertEquals('\uFFFF', state.c);
        assertEquals(1, state.occurrences);
    }

    @Test
    public void incrementMultipleTimesAccumulatesCorrectly() {
        CharSequenceState state = new CharSequenceState('x');
        for (int i = 0; i < 5; i++) {
            state.incrementOccurrences();
        }
        // initial 1 + 5 increments = 6
        assertEquals(6, state.occurrences);
    }

    @Test
    public void incrementCausesIntegerOverflow() {
        CharSequenceState state = new CharSequenceState('z');

        // Force occurrences to Integer.MAX_VALUE using reflection
        try {
            java.lang.reflect.Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            occField.setInt(state, Integer.MAX_VALUE);
        } catch (Exception e) {
            fail("Unable to set occurrences via reflection: " + e);
        }

        // One more increment should wrap to Integer.MIN_VALUE
        state.incrementOccurrences();
        assertEquals(Integer.MIN_VALUE, state.occurrences);
    }
}

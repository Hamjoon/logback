package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharSequenceStateTest {

    /** 
     * List of public members of {@link CharSequenceState}:
     * <ul>
     *   <li>public CharSequenceState(char c) – constructor</li>
     *   <li>void incrementOccurrences() – package‑private method (accessible from same package)</li>
     * </ul>
     */

    /** 
     * Basic test: verifies that the constructor stores the supplied character
     * and initializes {@code occurrences} to 1.
     */
    @Test
    public void testConstructorInitializesFields() {
        char testChar = 'x';
        CharSequenceState state = new CharSequenceState(testChar);
        assertEquals("Character should be stored correctly", testChar, state.c);
        assertEquals("Occurrences should start at 1", 1, state.occurrences);
    }

    /** 
     * Basic test: a single call to {@code incrementOccurrences} increases the
     * counter by exactly one.
     */
    @Test
    public void testIncrementOccurrencesOnce() {
        CharSequenceState state = new CharSequenceState('a');
        state.incrementOccurrences();
        assertEquals("Occurrences should be 2 after one increment", 2, state.occurrences);
    }

    /** 
     * Basic test: multiple calls to {@code incrementOccurrences} accumulate correctly.
     */
    @Test
    public void testIncrementOccurrencesMultipleTimes() {
        CharSequenceState state = new CharSequenceState('b');
        for (int i = 0; i < 5; i++) {
            state.incrementOccurrences();
        }
        assertEquals("Occurrences should be 6 after five increments", 6, state.occurrences);
    }

    /** 
     * Edge‑case test: verify behavior with a variety of characters,
     * including the null character, whitespace, and a non‑BMP Unicode character.
     */
    @Test
    public void testConstructorWithVariousCharacters() {
        char[] testChars = { '\0', ' ', '\n', '\u20AC', '\uD83D' }; // null, space, newline, Euro sign, high surrogate
        for (char ch : testChars) {
            CharSequenceState state = new CharSequenceState(ch);
            assertEquals("Stored character should match input", ch, state.c);
            assertEquals("Occurrences should start at 1 for each new instance", 1, state.occurrences);
        }
    }

    /** 
     * Edge‑case test: integer overflow scenario.
     * After enough increments the {@code occurrences} field will wrap around.
     * This test ensures that the wrap‑around follows Java's int overflow rules.
     */
    @Test
    public void testOccurrencesOverflow() {
        CharSequenceState state = new CharSequenceState('z');
        // Set occurrences close to Integer.MAX_VALUE manually (allowed because test is in same package)
        state.occurrences = Integer.MAX_VALUE - 1;
        state.incrementOccurrences(); // should become Integer.MAX_VALUE
        assertEquals("Occurrences should be Integer.MAX_VALUE", Integer.MAX_VALUE, state.occurrences);
        state.incrementOccurrences(); // overflow to Integer.MIN_VALUE
        assertEquals("Occurrences should overflow to Integer.MIN_VALUE", Integer.MIN_VALUE, state.occurrences);
    }

    /** 
     * Verify that the class does not expose any public methods other than the constructor.
     * This is a compile‑time check using reflection.
     */
    @Test
    public void testPublicMethodVisibility() {
        java.lang.reflect.Method[] methods = CharSequenceState.class.getMethods();
        // The only public method should be the constructor (reflected as a method via getMethods? actually constructors are separate)
        // So we expect zero public instance methods besides those inherited from Object.
        long customPublicMethods = java.util.Arrays.stream(methods)
                .filter(m -> m.getDeclaringClass() == CharSequenceState.class)
                .count();
        assertThat("CharSequenceState should not expose public instance methods", customPublicMethods, is(0L));
    }
}

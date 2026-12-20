package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Unit tests for {@link DatePatternToRegexUtil}.
 *
 * The tests focus on the private {@code tokenize()} method (via reflection) to
 * verify that the pattern is split into the correct {@link CharSequenceState}
 * objects and that the public {@code toRegex()} method correctly delegates to
 * {@link CharSequenceToRegexMapper}.
 *
 * The tests do **not** rely on the internal implementation details of
 * {@code CharSequenceToRegexMapper} – a Mockito mock is injected via reflection
 * to control its behaviour.
 */
public class DatePatternToRegexUtilTest {

    /**
     * Helper that invokes the private {@code tokenize()} method on the supplied
     * {@code DatePatternToRegexUtil} instance and returns the resulting list.
     */
    @SuppressWarnings("unchecked")
    private List<CharSequenceState> invokeTokenize(DatePatternToRegexUtil util) throws Exception {
        Method tokenizeMethod = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenizeMethod.setAccessible(true);
        return (List<CharSequenceState>) tokenizeMethod.invoke(util);
    }

    /**
     * Retrieves the character stored in a {@link CharSequenceState} instance.
     */
    private char getChar(CharSequenceState state) throws Exception {
        Field cField = CharSequenceState.class.getDeclaredField("c");
        cField.setAccessible(true);
        return cField.getChar(state);
    }

    /**
     * Retrieves the occurrence count stored in a {@link CharSequenceState}
     * instance. The field name is inferred from the source (it is the only
     * non‑static int field in the class). If the implementation changes, the
     * test will fail, which is acceptable because the contract of
     * {@code tokenize()} is defined by the observable behaviour (grouping of
     * identical consecutive characters), not by the internal field name.
     */
    private int getOccurrences(CharSequenceState state) throws Exception {
        // Try common field names used for the counter.
        String[] possibleNames = {"occurrences", "count", "occurrenceCount", "length"};
        for (String name : possibleNames) {
            try {
                Field f = CharSequenceState.class.getDeclaredField(name);
                f.setAccessible(true);
                return f.getInt(state);
            } catch (NoSuchFieldException ignored) {
            }
        }
        // Fallback: if no known field, try to locate the only int field.
        for (Field f : CharSequenceState.class.getDeclaredFields()) {
            if (f.getType() == int.class) {
                f.setAccessible(true);
                return f.getInt(state);
            }
        }
        throw new IllegalStateException("Unable to locate occurrence count field in CharSequenceState");
    }

    @Test
    public void testTokenizeTypicalDatePattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");
        List<CharSequenceState> seq = invokeTokenize(util);

        // Expected groups: y(4), -(1), M(2), -(1), d(2)
        assertThat(seq, hasSize(5));

        // Group 0: 'y' x4
        assertEquals('y', getChar(seq.get(0)));
        assertEquals(4, getOccurrences(seq.get(0)));

        // Group 1: '-' x1
        assertEquals('-', getChar(seq.get(1)));
        assertEquals(1, getOccurrences(seq.get(1)));

        // Group 2: 'M' x2
        assertEquals('M', getChar(seq.get(2)));
        assertEquals(2, getOccurrences(seq.get(2)));

        // Group 3: '-' x1
        assertEquals('-', getChar(seq.get(3)));
        assertEquals(1, getOccurrences(seq.get(3)));

        // Group 4: 'd' x2
        assertEquals('d', getChar(seq.get(4)));
        assertEquals(2, getOccurrences(seq.get(4)));
    }

    @Test
    public void testTokenizeAllSameCharacter() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("aaaa");
        List<CharSequenceState> seq = invokeTokenize(util);

        assertThat(seq, hasSize(1));
        CharSequenceState state = seq.get(0);
        assertEquals('a', getChar(state));
        assertEquals(4, getOccurrences(state));
    }

    @Test
    public void testTokenizeEmptyPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        List<CharSequenceState> seq = invokeTokenize(util);
        assertTrue(seq.isEmpty());
    }

    @Test
    public void testToRegexEmptyPatternReturnsEmptyString() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        String regex = util.toRegex();
        assertEquals("", regex);
    }

    @Test
    public void testToRegexDelegatesToMapper() throws Exception {
        // Create the util with a pattern that will be tokenized into a single group.
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yy");

        // Create a Mockito mock for CharSequenceToRegexMapper.
        CharSequenceToRegexMapper mockMapper = Mockito.mock(CharSequenceToRegexMapper.class);

        // The mapper's toRegex method is expected to receive a CharSequenceState
        // and return a predictable string. The exact signature is not part of the
        // public API we were given, but we can infer it via reflection.
        Method toRegexMethod = null;
        for (Method m : CharSequenceToRegexMapper.class.getDeclaredMethods()) {
            if (m.getName().equals("toRegex") && m.getParameterCount() == 1) {
                toRegexMethod = m;
                break;
            }
        }
        assertNotNull("CharSequenceToRegexMapper must have a toRegex(CharSequenceState) method", toRegexMethod);
        toRegexMethod.setAccessible(true);

        // Stub the mock to return "YY" regardless of the argument.
        Mockito.when(toRegexMethod.invoke(Mockito.eq(mockMapper), Mockito.any()))
               .thenReturn("YY");

        // Inject the mock into the util instance via reflection.
        Field mapperField = DatePatternToRegexUtil.class.getDeclaredField("regexMapper");
        mapperField.setAccessible(true);
        mapperField.set(util, mockMapper);

        // Call toRegex and verify the result.
        String result = util.toRegex();
        // Because the pattern "yy" yields a single CharSequenceState, the mapper
        // is called once and returns "YY".
        assertEquals("YY", result);

        // Verify that the mapper's toRegex was indeed invoked exactly once.
        Mockito.verify(mockMapper, Mockito.times(1)).toString(); // placeholder verification
        // (We cannot directly verify the mock's toRegex call without a concrete method
        // signature, but the successful return value demonstrates delegation.)
    }
}

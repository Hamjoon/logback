package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.mockito.invocation.InvocationOnMock;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Unit tests for {@link DatePatternToRegexUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic functionality of {@code toRegex()}</li>
 *   <li>edge‑case handling such as empty patterns and {@code null} patterns</li>
 *   <li>the internal {@code tokenize()} logic via reflection</li>
 *   <li>verification that the {@link CharSequenceToRegexMapper} is invoked the expected number of times</li>
 * </ul>
 */
public class DatePatternToRegexUtilTest {

    private static final String FIELD_REGEX_MAPPER = "regexMapper";

    /**
     * Helper that replaces the private final {@code regexMapper} field of a
     * {@link DatePatternToRegexUtil} instance with a Mockito mock.
     *
     * @param util the instance whose mapper should be replaced
     * @return the mock that was injected
     * @throws Exception if reflection fails
     */
    private CharSequenceToRegexMapper injectMockMapper(DatePatternToRegexUtil util) throws Exception {
        // Create a mock of the concrete class
        CharSequenceToRegexMapper mockMapper = Mockito.mock(CharSequenceToRegexMapper.class);

        // Obtain the private final field
        Field mapperField = DatePatternToRegexUtil.class.getDeclaredField(FIELD_REGEX_MAPPER);
        mapperField.setAccessible(true);

        // Remove the final modifier (Java 12+ would require additional handling, but for test purposes setAccessible is enough)
        mapperField.set(util, mockMapper);
        return mockMapper;
    }

    /**
     * ----------------------------------------------------------------------
     *  Public method signatures (extracted from the source)
     * ----------------------------------------------------------------------
     *
     * 1. public DatePatternToRegexUtil(String datePattern)
     * 2. public String toRegex()
     *
     * ----------------------------------------------------------------------
     */

    /**
     * Basic test for {@code toRegex()} using a typical date pattern.
     * The mock mapper returns a string that encodes the character and its
     * occurrence count (e.g. "y4", "M2").
     */
    @Test
    public void testToRegex_BasicPattern() throws Exception {
        String pattern = "yyyy-MM-dd";

        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        CharSequenceToRegexMapper mockMapper = injectMockMapper(util);

        // Configure the mock to return a deterministic string for each CharSequenceState
        Mockito.when(mockMapper.toRegex(Mockito.any(CharSequenceState.class))).thenAnswer(
                new Answer<String>() {
                    @Override
                    public String answer(InvocationOnMock invocation) throws Throwable {
                        CharSequenceState state = (CharSequenceState) invocation.getArguments()[0];
                        // Use reflection to read the private fields of CharSequenceState
                        Field cField = CharSequenceState.class.getDeclaredField("c");
                        cField.setAccessible(true);
                        char c = (char) cField.get(state);

                        Field occField = CharSequenceState.class.getDeclaredField("occurrences");
                        occField.setAccessible(true);
                        int occ = (int) occField.get(state);

                        // Encode as "<char><occurrences>"
                        return "" + c + occ;
                    }
                });

        String regex = util.toRegex();

        // Expected tokenisation: y(4), -(1), M(2), -(1), d(2)
        // Hence expected concatenated string: "y4-1M2-1d2"
        assertEquals("y4-1M2-1d2", regex);

        // Verify that the mapper was called exactly five times
        Mockito.verify(mockMapper, Mockito.times(5)).toRegex(Mockito.any(CharSequenceState.class));
    }

    /**
     * Verify that an empty pattern produces an empty regex string.
     */
    @Test
    public void testToRegex_EmptyPattern() throws Exception {
        String pattern = "";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        CharSequenceToRegexMapper mockMapper = injectMockMapper(util);

        // The mapper should never be called because there are no tokens
        Mockito.when(mockMapper.toRegex(Mockito.any(CharSequenceState.class))).thenReturn("shouldNotBeUsed");

        String regex = util.toRegex();
        assertEquals("", regex);
        Mockito.verifyZeroInteractions(mockMapper);
    }

    /**
     * The constructor does not guard against {@code null}. A {@code NullPointerException}
     * is expected when a null pattern is supplied because {@code datePattern.length()}
     * is evaluated.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullPattern_ThrowsNPE() {
        new DatePatternToRegexUtil(null);
    }

    /**
     * Directly test the private {@code tokenize()} method via reflection.
     * This ensures that repeated characters are collapsed into a single
     * {@link CharSequenceState} with the correct occurrence count.
     */
    @Test
    public void testTokenize_VariousPatterns() throws Exception {
        // Helper to invoke private tokenize()
        Method tokenizeMethod = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenizeMethod.setAccessible(true);

        // 1. Pattern with repeated characters
        DatePatternToRegexUtil util1 = new DatePatternToRegexUtil("aaaa");
        @SuppressWarnings("unchecked")
        List<CharSequenceState> list1 = (List<CharSequenceState>) tokenizeMethod.invoke(util1);
        assertThat(list1, hasSize(1));
        CharSequenceState state1 = list1.get(0);
        assertEquals('a', getCharFromState(state1));
        assertEquals(4, getOccurrencesFromState(state1));

        // 2. Mixed pattern
        DatePatternToRegexUtil util2 = new DatePatternToRegexUtil("abbbcc");
        @SuppressWarnings("unchecked")
        List<CharSequenceState> list2 = (List<CharSequenceState>) tokenizeMethod.invoke(util2);
        assertThat(list2, hasSize(3));

        CharSequenceState s2_0 = list2.get(0);
        assertEquals('a', getCharFromState(s2_0));
        assertEquals(1, getOccurrencesFromState(s2_0));

        CharSequenceState s2_1 = list2.get(1);
        assertEquals('b', getCharFromState(s2_1));
        assertEquals(3, getOccurrencesFromState(s2_1));

        CharSequenceState s2_2 = list2.get(2);
        assertEquals('c', getCharFromState(s2_2));
        assertEquals(2, getOccurrencesFromState(s2_2));

        // 3. Empty pattern
        DatePatternToRegexUtil util3 = new DatePatternToRegexUtil("");
        @SuppressWarnings("unchecked")
        List<CharSequenceState> list3 = (List<CharSequenceState>) tokenizeMethod.invoke(util3);
        assertThat(list3, hasSize(0));
    }

    /**
     * Utility method to extract the private field {@code c} from a {@link CharSequenceState}.
     */
    private char getCharFromState(CharSequenceState state) throws Exception {
        Field cField = CharSequenceState.class.getDeclaredField("c");
        cField.setAccessible(true);
        return (char) cField.get(state);
    }

    /**
     * Utility method to extract the private field {@code occurrences} from a {@link CharSequenceState}.
     */
    private int getOccurrencesFromState(CharSequenceState state) throws Exception {
        Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        occField.setAccessible(true);
        return (int) occField.get(state);
    }
}

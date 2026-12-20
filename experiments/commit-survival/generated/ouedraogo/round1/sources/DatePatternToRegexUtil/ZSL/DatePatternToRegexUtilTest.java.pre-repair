package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import ch.qos.logback.core.util.CharSequenceState;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DatePatternToRegexUtil}.
 *
 * The class under test contains three behaviours that are exercised:
 *
 * 1. **Tokenisation** – the private {@code tokenize()} method groups consecutive
 *    equal characters into a {@link CharSequenceState}.  The tests invoke the
 *    method via reflection and verify the size of the returned list as well as
 *    the character and occurrence count of each {@code CharSequenceState}.
 *
 * 2. **Empty / null handling** – an empty pattern should produce an empty
 *    regular‑expression string, while a {@code null} pattern must raise a
 *    {@link NullPointerException}.
 *
 * 3. **Regex construction** – the public {@code toRegex()} method delegates to
 *    {@link CharSequenceToRegexMapper#toRegex(CharSequenceState)} for each token.
 *    Using reflection we replace the internal {@code regexMapper} with a Mockito
 *    mock and verify that the concatenated result matches the stubbed values.
 *
 * The tests rely only on the public API of the classes listed in the problem
 * statement and on reflection to reach private members.  No subclassing or
 * external library code is used beyond JUnit‑4, Hamcrest and Mockito, which are
 * already imported.
 */
public class DatePatternToRegexUtilTest {

    private static final String FIELD_REGEX_MAPPER = "regexMapper";
    private static final String FIELD_DATE_PATTERN = "datePattern";

    /** Helper to invoke the private {@code tokenize()} method. */
    @SuppressWarnings("unchecked")
    private List<CharSequenceState> invokeTokenize(DatePatternToRegexUtil util) throws Exception {
        Method tokenizeMethod = DatePatternToRegexUtil.class.getDeclaredMethod("tokenize");
        tokenizeMethod.setAccessible(true);
        return (List<CharSequenceState>) tokenizeMethod.invoke(util);
    }

    /** Helper to read the private fields of {@link CharSequenceState}. */
    private char getStateChar(CharSequenceState state) throws Exception {
        Field f = CharSequenceState.class.getDeclaredField("c");
        f.setAccessible(true);
        return f.getChar(state);
    }

    private int getStateCount(CharSequenceState state) throws Exception {
        Field f = CharSequenceState.class.getDeclaredField("occurrences");
        f.setAccessible(true);
        return f.getInt(state);
    }

    /** Helper to replace the final {@code regexMapper} field with a mock. */
    private void injectMockMapper(DatePatternToRegexUtil util, CharSequenceToRegexMapper mockMapper) throws Exception {
        Field mapperField = DatePatternToRegexUtil.class.getDeclaredField(FIELD_REGEX_MAPPER);
        mapperField.setAccessible(true);

        // Remove the final modifier (required for Java 12+)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(mapperField, mapperField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);

        mapperField.set(util, mockMapper);
    }

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /* ---------------------------------------------------------------------- */
    /*  Tokenisation tests                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void tokenize_ShouldGroupConsecutiveIdenticalCharacters() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yyyy-MM-dd");
        List<CharSequenceState> tokens = invokeTokenize(util);

        // Expected groups: "yyyy", "-", "MM", "-", "dd"
        assertThat(tokens, hasSize(5));

        // Verify each token's character and occurrence count
        char[] expectedChars = {'y', '-', 'M', '-', 'd'};
        int[]   expectedCounts = {4, 1, 2, 1, 2};

        for (int i = 0; i < expectedChars.length; i++) {
            CharSequenceState state = tokens.get(i);
            assertThat(getStateChar(state), is(expectedChars[i]));
            assertThat(getStateCount(state), is(expectedCounts[i]));
        }
    }

    @Test
    public void tokenize_ShouldHandleSingleCharacterPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("a");
        List<CharSequenceState> tokens = invokeTokenize(util);
        assertThat(tokens, hasSize(1));
        CharSequenceState state = tokens.get(0);
        assertThat(getStateChar(state), is('a'));
        assertThat(getStateCount(state), is(1));
    }

    @Test
    public void tokenize_ShouldReturnEmptyListForEmptyPattern() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        List<CharSequenceState> tokens = invokeTokenize(util);
        assertThat(tokens, is(empty()));
    }

    @Test
    public void tokenize_ShouldCreateSeparateTokensWhenCharactersDiffer() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("abccba");
        List<CharSequenceState> tokens = invokeTokenize(util);

        // Expected groups: "a","b","c","c","b","a"
        assertThat(tokens, hasSize(6));

        char[] expectedChars = {'a','b','c','c','b','a'};
        int[]   expectedCounts = {1,1,1,1,1,1};

        for (int i = 0; i < tokens.size(); i++) {
            CharSequenceState s = tokens.get(i);
            assertThat(getStateChar(s), is(expectedChars[i]));
            assertThat(getStateCount(s), is(expectedCounts[i]));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case tests                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_ShouldThrowNPE_WhenPatternIsNull() {
        thrown.expect(NullPointerException.class);
        new DatePatternToRegexUtil(null);
    }

    @Test
    public void toRegex_ShouldReturnEmptyString_ForEmptyPattern() {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("");
        assertThat(util.toRegex(), is(""));
    }

    /* ---------------------------------------------------------------------- */
    /*  Regex construction tests (using a mocked mapper)                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toRegex_ShouldConcatenateMapperResults_InOrder() throws Exception {
        // Pattern with three distinct tokens: "yy-MM"
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("yy-MM");

        // Create a mock mapper
        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);

        // Stub: return a string that identifies the token (e.g., "Y{2}", "dash", "M{2}")
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenAnswer(invocation -> {
            CharSequenceState state = (CharSequenceState) invocation.getArgument(0);
            char c = getStateChar(state);
            int count = getStateCount(state);
            // Simple deterministic representation
            return "[" + c + ":" + count + "]";
        });

        // Inject the mock into the util instance
        injectMockMapper(util, mockMapper);

        // Invoke toRegex and verify the concatenated result
        String regex = util.toRegex();

        // Expected token order: "y" x2, "-" x1, "M" x2
        String expected = "[y:2][-:1][M:2]";
        assertThat(regex, is(expected));

        // Verify that the mapper was called exactly three times
        verify(mockMapper, times(3)).toRegex(any(CharSequenceState.class));
    }

    @Test
    public void toRegex_ShouldWorkWhenAllCharactersAreIdentical() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("aaaaa");

        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenReturn("A_GROUP");

        injectMockMapper(util, mockMapper);

        String regex = util.toRegex();
        assertThat(regex, is("A_GROUP"));

        // Only one token should have been processed
        verify(mockMapper, times(1)).toRegex(any(CharSequenceState.class));
    }

    @Test
    public void toRegex_ShouldHandlePatternWithNoSpecialCharacters() throws Exception {
        DatePatternToRegexUtil util = new DatePatternToRegexUtil("xyz");

        CharSequenceToRegexMapper mockMapper = mock(CharSequenceToRegexMapper.class);
        // Return the character itself surrounded by brackets
        when(mockMapper.toRegex(any(CharSequenceState.class))).thenAnswer(invocation -> {
            CharSequenceState state = (CharSequenceState) invocation.getArgument(0);
            return "[" + getStateChar(state) + "]";
        });

        injectMockMapper(util, mockMapper);

        String regex = util.toRegex();
        // Expected: three separate tokens -> "[x][y][z]"
        assertThat(regex, is("[x][y][z]"));
        verify(mockMapper, times(3)).toRegex(any(CharSequenceState.class));
    }
}

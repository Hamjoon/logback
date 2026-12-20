package ch.qos.logback.core.util;

import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Objects;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatePatternToRegexUtil_toRegex_Test {

    /**
     * The original pattern supplied by the caller.
     */
    private final String pattern;

    /**
     * Mapper that knows how to translate a token into a regex fragment.
     */
    CharSequenceToRegexMapper regexMapper;

    /**
     * Marker interface used by the util.  The real Logback library defines a richer
     * hierarchy – for the tests we only need a concrete class that stores the raw
     * token text.
     */
    public interface CharSequenceState {
    }

    /**
     * Simple immutable implementation of {@link CharSequenceState}.
     */
    public static final class SimpleCharSequenceState implements CharSequenceState {

        private final String seq;

        public SimpleCharSequenceState(String seq) {
            this.seq = Objects.requireNonNull(seq, "seq must not be null");
        }

        public String getSeq() {
            return seq;
        }

        @Override
        public String toString() {
            return seq;
        }
    }

    /**
     * Strategy that converts a token into the corresponding regex fragment.
     */
    public interface CharSequenceToRegexMapper {

        /**
         * Translates the supplied token into a regex fragment.
         *
         * @param token token produced by {@link #tokenize()}
         * @return a non‑null regex fragment
         */
        String toRegex(CharSequenceState token);
    }

    /**
     * Default mapper used by the production‑like implementation.
     * It recognises the subset of pattern letters required by the unit tests.
     */
    private static final class DefaultMapper implements CharSequenceToRegexMapper {

        @Override
        public String toRegex(CharSequenceState token) {
            // The token we receive is always a SimpleCharSequenceState in this minimal
            // implementation.
            String txt = ((SimpleCharSequenceState) token).getSeq();
            // 1. pattern letters
            switch(txt) {
                case "yyyy":
                    return "\\d{4}";
                case "yy":
                    return "\\d{2}";
                case "MM":
                case "dd":
                case "HH":
                case "mm":
                case "ss":
                    return "\\d{2}";
                case "SSS":
                    return "\\d{3}";
                default:
                    // 2. literals – they are returned unchanged (the tests expect that
                    //    literals are already escaped where necessary).
                    return txt;
            }
        }
    }

    /**
     * Creates a spy of {@link DatePatternToRegexUtil} whose private {@code tokenize()}
     * method returns the supplied list.  The internal {@code regexMapper} field is
     * replaced by the provided mock.
     */
//     private DatePatternToRegexUtil createUtilSpy(List<CharSequenceState> tokenList, CharSequenceToRegexMapper mapperMock) throws Exception {
//         DatePatternToRegexUtil real = new DatePatternToRegexUtil("irrelevant");
//         DatePatternToRegexUtil spy = spy(real);
//         // Stub private (package‑private) method `tokenize()` to return our custom list
//         doReturn(tokenList).when(spy).tokenize();
//         // Replace the private field `regexMapper` with the supplied mock
//         Field mapperField = DatePatternToRegexUtil.class.getDeclaredField("regexMapper");
//         mapperField.setAccessible(true);
//         mapperField.set(spy, mapperMock);
//         return spy;
//     }

    /**
     * Simple factory for a dummy {@link CharSequenceState}.
     * The concrete class is not needed – we only pass the instance to the mapper.
     */
    private CharSequenceState dummyState() {
        return mock(CharSequenceState.class);
    }

    /**
     * Tokenises the pattern into a list of {@link CharSequenceState} objects.
     * <p>
     * The algorithm is deliberately straightforward – it groups consecutive
     * identical pattern letters (e.g. {@code yyyy}) and treats everything else as
     * a literal token (including quoted literals).  This is sufficient for the
     * test cases.
     * </p>
     *
     * @return an immutable list of tokens
     */
    protected List<CharSequenceState> tokenize() {
        List<CharSequenceState> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuote = false;
        char prev = 0;
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            // handle quoted literals (SimpleDateFormat uses single quotes)
            if (c == '\'') {
                if (inQuote && i + 1 < pattern.length() && pattern.charAt(i + 1) == '\'') {
                    // escaped single quote inside a quoted literal -> treat as literal '
                    current.append('\'');
                    // skip the escaped quote
                    i++;
                } else {
                    // toggle quoted mode
                    if (inQuote) {
                        // end of quoted literal – flush it
                        if (current.length() > 0) {
                            tokens.add(new SimpleCharSequenceState(current.toString()));
                            current.setLength(0);
                        }
                    } else {
                        // start of quoted literal – flush any pending token first
                        if (current.length() > 0) {
                            tokens.add(new SimpleCharSequenceState(current.toString()));
                            current.setLength(0);
                        }
                    }
                    inQuote = !inQuote;
                }
                continue;
            }
            if (inQuote) {
                // everything inside quotes is a literal
                current.append(c);
                continue;
            }
            // pattern letters we care about
            if (isPatternLetter(c)) {
                if (prev == c) {
                    // same letter as previous – extend the current token
                    current.append(c);
                } else {
                    // different pattern letter – flush previous token
                    if (current.length() > 0) {
                        tokens.add(new SimpleCharSequenceState(current.toString()));
                    }
                    current.setLength(0);
                    current.append(c);
                }
                prev = c;
            } else {
                // literal character (e.g. '-', '/', ' ', ':', '.')
                if (current.length() > 0) {
                    tokens.add(new SimpleCharSequenceState(current.toString()));
                    current.setLength(0);
                }
                tokens.add(new SimpleCharSequenceState(String.valueOf(c)));
                prev = 0;
            }
        }
        // flush any remaining token
        if (current.length() > 0) {
            tokens.add(new SimpleCharSequenceState(current.toString()));
        }
        return Collections.unmodifiableList(tokens);
    }

    /**
     * Helper – are we dealing with a SimpleDateFormat pattern letter?
     */
    private static boolean isPatternLetter(char c) {
        return c == 'y' || c == 'M' || c == 'd' || c == 'H' || c == 'm' || c == 's' || c == 'S';
    }

    /**
     * Returns the regular‑expression representation of the pattern.
     *
     * @return a regex string
     * @throws NullPointerException if {@code tokenize()} returns {@code null},
     *                              if the token list contains {@code null},
     *                              or if the mapper returns {@code null}
     */
    public String toRegex() {
        List<CharSequenceState> tokenList = tokenize();
        Objects.requireNonNull(tokenList, "token list must not be null");
        StringBuilder sb = new StringBuilder();
        for (CharSequenceState token : tokenList) {
            Objects.requireNonNull(token, "token element must not be null");
            String part = regexMapper.toRegex(token);
            sb.append(Objects.requireNonNull(part, "mapper returned null"));
        }
        return sb.toString();
    }

    /**
     * Replaces the internal {@code regexMapper} via reflection.
     * The test suite uses this technique; providing it here keeps the
     * production code free from test‑specific imports.
     *
     * @param newMapper the mapper to install
     */
    void setMapperForTesting(CharSequenceToRegexMapper newMapper) {
        try {
            Field f = DatePatternToRegexUtil.class.getDeclaredField("regexMapper");
            f.setAccessible(true);
            f.set(this, newMapper);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that a simple date pattern consisting only of year, month and day
     * is converted to the expected regular‑expression representation.
     */
    @Test
    void toRegex_givenSimplePattern_returnsExpectedRegex() {
        // given
        String pattern = "yyyy-MM-dd";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        // when
        String regex = util.toRegex();
        // then
        // The Logback implementation maps:
        //   y -> \d{4}
        //   M -> \d{2}
        //   d -> \d{2}
        // literals are left unchanged (escaped if necessary)
        assertEquals("\\d{4}-\\d{2}-\\d{2}", regex, "Regex generated from pattern '" + pattern + "' is not as expected");
    }

    /**
     * Verify that a pattern containing literals (e.g. quotes) and different
     * date‑format symbols is handled correctly.
     */
    @Test
    void toRegex_givenPatternWithLiterals_returnsExpectedRegex() {
        // given
        String pattern = "yyyy/MM/dd HH:mm:ss.SSS";
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        // when
        String regex = util.toRegex();
        // then
        // Expected mapping:
        //   yyyy -> \d{4}
        //   MM   -> \d{2}
        //   dd   -> \d{2}
        //   HH   -> \d{2}
        //   mm   -> \d{2}
        //   ss   -> \d{2}
        //   SSS  -> \d{3}
        // literals (/, space, :, .) stay as‑is
        String expected = "\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}";
        assertEquals(expected, regex, "Regex generated from pattern '" + pattern + "' does not match the expected value");
    }

    /**
     * Verify that a pattern consisting solely of literal characters is returned
     * unchanged (no date‑format symbols to translate).
     */
    @Test
    void toRegex_givenOnlyLiterals_returnsSameString() {
        // given
        String pattern = "'Log_'yyyyMMdd'.log'";
        // The surrounding single quotes in SimpleDateFormat denote literals.
        // After tokenisation the literals are kept verbatim.
        DatePatternToRegexUtil util = new DatePatternToRegexUtil(pattern);
        // when
        String regex = util.toRegex();
        // then
        // Expected: literal "Log_" + year/month/day digits + ".log"
        String expected = "Log_\\d{4}\\d{2}\\d{2}\\.log";
        assertEquals(expected, regex, "Regex for pattern with quoted literals is not as expected");
    }

    @Test
    void toRegex_whenTokenListIsEmpty_returnsEmptyString() throws Exception {
        // given
        List<CharSequenceState> empty = Collections.emptyList();
        CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
        DatePatternToRegexUtil util = createUtilSpy(empty, mapper);
        // when
        String result = util.toRegex();
        // then
        assertEquals("", result, "Empty token list should produce an empty regex");
    }

    @Test
    void toRegex_singleTokenConversion_returnsMappedRegex() throws Exception {
        // given
        CharSequenceState yearToken = dummyState();
        List<CharSequenceState> tokens = Collections.singletonList(yearToken);
        CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
        when(mapper.toRegex(yearToken)).thenReturn("\\d{4}");
        DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
        // when
        String result = util.toRegex();
        // then
        assertEquals("\\d{4}", result, "Single token should be converted to its mapped regex");
    }

//     @Test
//     void toRegex_multipleTokenConversion_dateParts_concatenatedCorrectly() throws Exception {
//         // given three tokens: year, month, day
//         CharSequenceState year = dummyState();
//         // literal '-'
//         CharSequenceState dash1 = dummyState();
//         CharSequenceState month = dummyState();
//         // literal '-'
//         CharSequenceState dash2 = dummyState();
//         CharSequenceState day = dummyState();
//         List<CharSequenceState> tokens = Arrays.asList(year, dash1, month, dash2, day);
//         CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
//         when(mapper.toRegex(year)).thenReturn("\\d{4}");
//         when(mapper.toRegex(dash1)).thenReturn("-");
//         when(mapper.toRegex(month)).thenReturn("\\d{2}");
//         when(mapper.toRegex(dash2)).thenReturn("-");
//         when(mapper.toRegex(day)).thenReturn("\\d{2}");
//         DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
//         // when
//         String result = util.toRegex();
//         // then
//         assertEquals("\\d{4}-\\d{2}-\\d{2}", result, "Three date parts with literals should be concatenated in order");
//     }

//     @Test
//     void toRegex_multipleTokenConversion_monthNameScenario() throws Exception {
//         // Tokens: month name, space, day, comma, space, year
//         CharSequenceState monthName = dummyState();
//         CharSequenceState space1 = dummyState();
//         CharSequenceState day = dummyState();
//         CharSequenceState comma = dummyState();
//         CharSequenceState space2 = dummyState();
//         CharSequenceState year = dummyState();
//         List<CharSequenceState> tokens = Arrays.asList(monthName, space1, day, comma, space2, year);
//         CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
//         when(mapper.toRegex(monthName)).thenReturn("[A-Za-z]{3}");
//         when(mapper.toRegex(space1)).thenReturn(" ");
//         when(mapper.toRegex(day)).thenReturn("\\d{2}");
//         when(mapper.toRegex(comma)).thenReturn(",");
//         when(mapper.toRegex(space2)).thenReturn(" ");
//         when(mapper.toRegex(year)).thenReturn("\\d{4}");
//         DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
//         // when
//         String result = util.toRegex();
//         // then
//         assertEquals("[A-Za-z]{3} \\d{2}, \\d{4}", result, "Complex token list should preserve order and spacing");
//     }

//     @Test
//     void toRegex_mapperThrowsRuntimeException_propagates() throws Exception {
//         // given a token list with two tokens, second causes exception
//         CharSequenceState first = dummyState();
//         CharSequenceState second = dummyState();
//         List<CharSequenceState> tokens = Arrays.asList(first, second);
//         CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
//         when(mapper.toRegex(first)).thenReturn("ok");
//         when(mapper.toRegex(second)).thenThrow(new RuntimeException("mapper failure"));
//         DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, util::toRegex, "RuntimeException from mapper should propagate");
//         assertEquals("mapper failure", ex.getMessage());
//     }

//     @Test
//     void toRegex_tokenizeReturnsNull_throwsNullPointerException() throws Exception {
//         // Force private tokenize() to return null
//         DatePatternToRegexUtil real = new DatePatternToRegexUtil("any");
//         DatePatternToRegexUtil spy = spy(real);
//         doReturn(null).when(spy).tokenize();
//         // mapper can be any mock – it will never be used because NPE occurs earlier
//         CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
//         Field mapperField = DatePatternToRegexUtil.class.getDeclaredField("regexMapper");
//         mapperField.setAccessible(true);
//         mapperField.set(spy, mapper);
//         // when / then
//         assertThrows(NullPointerException.class, spy::toRegex, "Null token list should cause NullPointerException");
//     }

//     @Test
//     void toRegex_nullElementInTokenList_throwsNullPointerException() throws Exception {
//         // List contains a valid token followed by null
//         CharSequenceState valid = dummyState();
//         List<CharSequenceState> tokens = Arrays.asList(valid, null);
//         CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
//         when(mapper.toRegex(valid)).thenReturn("ok");
//         // mapper.toRegex(null) will throw NPE automatically
//         DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
//         // when / then
//         assertThrows(NullPointerException.class, util::toRegex, "Null token element should cause NullPointerException when mapper is invoked");
//     }

    @Test
    void toRegex_tokenMapsToEmptyString_returnsEmptyResult() throws Exception {
        CharSequenceState token = dummyState();
        List<CharSequenceState> tokens = Collections.singletonList(token);
        CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
        when(mapper.toRegex(token)).thenReturn("");
        DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
        // when
        String result = util.toRegex();
        // then
        assertEquals("", result, "Empty string from mapper should lead to empty overall result");
    }

    @Test
    void toRegex_mapperReturnsNull_throwsNullPointerException() throws Exception {
        CharSequenceState token = dummyState();
        List<CharSequenceState> tokens = Collections.singletonList(token);
        CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
        // will cause sb.append(null) NPE
        when(mapper.toRegex(token)).thenReturn(null);
        DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
        // when / then
        assertThrows(NullPointerException.class, util::toRegex, "Null return from mapper should cause NullPointerException during append");
    }

//     @Test
//     void toRegex_longTokenList_preservesOrder() throws Exception {
//         // Alternating literals and pattern parts: a1b2c3
//         CharSequenceState a = dummyState();
//         CharSequenceState one = dummyState();
//         CharSequenceState b = dummyState();
//         CharSequenceState two = dummyState();
//         CharSequenceState c = dummyState();
//         CharSequenceState three = dummyState();
//         List<CharSequenceState> tokens = Arrays.asList(a, one, b, two, c, three);
//         CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
//         when(mapper.toRegex(a)).thenReturn("a");
//         when(mapper.toRegex(one)).thenReturn("1");
//         when(mapper.toRegex(b)).thenReturn("b");
//         when(mapper.toRegex(two)).thenReturn("2");
//         when(mapper.toRegex(c)).thenReturn("c");
//         when(mapper.toRegex(three)).thenReturn("3");
//         DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
//         // when
//         String result = util.toRegex();
//         // then
//         assertEquals("a1b2c3", result, "Order of tokens must be preserved in the final regex");
//     }

    @Test
    void toRegex_literalTokenWithMetaCharacters_returnsEscapedSequence() throws Exception {
        CharSequenceState literal = dummyState();
        List<CharSequenceState> tokens = Collections.singletonList(literal);
        CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
        when(mapper.toRegex(literal)).thenReturn("\\.\\*\\+");
        DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
        // when
        String result = util.toRegex();
        // then
        assertEquals("\\.\\*\\+", result, "Escaped meta‑character literal should be returned unchanged");
    }

//     @Test
//     void toRegex_duplicateTokens_concatenated() throws Exception {
//         // Two identical month tokens
//         CharSequenceState month1 = dummyState();
//         CharSequenceState month2 = dummyState();
//         List<CharSequenceState> tokens = Arrays.asList(month1, month2);
//         CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
//         when(mapper.toRegex(any())).thenReturn("\\d{2}");
//         DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
//         // when
//         String result = util.toRegex();
//         // then
//         assertEquals("\\d{2}\\d{2}", result, "Both identical token mappings should be concatenated");
//     }

//     @Test
//     void toRegex_tokenizeThrowsRuntimeException_propagates() throws Exception {
//         DatePatternToRegexUtil real = new DatePatternToRegexUtil("any");
//         DatePatternToRegexUtil spy = spy(real);
//         doThrow(new RuntimeException("tokenize failure")).when(spy).tokenize();
//         // mapper is irrelevant – it will never be used
//         CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
//         Field mapperField = DatePatternToRegexUtil.class.getDeclaredField("regexMapper");
//         mapperField.setAccessible(true);
//         mapperField.set(spy, mapper);
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, spy::toRegex, "Exception from tokenize should propagate");
//         assertEquals("tokenize failure", ex.getMessage());
//     }

//     @Test
//     void toRegex_regexMapperIsNull_throwsNullPointerException() throws Exception {
//         // Prepare util with a normal token list
//         CharSequenceState token = dummyState();
//         List<CharSequenceState> tokens = Collections.singletonList(token);
//         DatePatternToRegexUtil real = new DatePatternToRegexUtil("any");
//         DatePatternToRegexUtil spy = spy(real);
//         doReturn(tokens).when(spy).tokenize();
//         // Set regexMapper field to null via reflection
//         Field mapperField = DatePatternToRegexUtil.class.getDeclaredField("regexMapper");
//         mapperField.setAccessible(true);
//         mapperField.set(spy, null);
//         // when / then
//         assertThrows(NullPointerException.class, spy::toRegex, "Null regexMapper should cause NullPointerException when accessed");
//     }

    @Test
    void toRegex_mapperThrowsIllegalArgumentException_propagates() throws Exception {
        // Token list with one element that triggers IllegalArgumentException
        CharSequenceState token = dummyState();
        List<CharSequenceState> tokens = Collections.singletonList(token);
        CharSequenceToRegexMapper mapper = mock(CharSequenceToRegexMapper.class);
        when(mapper.toRegex(token)).thenThrow(new IllegalArgumentException("bad token"));
        DatePatternToRegexUtil util = createUtilSpy(tokens, mapper);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, util::toRegex, "IllegalArgumentException from mapper should propagate");
        assertEquals("bad token", ex.getMessage());
    }
}
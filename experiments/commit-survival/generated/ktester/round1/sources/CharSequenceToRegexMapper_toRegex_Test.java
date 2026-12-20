package ch.qos.logback.core.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class CharSequenceToRegexMapper_toRegex_Test {

    private CharSequenceToRegexMapper mapper;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test has a default constructor
        mapper = new CharSequenceToRegexMapper();
    }

    private static void setOccurrences(CharSequenceState css, int occ) throws Exception {
        Field f = CharSequenceState.class.getDeclaredField("occurrences");
        f.setAccessible(true);
        f.setInt(css, occ);
    }

//     static Stream<Arguments> wildcardCases() {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         Assertions.assertEquals(expected, mapper.toRegex(css), description);
//     }

//     static Stream<Arguments> monthCases() {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         Assertions.assertEquals(expected, mapper.toRegex(css), description);
//     }

//     static Stream<Arguments> numericCases() {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         Assertions.assertEquals(expected, mapper.toRegex(css), description);
//     }

//     static Stream<Arguments> dayOfWeekCases() {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         Assertions.assertEquals(expected, mapper.toRegex(css), description);
//     }

//     static Stream<Arguments> amPmAndLiteralCases() {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         Assertions.assertEquals(expected, mapper.toRegex(css), description);
//     }

//     static Stream<Arguments> errorCases() {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         Throwable ex = Assertions.assertThrows(expectedException, () -> mapper.toRegex(css), description);
//         Assertions.assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Expected message to contain [" + expectedMessageFragment + "] but was [" + ex.getMessage() + "]");
//     }

//     static Stream<Arguments> defaultLiteralCases() {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         Assertions.assertEquals(expected, mapper.toRegex(css), description);
//     }

    public String toRegex(CharSequenceState css) {
        char c = css.c;
        int occ = css.occurrences;
        switch(c) {
            case 'G':
            case 'z':
                return ".*";
            case '\\':
                throw new IllegalStateException("Forward slashes are not allowed");
            case '\'':
                if (occ == 1) {
                    return "";
                }
                throw new IllegalStateException("Too many single quotes");
            case '.':
                return "\\.";
            case 'Z':
                return "(\\+|-)\\d{4}";
            case 'a':
                return "(AM|PM)";
            default:
        }
        if (c == 'M') {
            if (occ == 1) {
                return "\\d";
            }
            if (occ == 2) {
                return "\\d{2}";
            }
            if (occ == 3) {
                return "(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)";
            }
            return "(January|February|March|April|May|June|July|August|September|October|November|December)";
        }
        if (c == 'E') {
            if (occ == 3) {
                return "(Mon|Tue|Wed|Thu|Fri|Sat|Sun)";
            }
            return "(Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday)";
        }
        if (c == 'y' || c == 'd' || c == 'S' || c == 'w' || c == 'H' || c == 'm') {
            if (occ == 1) {
                return "\\d";
            }
            return "\\d{" + occ + "}";
        }
        if (occ == 1) {
            return String.valueOf(c);
        }
        return c + "{" + occ + "}";
    }

    @Test
    void toRegexReturnsWildcardForG() {
        CharSequenceState css = new CharSequenceState('G');
        String regex = mapper.toRegex(css);
        Assertions.assertEquals(".*", regex);
    }

    @Test
    void toRegexReturnsWildcardForZ() {
        CharSequenceState css = new CharSequenceState('z');
        String regex = mapper.toRegex(css);
        Assertions.assertEquals(".*", regex);
    }

    @Test
    void toRegexEscapesDot() {
        CharSequenceState css = new CharSequenceState('.');
        String regex = mapper.toRegex(css);
        Assertions.assertEquals("\\.", regex);
    }

    @Test
    void toRegexThrowsForBackslash() {
        CharSequenceState css = new CharSequenceState('\\');
        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> mapper.toRegex(css));
        Assertions.assertTrue(ex.getMessage().contains("Forward slashes are not allowed"));
    }

    @Test
    void toRegexSingleQuoteSingleOccurrenceReturnsEmptyString() {
        CharSequenceState css = new CharSequenceState('\'');
        String regex = mapper.toRegex(css);
        Assertions.assertEquals("", regex);
    }

    @Test
    void toRegexSingleQuoteMultipleOccurrencesThrows() {
        CharSequenceState css = new CharSequenceState('\'');
        // same package – field is package‑private
        css.occurrences = 2;
        IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> mapper.toRegex(css));
        Assertions.assertTrue(ex.getMessage().contains("Too many single quotes"));
    }

    @Test
    void toRegexDefaultCharSingleOccurrenceReturnsLiteral() {
        CharSequenceState css = new CharSequenceState('x');
        String regex = mapper.toRegex(css);
        Assertions.assertEquals("x", regex);
    }

    @Test
    void toRegexDefaultCharMultipleOccurrencesReturnsQuantifiedForm() throws Exception {
        CharSequenceState css = new CharSequenceState('x');
        setOccurrences(css, 4);
        String regex = mapper.toRegex(css);
        Assertions.assertEquals("x{4}", regex);
    }

    @Test
    void toRegexForTimezoneOffset() {
        CharSequenceState css = new CharSequenceState('Z');
        String regex = mapper.toRegex(css);
        Assertions.assertEquals("(\\+|-)\\d{4}", regex);
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("wildcardCases")
//     void wildcardCases(String description, char c, int occ, String expected) throws Exception {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         assertEquals(expected, mapper.toRegex(css), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("monthCases")
//     void monthCases(String description, char c, int occ, String expected) throws Exception {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         assertEquals(expected, mapper.toRegex(css), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("numericCases")
//     void numericCases(String description, char c, int occ, String expected) throws Exception {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         assertEquals(expected, mapper.toRegex(css), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("dayOfWeekCases")
//     void dayOfWeekCases(String description, char c, int occ, String expected) throws Exception {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         assertEquals(expected, mapper.toRegex(css), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("amPmAndLiteralCases")
//     void amPmAndLiteralCases(String description, char c, int occ, String expected) throws Exception {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         assertEquals(expected, mapper.toRegex(css), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("errorCases")
//     void errorCases(String description, char c, int occ, Class<? extends Throwable> expectedException, String expectedMessageFragment) throws Exception {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         Throwable ex = assertThrows(expectedException, () -> mapper.toRegex(css), description);
//         assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Expected message to contain [" + expectedMessageFragment + "] but was [" + ex.getMessage() + "]");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("defaultLiteralCases")
//     void defaultLiteralCases(String description, char c, int occ, String expected) throws Exception {
//         CharSequenceState css = new CharSequenceState(c);
//         setOccurrences(css, occ);
//         assertEquals(expected, mapper.toRegex(css), description);
//     }
}
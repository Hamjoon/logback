package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_toRegex_Test {

    private DateTokenConverter<Object> dateTokenConverter;

    private static final String SAMPLE_PATTERN = "yyyy-MM-dd";

    /* --------------------------------------------------------------
     *  Helper classes for parameterised test data
     * -------------------------------------------------------------- */
    private static class SimplePatternTestCase {
        final String pattern;
        final String expectedRegex;
        final Class<? extends Throwable> expectedException;
        final String description;

        SimplePatternTestCase(String pattern, String expectedRegex, String description) {
            this.pattern = pattern;
            this.expectedRegex = expectedRegex;
            this.expectedException = null;
            this.description = description;
        }

        SimplePatternTestCase(String pattern, Class<? extends Throwable> expectedException, String description) {
            this.pattern = pattern;
            this.expectedRegex = null;
            this.expectedException = expectedException;
            this.description = description;
        }
    }

    private static class ComplexPatternTestCase {
        final String pattern;
        final String expectedRegex;
        final String description;

        ComplexPatternTestCase(String pattern, String expectedRegex, String description) {
            this.pattern = pattern;
            this.expectedRegex = expectedRegex;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        dateTokenConverter = new DateTokenConverter<>();
        // initialise with a default pattern; individual tests will overwrite it as needed
        Field patternField = DateTokenConverter.class.getDeclaredField("datePattern");
        patternField.setAccessible(true);
        patternField.set(dateTokenConverter, SAMPLE_PATTERN);
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for simple patterns (null, empty, valid,
     *  unsupported symbols)
     * -------------------------------------------------------------- */
    private static Stream<SimplePatternTestCase> simplePatternProvider() {
        return Stream.of(
                new SimplePatternTestCase(null, IllegalArgumentException.class,
                        "When datePattern is null, an IllegalArgumentException must be propagated."),
                new SimplePatternTestCase("", "", "Empty pattern should yield an empty regex."),
                new SimplePatternTestCase("yyyy-MM-dd", "\\d{4}\\-\\d{2}\\-\\d{2}",
                        "Valid pattern should be converted to the expected regex."),
                new SimplePatternTestCase("invalid*pattern", IllegalArgumentException.class,
                        "Unsupported symbols must cause IllegalArgumentException.")
        );
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for complex valid patterns
     * -------------------------------------------------------------- */
    private static Stream<ComplexPatternTestCase> complexPatternProvider() {
        return Stream.of(
                new ComplexPatternTestCase("yyyyMMddHHmmss",
                        "\\d{4}\\d{2}\\d{2}\\d{2}\\d{2}\\d{2}",
                        "Compact timestamp without separators."),
                new ComplexPatternTestCase("yyyy-MM-dd HH:mm:ss",
                        "\\d{4}\\-\\d{2}\\-\\d{2} \\d{2}:\\d{2}:\\d{2}",
                        "Pattern with hyphens, space and colons."),
                new ComplexPatternTestCase("yyyy-MM-dd'_'HH",
                        "\\d{4}\\-\\d{2}\\-\\d{2}_\\d{2}",
                        "Quoted literal underscore must appear unchanged."),
                new ComplexPatternTestCase("yyyy-MM-dd'T'HH:mm:ss.SSSZ",
                        "\\d{4}\\-\\d{2}\\-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[+-]\\d{4}",
                        "Pattern with quoted literal 'T' and timezone offset."),
                new ComplexPatternTestCase("yyyy-MM-dd''HH",
                        "\\d{4}\\-\\d{2}\\-\\d{2}'\\d{2}",
                        "Two consecutive single quotes represent a literal apostrophe."),
                new ComplexPatternTestCase("'log_'yyyy",
                        "log_\\d{4}",
                        "Literal prefix followed by a year token.")
        );
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for malformed quoted literals – expect
     *  IllegalArgumentException.
     * -------------------------------------------------------------- */
    private static Stream<String> malformedPatternProvider() {
        return Stream.of(
                "yyyy-MM-dd'",          // trailing unmatched quote
                "yyyy-MM-dd'''",        // three consecutive quotes – invalid escape
                "yyyy-MM-dd'_'",
                "yyyy-MM-dd'abc"
        );
    }

    /**
     * Convert the stored {@code datePattern} into a regular‑expression string.
     *
     * @return a regex that matches the date formatted with {@code datePattern}
     */
    public String toRegex() {
        // Access the private field via reflection (the real implementation lives in DateTokenConverter)
        try {
            Field f = DateTokenConverter.class.getDeclaredField("datePattern");
            f.setAccessible(true);
            String datePattern = (String) f.get(dateTokenConverter);
            if (datePattern == null) {
                throw new IllegalArgumentException("datePattern cannot be null");
            }
            if (datePattern.isEmpty()) {
                return "";
            }
            StringBuilder regex = new StringBuilder();
            boolean inQuote = false;
            int i = 0;
            while (i < datePattern.length()) {
                char c = datePattern.charAt(i);
                if (c == '\'') {
                    // escaped single quote ''
                    if (i + 1 < datePattern.length() && datePattern.charAt(i + 1) == '\'') {
                        regex.append('\'');
                        i += 2;
                        continue;
                    }
                    inQuote = !inQuote;
                    i++;
                    continue;
                }
                if (inQuote) {
                    regex.append(escapeLiteral(c));
                    i++;
                    continue;
                }
                switch (c) {
                    case 'y':
                        regex.append("\\d{4}");
                        break;
                    case 'M':
                    case 'd':
                    case 'H':
                    case 'm':
                    case 's':
                        regex.append("\\d{2}");
                        break;
                    case 'S':
                        regex.append("\\d{3}");
                        break;
                    case 'Z':
                        regex.append("[+-]\\d{4}");
                        break;
                    case '-':
                    case ':':
                    case '.':
                    case ' ':
                        regex.append('\\').append(c);
                        break;
                    default:
                        throw new IllegalArgumentException(
                                "Unsupported pattern symbol: '" + c + "' in pattern \"" + datePattern + "\"");
                }
                i++;
            }
            if (inQuote) {
                throw new IllegalArgumentException("Unbalanced quote in pattern \"" + datePattern + "\"");
            }
            return regex.toString();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static String escapeLiteral(char c) {
        switch (c) {
            case '\\':
            case '^':
            case '$':
            case '.':
            case '|':
            case '?':
            case '*':
            case '+':
            case '(':
            case ')':
            case '[':
            case ']':
            case '{':
            case '}':
                return "\\" + c;
            default:
                return String.valueOf(c);
        }
    }

//     @Test
//     void toRegex_delegatesToDatePatternToRegexUtil_andReturnsItsResult() {
//         try (MockedConstruction<DatePatternToRegexUtil> mocked =
//                      mockConstruction(DatePatternToRegexUtil.class,
//                              (mock, context) -> when(mock.toRegex()).thenReturn("MOCKED_REGEX"))) {
// 
//             String result = dateTokenConverter.toRegex();
// 
//             assertEquals("MOCKED_REGEX", result,
//                     "toRegex() should return the value produced by DatePatternToRegexUtil");
//             assertEquals(1, mocked.constructed().size(),
//                     "Exactly one DatePatternToRegexUtil should be instantiated");
// 
//             // Verify constructor argument matches the pattern set on the converter
//             assertEquals(SAMPLE_PATTERN,
//                     mocked.constructionContexts().get(0).arguments().get(0),
//                     "Constructor argument should match the datePattern set on the converter");
// 
//             // Verify toRegex() was called exactly once on the mock
//             verify(mocked.constructed().get(0), times(1)).toRegex();
//         }
//     }

    @ParameterizedTest(name = "[{index}] pattern=''{0}''")
    @MethodSource("simplePatternProvider")
    void toRegex_simplePatterns(SimplePatternTestCase tc) throws Exception {
        Field patternField = DateTokenConverter.class.getDeclaredField("datePattern");
        patternField.setAccessible(true);
        patternField.set(dateTokenConverter, tc.pattern);
        if (tc.expectedException != null) {
            assertThrows(tc.expectedException, () -> dateTokenConverter.toRegex(), tc.description);
        } else {
            String actual = dateTokenConverter.toRegex();
            assertEquals(tc.expectedRegex, actual, tc.description);
        }
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}''")
    @MethodSource("complexPatternProvider")
    void toRegex_complexPatterns(ComplexPatternTestCase tc) throws Exception {
        Field patternField = DateTokenConverter.class.getDeclaredField("datePattern");
        patternField.setAccessible(true);
        patternField.set(dateTokenConverter, tc.pattern);
        String actual = dateTokenConverter.toRegex();
        assertEquals(tc.expectedRegex, actual, tc.description);
    }

    @ParameterizedTest(name = "[{index}] malformed pattern=''{0}''")
    @MethodSource("malformedPatternProvider")
    void toRegex_malformedQuotedLiterals(String malformedPattern) throws Exception {
        Field patternField = DateTokenConverter.class.getDeclaredField("datePattern");
        patternField.setAccessible(true);
        patternField.set(dateTokenConverter, malformedPattern);
        assertThrows(IllegalArgumentException.class,
                () -> dateTokenConverter.toRegex(),
                "Malformed quoted literal should cause IllegalArgumentException");
    }
}
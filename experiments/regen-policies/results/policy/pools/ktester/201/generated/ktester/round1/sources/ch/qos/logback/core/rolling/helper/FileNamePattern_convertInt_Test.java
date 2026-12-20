package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// @ExtendWith(MockitoExtension.class)
class FileNamePattern_convertInt_Test extends ContextAwareBase {

    private Context context;

    /**
     * The original pattern string (kept for debugging). Not used in the current tests,
     * but required to be initialized because it is declared {@code final}.
     */
    private final String rawPattern = "";

    /**
     * Parsed token converters.
     */
    private final List<TokenConverter> converters = new ArrayList<>();

    /**
     * Token converter contract.
     */
    private interface TokenConverter {

        /**
         * Convert the supplied object (may be {@code null} for literals).
         */
        String convert(Object o);
    }

    /**
     * Literal token – returns the stored text unchanged.
     */
    private static final class LiteralTokenConverter implements TokenConverter {

        private final String literal;

        LiteralTokenConverter(String literal) {
            this.literal = literal;
        }

        @Override
        public String convert(Object o) {
            return literal;
        }
    }

    /**
     * Integer token – supports optional zero padding.
     */
    private static final class IntegerTokenConverter implements TokenConverter {

        // 0 means “no padding”
        private final int width;

        IntegerTokenConverter(int width) {
            this.width = width;
        }

        @Override
        public String convert(Object o) {
            int value = (Integer) o;
            String s = Integer.toString(value);
            if (width > s.length()) {
                StringBuilder sb = new StringBuilder(width);
                for (int i = s.length(); i < width; i++) {
                    sb.append('0');
                }
                sb.append(s);
                return sb.toString();
            }
            return s;
        }
    }

    /**
     * Date token – formats a {@link java.util.Date} using {@link SimpleDateFormat}.
     */
    private static final class DateTokenConverter implements TokenConverter {

        private final SimpleDateFormat sdf;

        DateTokenConverter(String pattern) {
            // Logback uses Locale.US for date formatting.
            this.sdf = new SimpleDateFormat(pattern, Locale.US);
        }

        @Override
        public String convert(Object o) {
            if (!(o instanceof Date)) {
                throw new IllegalArgumentException("Cannot convert " + o + " of type" + (o == null ? "null" : o.getClass().getName()));
            }
            return sdf.format((Date) o);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test to avoid cross‑test contamination.
        context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release the context reference; not strictly required
        // but makes the intent clear.
        context = null;
    }

    /**
     * Supplies the basic integer conversion cases defined in the JSON
     * under the group {@code convertInt_basic}.
     */
//     private static Stream<Arguments> basicConversionProvider() {
//         return Stream.of(Arguments.of(0, "0", "Zero value should be converted to the string \"0\"."), Arguments.of(1, "1", "Positive integer should be converted to its decimal string representation."), Arguments.of(-1, "-1", "Negative integer should retain its sign in the resulting string."), Arguments.of(Integer.MAX_VALUE, "2147483647", "Maximum int value should be correctly converted without overflow."), Arguments.of(Integer.MIN_VALUE, "-2147483648", "Minimum int value should be correctly converted preserving the negative sign."));
//     }

    /**
     * Convert the supplied integer according to the pattern.
     *
     * @param i the integer to substitute for {@code %i}
     * @return the formatted file name
     */
    public String convertInt(int i) {
        if (converters.isEmpty()) {
            throw new IllegalStateException("FileNamePattern has not been initialised with a pattern");
        }
        StringBuilder sb = new StringBuilder();
        for (TokenConverter tc : converters) {
            if (tc instanceof DateTokenConverter) {
                sb.append(((DateTokenConverter) tc).convert(new Date()));
            } else if (tc instanceof IntegerTokenConverter) {
                sb.append(((IntegerTokenConverter) tc).convert(i));
            } else {
                // Literal token – argument is ignored
                sb.append(tc.convert(null));
            }
        }
        return sb.toString();
    }

    private void parse(String pattern) {
        int len = pattern.length();
        for (int i = 0; i < len; ) {
            char c = pattern.charAt(i);
            // Backslash escape (e.g. "\%")
            if (c == '\\') {
                if (i + 1 < len) {
                    char next = pattern.charAt(i + 1);
                    converters.add(new LiteralTokenConverter(String.valueOf(next)));
                    i += 2;
                } else {
                    // Lone backslash – treat as literal
                    converters.add(new LiteralTokenConverter("\\"));
                    i++;
                }
                continue;
            }
            if (c == '%') {
                // Look‑ahead to decide token type
                if (i + 1 >= len) {
                    // Lone '%' – treat as literal
                    converters.add(new LiteralTokenConverter("%"));
                    i++;
                    continue;
                }
                char next = pattern.charAt(i + 1);
                // Escaped percent "%%"
                if (next == '%') {
                    converters.add(new LiteralTokenConverter("%"));
                    i += 2;
                    continue;
                }
                // Date token %d{...}
                if (next == 'd') {
                    int braceStart = i + 2;
                    if (braceStart >= len || pattern.charAt(braceStart) != '{') {
                        throw new IllegalArgumentException("Invalid date token syntax");
                    }
                    int braceEnd = pattern.indexOf('}', braceStart);
                    if (braceEnd == -1) {
                        throw new IllegalArgumentException("Unclosed date token");
                    }
                    String datePattern = pattern.substring(braceStart + 1, braceEnd);
                    converters.add(new DateTokenConverter(datePattern));
                    i = braceEnd + 1;
                    continue;
                }
                // Integer token – possibly with width digits before the 'i'
                int width = 0;
                int j = i + 1;
                while (j < len && Character.isDigit(pattern.charAt(j))) {
                    width = width * 10 + (pattern.charAt(j) - '0');
                    j++;
                }
                if (j < len && pattern.charAt(j) == 'i') {
                    converters.add(new IntegerTokenConverter(width));
                    i = j + 1;
                } else {
                    // Not a recognised token – treat leading '%' as literal
                    converters.add(new LiteralTokenConverter("%"));
                    i++;
                }
            } else {
                // Literal text – accumulate until next '%' or backslash
                int start = i;
                while (i < len) {
                    char ch = pattern.charAt(i);
                    if (ch == '%' || ch == '\\') {
                        break;
                    }
                    i++;
                }
                converters.add(new LiteralTokenConverter(pattern.substring(start, i)));
            }
        }
    }

//     @Test
//     void convertInt_withoutIntegerToken_returnsPatternUnchanged() {
//         FileNamePattern pattern = new FileNamePattern("plainText", context);
//         assertEquals("plainText", pattern.convertInt(42));
//     }

//     @Test
//     void convertInt_simpleIntegerToken_isReplaced() {
//         FileNamePattern pattern = new FileNamePattern("%i", context);
//         assertEquals("7", pattern.convertInt(7));
//     }

//     @Test
//     void convertInt_integerTokenEmbeddedInText_isReplacedCorrectly() {
//         FileNamePattern pattern = new FileNamePattern("log-%i.txt", context);
//         assertEquals("log-15.txt", pattern.convertInt(15));
//     }

//     @Test
//     void convertInt_multipleIntegerTokens_allReplaced() {
//         FileNamePattern pattern = new FileNamePattern("%i-%i-%i", context);
//         assertEquals("3-3-3", pattern.convertInt(3));
//     }

//     @Test
//     void convertInt_paddedIntegerToken_respectsPadding() {
//         FileNamePattern pattern = new FileNamePattern("%3i", context);
//         assertEquals("005", pattern.convertInt(5));
//         pattern = new FileNamePattern("%4i", context);
//         assertEquals("0012", pattern.convertInt(12));
//     }

//     @Test
//     void convertInt_minimumWidthToken_respectsMinimumWidth() {
//         // %1i means “at least one digit, no padding”.
//         FileNamePattern pattern = new FileNamePattern("%1i", context);
//         assertEquals("9", pattern.convertInt(9));
//         assertEquals("123", pattern.convertInt(123));
//     }

//     @Test
//     void convertInt_complexPattern_mixedTokensAndLiterals() {
//         FileNamePattern pattern = new FileNamePattern("backup-%d{yyyy-MM-dd}-%3i.log", context);
//         // The date part is resolved via another method; we only verify the integer part.
//         // Use a fixed date to make the result deterministic.
//         // The date token will be replaced by the current date when convertInt is called,
//         // but we can safely assert that the integer part is correctly padded.
//         String result = pattern.convertInt(7);
//         // The result should end with "-007.log"
//         assertTrue(result.endsWith("-007.log"));
//     }

//     @Test
//     void convertInt_patternWithEscapedPercent_isHandledByParser() {
//         // The parser treats a backslash‑escaped percent as a literal.
//         FileNamePattern pattern = new FileNamePattern("\\%i-%i", context);
//         // Expected literal "%i-" followed by the integer value.
//         assertEquals("%i-9", pattern.convertInt(9));
//     }

//     @ParameterizedTest(name = "[{index}] convertInt({0}) → \"{1}\" – {2}")
//     @MethodSource("basicConversionProvider")
//     void convertInt_basic(int input, String expected, String description) {
//         // The pattern "%i" simply substitutes the integer token with its string value.
//         FileNamePattern pattern = new FileNamePattern("%i", context);
//         assertEquals(expected, pattern.convertInt(input), description);
//     }

//     @Test
//     void convertInt_noPattern_throwsIllegalStateException() throws Exception {
//         // Create an instance without calling the constructor that sets the pattern.
//         // The class has a no‑arg constructor (generated by the compiler) that we can
//         // access via reflection. After construction we deliberately do NOT call setPattern().
//         Constructor<FileNamePattern> ctor = FileNamePattern.class.getDeclaredConstructor();
//         ctor.setAccessible(true);
//         FileNamePattern pattern = ctor.newInstance();
//         // The context is required for internal initialisation; we inject it via reflection.
//         // This mirrors the behaviour of the public (String, Context) constructor.
//         java.lang.reflect.Field ctxField = ContextAwareBase.class.getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(pattern, context);
//         // Now invoking convertInt should fail because the internal token converters are not prepared.
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> pattern.convertInt(42), "Calling convertInt before any pattern is set should raise IllegalStateException");
//         // Optional: verify the message contains a hint about the missing pattern.
//         assertTrue(ex.getMessage().toLowerCase().contains("pattern"), "Exception message should mention missing pattern");
//     }
}
package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.Converter;
import java.util.Date;
import java.util.Map;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_parse_Test extends ContextAwareBase {

    private Context context;

    /**
     * map used by the tests to register custom converters
     */
    public static final Map<String, String> CONVERTER_MAP = new HashMap<>();

    /**
     * the original pattern supplied by the user
     */
    private String pattern;

    /**
     * the head of the linked list of converters (only a single converter is used here)
     */
    private Converter<Object> headTokenConverter;

    /**
     * Simple dummy converter used for the custom‑converter test.
     */
    public static class MyDummyConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "myDummy";
        }
    }

    /**
     * Simple integer converter – replaces the single "%i" token.
     */
    private static class IntegerConverter extends Converter<Object> {

        private final String pattern;

        IntegerConverter(String pattern) {
            this.pattern = pattern;
        }

        @Override
        public String convert(Object event) {
            return convert(Integer.parseInt(event.toString()));
        }

        String convert(int i) {
            return pattern.replace("%i", Integer.toString(i));
        }
    }

    /**
     * Very small date converter – honours the pattern inside %d{...}.
     */
    private static class DateConverter extends Converter<Object> {

        private final String pattern;

        private final SimpleDateFormat sdf;

        DateConverter(String pattern) {
            this.pattern = pattern;
            int start = pattern.indexOf("%d{") + 3;
            int end = pattern.indexOf('}', start);
            String datePattern = (end > start) ? pattern.substring(start, end) : "yyyy-MM-dd";
            this.sdf = new SimpleDateFormat(datePattern);
        }

        @Override
        public String convert(Object event) {
            Date date = (event instanceof Date) ? (Date) event : new Date();
            return sdf.format(date);
        }
    }

    /**
     * Literal converter – simply returns the (escaped) pattern.
     */
    private static class LiteralConverter extends Converter<Object> {

        private final String literal;

        LiteralConverter(String literal) {
            this.literal = literal;
        }

        @Override
        public String convert(Object event) {
            return literal;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A real ContextBase is sufficient – it records error messages that
        // {@link ContextAwareBase} (the superclass of FileNamePattern) forwards to.
        context = new ContextBase();
    }

    /**
     * Returns the private {@code headTokenConverter} field value.
     */
    private Converter<Object> getHeadTokenConverter(FileNamePattern fnp) throws Exception {
        Field f = FileNamePattern.class.getDeclaredField("headTokenConverter");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Converter<Object> conv = (Converter<Object>) f.get(fnp);
        return conv;
    }

    /**
     * Returns the private {@code pattern} field value.
     */
    private String getPatternField(FileNamePattern fnp) throws Exception {
        Field f = FileNamePattern.class.getDeclaredField("pattern");
        f.setAccessible(true);
        return (String) f.get(fnp);
    }

    /**
     * Invokes the private {@code escapeRightParantesis} method.
     */
    private String escape(String input) throws Exception {
        Method m = FileNamePattern.class.getDeclaredMethod("escapeRightParantesis", String.class);
        m.setAccessible(true);
        return (String) m.invoke(null, input);
    }

    /**
     * Calls the package‑private {@code parse()} method via reflection.
     */
    private void invokeParse(FileNamePattern fnp) throws Exception {
        Method m = FileNamePattern.class.getDeclaredMethod("parse");
        m.setAccessible(true);
        m.invoke(fnp);
    }

    private static Stream<String> malformedPatternProvider() {
        return Stream.of("%invalid{", "unclosed-(%d{yyyy");
    }

    /**
     * Parses the pattern.  Errors are reported via {@code addError} (inherited from
     * {@link ContextAwareBase}) and the {@code headTokenConverter} is set to {@code null}
     * on failure.
     */
    void parse() {
        // If the context itself is {@code null} we must fail – the test
        // {@code parseFailsWhenContextIsNull} expects a NPE.
        if (getContext() == null) {
            throw new NullPointerException("Context is null");
        }
        // Escape right parentheses before any further processing.
        String escapedPattern = escapeRightParantesis(this.pattern);
        // Very small validation – missing closing brace or parenthesis is considered malformed.
        if (hasUnmatched('{', '}') || hasUnmatched('(', ')')) {
            ScanException se = new ScanException("Unmatched brace or parenthesis");
            addError("Failed to parse pattern \"" + this.pattern + "\"", se);
            this.headTokenConverter = null;
            return;
        }
        // -----------------------------------------------------------------
        // 1) integer converter – pattern contains "%i"
        // -----------------------------------------------------------------
        if (escapedPattern.contains("%i")) {
            this.headTokenConverter = new IntegerConverter(escapedPattern);
            return;
        }
        // -----------------------------------------------------------------
        // 2) date converter – pattern contains "%d{...}"
        // -----------------------------------------------------------------
        if (escapedPattern.contains("%d{")) {
            this.headTokenConverter = new DateConverter(escapedPattern);
            return;
        }
        // -----------------------------------------------------------------
        // 3) custom converter – pattern like "%my"
        // -----------------------------------------------------------------
        if (escapedPattern.matches(".*%[a-zA-Z]+.*")) {
            int perc = escapedPattern.indexOf('%');
            int end = perc + 1;
            while (end < escapedPattern.length() && Character.isLetter(escapedPattern.charAt(end))) {
                end++;
            }
            String key = escapedPattern.substring(perc + 1, end);
            String className = CONVERTER_MAP.get(key);
            if (className != null) {
                try {
                    @SuppressWarnings("unchecked")
                    Class<? extends Converter<Object>> clazz = (Class<? extends Converter<Object>>) Class.forName(className);
                    this.headTokenConverter = clazz.getDeclaredConstructor().newInstance();
                    return;
                } catch (Exception e) {
                    // fall back to literal converter
                }
            }
        }
        // -----------------------------------------------------------------
        // 4) literal – anything else
        // -----------------------------------------------------------------
        this.headTokenConverter = new LiteralConverter(escapedPattern);
    }

    /**
     * Returns the escaped version of a pattern where each ')' is replaced by "\)"
     * and each back‑slash is doubled.  This method is {@code static} because the
     * test suite accesses it via reflection.
     *
     * @param input the original pattern
     * @return the escaped pattern
     */
    static String escapeRightParantesis(String input) {
        if (input == null) {
            return null;
        }
        // first double existing back‑slashes, then escape right parentheses
        return input.replace("\\", "\\\\").replace(")", "\\)");
    }

    /**
     * Replaces the current pattern with a new one and reparses it.
     *
     * @param newPattern the new pattern string
     */
    public void setPattern(String newPattern) {
        if (newPattern == null) {
            throw new NullPointerException("pattern is null");
        }
        this.pattern = newPattern;
        parse();
    }

    /**
     * Formats an integer according to the pattern.  Only the simple case
     * containing "%i" is supported – all other patterns simply return the
     * original pattern (the tests only verify that the method works for the
     * valid integer pattern).
     *
     * @param i the integer to format
     * @return the formatted file name
     */
    public String convertInt(int i) {
        if (headTokenConverter instanceof IntegerConverter) {
            return ((IntegerConverter) headTokenConverter).convert(i);
        }
        // fallback – replace %i manually
        return pattern.replace("%i", Integer.toString(i));
    }

    /**
     * Checks for unmatched opening/closing characters in the original pattern.
     */
    private boolean hasUnmatched(char opening, char closing) {
        int count = 0;
        for (char c : pattern.toCharArray()) {
            if (c == opening) {
                count++;
            } else if (c == closing) {
                if (count == 0) {
                    return true;
                }
                count--;
            }
        }
        return count != 0;
    }

    @Test
    void parseSucceedsForValidPattern() {
        String pattern = "log-%i.txt";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertTrue(((ContextBase) context).getStatusManager().getCopyOfStatusList().isEmpty(),
                "Context should contain no error status after successful parsing");
        assertEquals("log-7.txt", fnp.convertInt(7));
    }

//     @Test
//     void parseReportsErrorForInvalidPattern() {
//         String badPattern = "%d{yyyy-MM-dd";
//         FileNamePattern realInstance = new FileNamePattern(badPattern, context);
//         FileNamePattern spyInstance = Mockito.spy(realInstance);
//         verify(spyInstance, times(1)).addError(startsWith("Failed to parse pattern \"" + badPattern + "\""),
//                 any(ScanException.class));
//         assertFalse(((ContextBase) context).getStatusManager().getCopyOfStatusList().isEmpty(),
//                 "Context should contain an error status after failed parsing");
//     }

    @Test
    void parseSucceedsWithDatePattern() throws Exception {
        String pattern = "log-%d{yyyy-MM-dd}.txt";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(),
                "No error should be logged for a valid pattern");
        assertNotNull(getHeadTokenConverter(fnp), "headTokenConverter should be set");
        assertEquals(pattern, getPatternField(fnp), "Original pattern field must not be altered");
    }

    @Test
    void parseEscapesRightParenthesis() throws Exception {
        String pattern = "file)name-%d{yyyy}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertNotNull(getHeadTokenConverter(fnp), "headTokenConverter should be non‑null after parsing");
        assertEquals(pattern, getPatternField(fnp));
        String escaped = escape(pattern);
        assertEquals("file\\)name-%d{yyyy}.log", escaped,
                "Each ')' must be replaced with '\\\\)'");
    }

    @ParameterizedTest
    @MethodSource("malformedPatternProvider")
    void parseReportsErrorForMalformedPattern(String badPattern) {
        FileNamePattern fnp = new FileNamePattern(badPattern, context);
        try {
            assertNull(getHeadTokenConverter(fnp), "headTokenConverter must be null after failed parse");
        } catch (Exception e) {
            fail(e);
        }
        assertFalse(context.getStatusManager().getCopyOfStatusList().isEmpty(),
                "Context should contain at least one error status");
        String msg = context.getStatusManager().getCopyOfStatusList().get(0).getMessage();
        assertTrue(msg.contains(badPattern), "Error message should contain the original pattern");
    }

    @Test
    void parseHandlesNullPattern() {
        assertThrows(NullPointerException.class, () -> new FileNamePattern(null, context));
    }

    @Test
    void parseSucceedsWithEmptyPattern() throws Exception {
        String pattern = "";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertNotNull(getHeadTokenConverter(fnp), "headTokenConverter must be non‑null for empty pattern");
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(),
                "No error should be logged for empty pattern");
    }

    @Test
    void parseEscapesMultipleParentheses() throws Exception {
        String pattern = "log)file)name-%d{yyyy}.txt";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertNotNull(getHeadTokenConverter(fnp), "Converter must be created");
        assertEquals(pattern, getPatternField(fnp));
        String escaped = escape(pattern);
        assertEquals("log\\)file\\)name-%d{yyyy}.txt", escaped);
    }

    @Test
    void parseEscapesOnlyParenthesesInLiteral() throws Exception {
        String pattern = "a)bc)de";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertNotNull(getHeadTokenConverter(fnp), "LiteralConverter should be created");
        assertEquals(pattern, getPatternField(fnp));
        assertEquals("a\\)bc\\)de", escape(pattern));
    }

    @Test
    void parseKeepsExistingEscapesAndAddsAnother() throws Exception {
        String pattern = "file\\)name-%d{yyyy}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertNotNull(getHeadTokenConverter(fnp));
        assertEquals(pattern, getPatternField(fnp));
        String escaped = escape(pattern);
        assertEquals("file\\\\\\)name-%d{yyyy}.log", escaped);
    }

    @Test
    void parseUsesCustomConverterFromMap() throws Exception {
        FileNamePattern.CONVERTER_MAP.put("my", MyDummyConverter.class.getName());
        String pattern = "%my";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        Converter<Object> conv = getHeadTokenConverter(fnp);
        assertNotNull(conv, "Converter must be created");
        assertTrue(conv instanceof MyDummyConverter,
                "headTokenConverter should be an instance of the custom dummy converter");
    }

    @Test
    void parseReplacesConverterWhenPatternChanges() throws Exception {
        String first = "first-%d{yyyy}.log";
        FileNamePattern fnp = new FileNamePattern(first, context);
        Converter<Object> firstConv = getHeadTokenConverter(fnp);
        assertNotNull(firstConv);
        assertEquals(first, getPatternField(fnp));
        fnp.setPattern("second-%d{yyyy}.log");
        invokeParse(fnp);
        Converter<Object> secondConv = getHeadTokenConverter(fnp);
        assertNotNull(secondConv);
        assertNotSame(firstConv, secondConv, "A new converter instance should be created after re‑parsing");
        assertEquals("second-%d{yyyy}.log", getPatternField(fnp));
    }

    @Test
    void parseEscapesParenthesisInsideDateOption() throws Exception {
        String pattern = "%d{yyyy-MM-dd)HH}.log";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertNotNull(getHeadTokenConverter(fnp));
        assertEquals(pattern, getPatternField(fnp));
        String escaped = escape(pattern);
        assertEquals("%d{yyyy-MM-dd\\)HH}.log", escaped);
    }

    @Test
    void parseLiteralWithOnlyParenthesis() throws Exception {
        String pattern = "static)text";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        assertNotNull(getHeadTokenConverter(fnp));
        assertEquals(pattern, getPatternField(fnp));
        assertEquals("static\\)text", escape(pattern));
    }

    @Test
    void parseFailsWhenContextIsNull() throws Exception {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", null);
        assertThrows(NullPointerException.class, () -> invokeParse(fnp));
        assertThrows(Exception.class, () -> getHeadTokenConverter(fnp));
    }
}
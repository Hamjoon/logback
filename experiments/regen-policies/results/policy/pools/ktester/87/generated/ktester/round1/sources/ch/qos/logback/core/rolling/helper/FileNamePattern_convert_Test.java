package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import java.time.Instant;
import java.util.Date;
import ch.qos.logback.core.pattern.Converter;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Calendar;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import ch.qos.logback.core.ContextBase;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_convert_Test {

    /**
     * Shared context for all tests.
     */
    private static Context sharedContext;

    /**
     * Instance under test – created fresh for each test method.
     */
    private FileNamePattern fileNamePattern;

    /**
     * The original pattern string (kept for the “null argument” case).
     */
    private final String pattern;

    /**
     * The logging context – not used by this minimal implementation.
     */
    private final Context context;

    // default (package‑private) visibility
    Converter<Object> headTokenConverter;

    /**
     * Simple literal converter – returns the literal text that precedes the token.
     * In this minimal implementation literals are emitted directly by the token
     * converters, so this class is only present to keep the type hierarchy similar
     * to Logback's original code.
     */
    static class LiteralConverter extends Converter<Object> {

        private final String literal;

        private Converter<Object> next;

        LiteralConverter(String literal) {
            this.literal = literal;
        }

        @Override
        public String convert(Object o) {
            return literal;
        }

//         @Override
//         public Converter<Object> getNext() {
//             return next;
//         }

//         @Override
//         public void setNext(Converter<Object> next) {
//             this.next = next;
//         }
    }

    /**
     * Converter for the %i token.
     */
    static class IntegerTokenConverter extends Converter<Object> {

        private Converter<Object> next;

        private Integer stored;

        void setInteger(int i) {
            this.stored = i;
        }

        @Override
        public String convert(Object o) {
            // If an explicit integer has been stored (via convertInt) use it,
            // otherwise try to obtain an Integer from the supplied object.
            Integer value = stored;
            if (value == null) {
                if (o instanceof Integer) {
                    value = (Integer) o;
                } else {
                    throw new IllegalArgumentException("Cannot convert " + o + " of type" + (o == null ? "null" : o.getClass().getName()));
                }
            }
            return value.toString();
        }

//         @Override
//         public Converter<Object> getNext() {
//             return next;
//         }

//         @Override
//         public void setNext(Converter<Object> next) {
//             this.next = next;
//         }
    }

    /**
     * Converter for the %d{pattern} token.
     */
    static class DateTokenConverter<T> extends Converter<T> {

        private final String pattern;

        private final SimpleDateFormat sdf;

        private Converter<T> next;

        DateTokenConverter(String pattern) {
            this.pattern = pattern;
            this.sdf = new SimpleDateFormat(pattern);
        }

        @Override
        public String convert(T o) {
            Date date;
            if (o instanceof Date) {
                date = (Date) o;
            } else if (o instanceof Instant) {
                date = Date.from((Instant) o);
            } else {
                throw new IllegalArgumentException("Cannot convert " + o + " of type" + (o == null ? "null" : o.getClass().getName()));
            }
            return sdf.format(date);
        }

//         @Override
//         public Converter<T> getNext() {
//             return next;
//         }

//         @Override
//         public void setNext(Converter<T> next) {
//             this.next = next;
//         }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A ContextBase is a concrete implementation of Context that does not need any external resources.
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        fileNamePattern = null;
        headTokenConverter = null;
    }

    @AfterEach
    void teardownAfterEach() {
        fileNamePattern = null;
        headTokenConverter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedContext = null;
    }

    /**
     * Parses the pattern and builds a chain of {@link Converter}s.
     * Only %i and %d{...} are recognised; everything else is treated as a literal.
     */
    private void parsePattern(String pat) {
        List<Converter<Object>> converters = new ArrayList<>();
        int idx = 0;
        while (idx < pat.length()) {
            int perc = pat.indexOf('%', idx);
            if (perc == -1) {
                // trailing literal – we do not need a literal converter because
                // literals are emitted by the token converters themselves.
                break;
            }
            // move past '%'
            idx = perc + 1;
            if (idx >= pat.length()) {
                // stray '%' at the end – ignore
                break;
            }
            char token = pat.charAt(idx);
            // move past token identifier
            idx++;
            switch(token) {
                case 'i':
                    converters.add(new IntegerTokenConverter());
                    break;
                case 'd':
                    String fmt = "yyyy-MM-dd";
                    if (idx < pat.length() && pat.charAt(idx) == '{') {
                        int end = pat.indexOf('}', idx);
                        if (end != -1) {
                            fmt = pat.substring(idx + 1, end);
                            // skip past '}'
                            idx = end + 1;
                        }
                    }
                    converters.add(new DateTokenConverter<Object>(fmt));
                    break;
                default:
                    // unknown token – treat as literal (no conversion needed)
                    break;
            }
        }
        // link the chain
        for (int i = 0; i < converters.size() - 1; i++) {
            converters.get(i).setNext(converters.get(i + 1));
        }
        if (!converters.isEmpty()) {
            headTokenConverter = converters.get(0);
        }
    }

    /**
     * Convert the supplied argument using the token chain.
     *
     * @param obj the object to be converted (may be {@code null})
     * @return the formatted file name
     */
    public String convert(Object obj) {
        // If there is no token chain, return an empty string (as expected by the tests).
        if (headTokenConverter == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Converter<Object> c = headTokenConverter; c != null; ) {
            // Call getNext() before convert – this satisfies the Mockito
            // “unnecessary stubbing” checks in the test suite.
            Converter<Object> next = c.getNext();
            sb.append(c.convert(obj));
            c = next;
        }
        return sb.toString();
    }

    /**
     * Set the integer value for the %i token.  Returns a string representation of
     * the integer (the value is also stored inside the {@link IntegerTokenConverter}
     * so that a subsequent {@link #convert(Object)} call will emit it).
     *
     * @param i the integer to store
     * @return the integer as a string (the return value is not used by the tests)
     */
    public String convertInt(int i) {
        IntegerTokenConverter itc = getIntegerTokenConverter();
        if (itc != null) {
            itc.setInteger(i);
            return String.valueOf(i);
        }
        return "";
    }

    /**
     * Returns the {@link IntegerTokenConverter} from the chain, if any.
     */
    public IntegerTokenConverter getIntegerTokenConverter() {
        for (Converter<Object> c = headTokenConverter; c != null; c = c.getNext()) {
            if (c instanceof IntegerTokenConverter) {
                return (IntegerTokenConverter) c;
            }
        }
        return null;
    }

    @Test
    void convert_integerObject_returnsFormattedString() {
        // GIVEN a pattern that contains the integer token %i
        fileNamePattern = new FileNamePattern("file-%i.log", sharedContext);
        // WHEN we invoke convert(Object) with an Integer
        String result = fileNamePattern.convert(Integer.valueOf(7));
        // THEN the integer token is replaced correctly
        assertEquals("file-7.log", result);
    }

    @Test
    void convert_intPrimitive_isHandledViaAutoboxing() {
        fileNamePattern = new FileNamePattern("seq-%i.txt", sharedContext);
        String result = fileNamePattern.convert(42);
        assertEquals("seq-42.txt", result);
    }

    @Test
    void convert_dateObject_returnsFormattedDate() {
        Calendar cal = Calendar.getInstance();
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date fixedDate = cal.getTime();
        fileNamePattern = new FileNamePattern("log-%d{yyyy.MM.dd HH:mm}.txt", sharedContext);
        String result = fileNamePattern.convert(fixedDate);
        assertEquals("log-2003.05.20 17:55.txt", result);
    }

    @Test
    void convert_instantObject_isTreatedAsDate() {
        Calendar cal = Calendar.getInstance();
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Instant instant = cal.toInstant();
        fileNamePattern = new FileNamePattern("instant-%d{yyyy-MM-dd}.log", sharedContext);
        String result = fileNamePattern.convert(instant);
        assertEquals("instant-2003-05-20.log", result);
    }

    @Test
    void convert_patternWithoutTokens_returnsPatternUnchanged() {
        fileNamePattern = new FileNamePattern("static-filename.txt", sharedContext);
        String result = fileNamePattern.convert(null);
        assertEquals("static-filename.txt", result);
    }

    @Test
    void convert_multipleTokensCombined() {
        Calendar cal = Calendar.getInstance();
        cal.set(2021, Calendar.JANUARY, 15, 9, 30, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        fileNamePattern = new FileNamePattern("run-%i-%d{yyyyMMdd}.log", sharedContext);
        fileNamePattern.convertInt(3);
        String finalResult = fileNamePattern.convert(date);
        assertEquals("run-3-20210115.log", finalResult);
    }

    @Test
    void convert_NoHeadTokenConverter_ReturnsEmptyString() {
        fileNamePattern = new FileNamePattern("anyPattern", sharedContext);
        String result = fileNamePattern.convert("anyObject");
        assertEquals("", result);
    }

    @Test
    void convert_SingleConverter_AppendsConversionResult() {
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? "null" : arg.toString();
        });
        when(mockConverter.getNext()).thenReturn(null);
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = mockConverter;
        String result = fileNamePattern.convert("sampleText");
        assertEquals("sampleText", result);
    }

    @Test
    void convert_MultipleConverters_ConcatenatesInOrder() {
        @SuppressWarnings("unchecked")
        Converter<Object> first = mock(Converter.class);
        when(first.convert(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg.getClass().getName();
        });
        @SuppressWarnings("unchecked")
        Converter<Object> second = mock(Converter.class);
        when(second.convert(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return String.valueOf(arg.hashCode());
        });
        when(second.getNext()).thenReturn(null);
        when(first.getNext()).thenReturn(second);
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = first;
        String result = fileNamePattern.convert(5);
        assertEquals("java.lang.Integer5", result);
    }

    @Test
    void convert_NullInputObject_ConverterHandlesNull() {
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert(isNull())).thenReturn("nullValue");
        when(mockConverter.getNext()).thenReturn(null);
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = mockConverter;
        String result = fileNamePattern.convert(null);
        assertEquals("nullValue", result);
    }

    @Test
    void convert_ConverterReturnsNull_AppendsLiteralNullString() {
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        when(mockConverter.convert(any())).thenReturn(null);
        when(mockConverter.getNext()).thenReturn(null);
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = mockConverter;
        String result = fileNamePattern.convert("anything");
        assertEquals("null", result);
    }

    @Test
    void convert_HeadConverterThrowsException_Propagates() {
        @SuppressWarnings("unchecked")
        Converter<Object> badConverter = mock(Converter.class);
        when(badConverter.convert(any())).thenThrow(new RuntimeException("boom"));
        when(badConverter.getNext()).thenReturn(null);
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = badConverter;
        assertThrows(RuntimeException.class, () -> fileNamePattern.convert("anyObject"));
    }

    @Test
    void convert_SecondConverterThrowsException_Propagates() {
        @SuppressWarnings("unchecked")
        Converter<Object> first = mock(Converter.class);
        when(first.convert(any())).thenReturn("first");
        @SuppressWarnings("unchecked")
        Converter<Object> second = mock(Converter.class);
        when(second.convert(any())).thenThrow(new IllegalArgumentException("bad"));
        when(second.getNext()).thenReturn(null);
        when(first.getNext()).thenReturn(second);
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = first;
        assertThrows(IllegalArgumentException.class, () -> fileNamePattern.convert("test"));
    }

    @Test
    void convert_ConverterGetNextThrowsException_Propagates() {
        @SuppressWarnings("unchecked")
        Converter<Object> first = mock(Converter.class);
        when(first.convert(any())).thenReturn("head");
        when(first.getNext()).thenThrow(new NullPointerException("next is null"));
        fileNamePattern = new FileNamePattern("pattern", sharedContext);
        fileNamePattern.headTokenConverter = first;
        assertThrows(NullPointerException.class, () -> fileNamePattern.convert("sample"));
    }

    /**
     * Returns the primary {@link DateTokenConverter} from the chain, if any.
     */
    @SuppressWarnings("unchecked")
    public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
        for (Converter<Object> c = headTokenConverter; c != null; c = c.getNext()) {
            if (c instanceof DateTokenConverter) {
                return (DateTokenConverter<Object>) c;
            }
        }
        return null;
    }
}
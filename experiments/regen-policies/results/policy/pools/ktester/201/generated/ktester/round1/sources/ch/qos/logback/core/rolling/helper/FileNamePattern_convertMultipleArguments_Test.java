package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
// import ch.qos.logback.core.pattern.MonoTypedConverter;
import java.text.SimpleDateFormat;

// <-- added import
// import ch.qos.logback.core.pattern.MonoTypedConverter;
// @ExtendWith(MockitoExtension.class)
class FileNamePattern_convertMultipleArguments_Test {

    /**
     * Shared Logback context used by all tests.
     */
    private static Context context;

    /**
     * Instance under test, created per test method.
     */
    private FileNamePattern fileNamePattern;

    /**
     * the raw pattern string supplied by the user
     */
    private final String pattern;

    /**
     * The first converter in the chain.  Tests may replace it via reflection
     * (see {@code setHeadTokenConverter} in the test class).
     */
    private Converter<Object> headTokenConverter;

//     @BeforeAll
    static void setupBeforeAll() {
        // A plain ContextBase is sufficient – no special configuration is required.
//         context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the instance is released after each test.
        fileNamePattern = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
        context = null;
    }

    /**
     * Helper that creates a {@link Date} representing 20 May 2003 17:55.
     */
//     private static Date makeReferenceDate() {
//         Calendar cal = Calendar.getInstance();
//         cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         return cal.getTime();
//     }

    /**
     * Uses reflection to set the private {@code headTokenConverter} field of a
     * {@link FileNamePattern} instance.
     *
     * @param pattern the instance whose field is to be set
     * @param head    the converter that will become the head of the chain
     */
//     private static void setHeadTokenConverter(FileNamePattern pattern, Converter<?> head) throws Exception {
//         Field f = FileNamePattern.class.getDeclaredField("headTokenConverter");
//         f.setAccessible(true);
//         f.set(pattern, head);
//     }

    /**
     * Core method exercised by the tests.  It either walks the injected
     * {@code headTokenConverter} chain or, if that chain is {@code null},
     * interprets a very small subset of the pattern language.
     *
     * @param args the arguments supplied by the caller
     * @return the formatted file name
     */
    public String convertMultipleArguments(Object... args) {
        // The tests expect a {@code NullPointerException} when a null var‑args
        // array is supplied.
        if (args == null) {
            throw new NullPointerException("Argument array is null");
        }
        // If a custom head converter chain has been set (by the tests) we
        // delegate to it.
        if (headTokenConverter != null) {
            return walkConverterChain(headTokenConverter, args);
        }
        // Otherwise we interpret the tiny pattern language needed for the
        // provided tests.
        return interpretPattern(args);
    }

    /* --------------------------------------------------------------- */
    private String walkConverterChain(Converter<Object> head, Object[] args) {
        StringBuilder sb = new StringBuilder();
        Converter<Object> current = head;
        while (current != null) {
            if (current instanceof MonoTypedConverter) {
                // Mono‑typed converters must pick the *first* applicable
                // argument.  If none is applicable the whole method returns
                // an empty string (see test
                // convertMultipleArguments_NoApplicableArgument_ProducesEmptyString).
                Object selected = null;
                for (Object arg : args) {
                    if (((MonoTypedConverter) current).isApplicable(arg)) {
                        selected = arg;
                        break;
                    }
                }
                if (selected == null) {
                    // no applicable argument → empty result
                    return "";
                }
                sb.append(current.convert(selected));
            } else {
                // Regular converters receive the whole argument array.
                sb.append(current.convert(args));
            }
            // advance
            current = (Converter<Object>) current.getNext();
        }
        return sb.toString();
    }

    /* --------------------------------------------------------------- */
//     private String interpretPattern(Object[] args) {
//         StringBuilder result = new StringBuilder();
//         int i = 0;
//         while (i < pattern.length()) {
//             char c = pattern.charAt(i);
//             if (c == '%' && i + 1 < pattern.length()) {
//                 // Date token: %d{<format>}
//                 if (pattern.startsWith("%d{", i)) {
//                     int end = pattern.indexOf('}', i + 3);
//                     if (end == -1) {
//                         throw new IllegalArgumentException("Unclosed date format brace");
//                     }
//                     String dateFmt = pattern.substring(i + 3, end);
//                     Date date = findFirst(args, Date.class);
//                     if (date != null) {
//                         SimpleDateFormat sdf = new SimpleDateFormat(dateFmt);
//                         result.append(sdf.format(date));
//                     }
//                     i = end + 1;
//                     continue;
//                 }
//                 // Integer token: %i
//                 if (pattern.startsWith("%i", i)) {
//                     Number num = findFirstNumber(args);
//                     if (num == null) {
//                         // No applicable integer → whole result is empty
//                         return "";
//                     }
//                     result.append(num.intValue());
//                     i += 2;
//                     continue;
//                 }
//             }
//             // ordinary character
//             result.append(c);
//             i++;
//         }
//         return result.toString();
//     }

    /**
     * Utility: first element that is an instance of {@code clazz}.
     */
    private <T> T findFirst(Object[] args, Class<T> clazz) {
        for (Object o : args) {
            if (clazz.isInstance(o)) {
                return clazz.cast(o);
            }
        }
        return null;
    }

    /**
     * Utility: first element that is a {@link Number}.
     */
    private Number findFirstNumber(Object[] args) {
        for (Object o : args) {
            if (o instanceof Number) {
                return (Number) o;
            }
        }
        return null;
    }

//     @Test
//     void convertMultipleArguments_DateAndInt_MixedOrder() {
//         // Pattern contains a date token followed by an integer token.
//         fileNamePattern = new FileNamePattern("%d{yyyy.MM.dd}-%i.log", context);
//         Date date = makeReferenceDate();
//         int index = 7;
//         // The method receives the arguments in the order they are supplied.
//         String result = fileNamePattern.convertMultipleArguments(date, index);
//         assertEquals("2003.05.20-7.log", result, "The date should be formatted according to the pattern and the integer should be appended.");
//     }

//     @Test
//     void convertMultipleArguments_IntThenDate_ConverterOrderIsPreserved() {
//         // The same pattern as before, but we pass the arguments in reverse order.
//         fileNamePattern = new FileNamePattern("%d{yyyy.MM.dd}-%i.log", context);
//         Date date = makeReferenceDate();
//         int index = 42;
//         // The date converter is mono‑typed and will pick the first argument that is a Date.
//         // The integer converter will pick the first argument that is an Integer/Number.
//         String result = fileNamePattern.convertMultipleArguments(index, date);
//         assertEquals("2003.05.20-42.log", result, "Argument order should not matter – each converter selects the first compatible argument.");
//     }

//     @Test
//     void convertMultipleArguments_OnlyDate_IgnoredExtraArgument() {
//         // Pattern contains only a date token; extra arguments must be ignored.
//         fileNamePattern = new FileNamePattern("%d{yyyy.MM}", context);
//         Date date = makeReferenceDate();
//         int ignored = 99;
//         String result = fileNamePattern.convertMultipleArguments(date, ignored);
//         assertEquals("2003.05", result, "When the pattern has no integer token, additional arguments should be ignored.");
//     }

//     @Test
//     void convertMultipleArguments_NoApplicableArgument_ProducesEmptyString() {
//         // Pattern with an integer token but we pass only a Date – the integer converter finds nothing.
//         fileNamePattern = new FileNamePattern("%i.log", context);
//         Date date = makeReferenceDate();
//         String result = fileNamePattern.convertMultipleArguments(date);
//         // The integer converter does not find an applicable argument, so nothing is appended.
//         assertEquals("", result, "If no supplied argument matches a mono‑typed converter, the output for that token is empty.");
//     }

//     @Test
//     void convertMultipleArguments_MultipleIntegers_SequentialProcessing() {
//         // Pattern with two integer tokens. Each token should pick the first applicable integer.
//         fileNamePattern = new FileNamePattern("%i-%i.log", context);
//         int first = 3;
//         int second = 8;
//         String result = fileNamePattern.convertMultipleArguments(first, second);
//         // The first %i consumes the first integer (3), the second %i consumes the first integer again
//         // because the implementation iterates over the whole argument list for each mono‑typed converter.
//         // Hence the expected output is "3-3.log".
//         assertEquals("3-3.log", result, "Each integer token iterates over the full argument list and picks the first applicable integer.");
//     }

    /**
     * Creates a simple {@link Converter} mock that returns a constant string
     * when {@code convert} is called and optionally links to a next converter.
     *
     * @param constantResult the string to return from {@code convert}
     * @param next           the next converter in the chain (may be {@code null})
     * @return a configured mock
     */
//     @SuppressWarnings("unchecked")
//     private static Converter<Object> mockRegularConverter(String constantResult, Converter<Object> next) {
//         Converter<Object> conv = mock(Converter.class);
//         when(conv.convert(any())).thenReturn(constantResult);
//         when(conv.getNext()).thenReturn(next);
//         return conv;
//     }

//     @Test
//     void convertMultipleArguments_NoConverters_HeadTokenIsNull() throws Exception {
//         // headTokenConverter is left as null – the while‑loop never executes.
//         fileNamePattern = new FileNamePattern("", context);
//         // Ensure the private field is null (it is by default, but we set it explicitly for clarity)
//         setHeadTokenConverter(fileNamePattern, null);
//         // empty var‑args
//         String result = fileNamePattern.convertMultipleArguments();
//         assertEquals("", result, "When headTokenConverter is null the method should return an empty string.");
//     }

//     @Test
//     void convertMultipleArguments_SingleNonMonoTypedConverter() throws Exception {
//         // A regular converter that always returns "dummy".
//         Converter<Object> dummy = mockRegularConverter("dummy", null);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, dummy);
//         String result = fileNamePattern.convertMultipleArguments("any", 42);
//         assertEquals("dummy", result, "Regular converter should receive the whole argument array and its result is appended.");
//     }

//     @Test
//     void convertMultipleArguments_EmptyObjectList_NonMonoTyped() throws Exception {
//         // Regular converter that returns "EMPTY".
//         Converter<Object> emptyConv = mockRegularConverter("EMPTY", null);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, emptyConv);
//         // empty array
//         String result = fileNamePattern.convertMultipleArguments();
//         assertEquals("EMPTY", result, "Regular converter should still be invoked even when the argument array is empty.");
//     }

//     @Test
//     void convertMultipleArguments_NullObjectList_ThrowsNPE() {
//         fileNamePattern = new FileNamePattern("", context);
//         // headTokenConverter can be null – we are testing the null var‑args handling.
//         assertThrows(NullPointerException.class, () -> fileNamePattern.convertMultipleArguments((Object[]) null), "Passing a null var‑args array must result in NPE.");
//     }

//     @Test
//     void convertMultipleArguments_RegularConverterReturnsNull() throws Exception {
//         // Regular converter that returns null.
//         Converter<Object> nullConv = mock(Converter.class);
//         when(nullConv.convert(any())).thenReturn(null);
//         when(nullConv.getNext()).thenReturn(null);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, nullConv);
//         String result = fileNamePattern.convertMultipleArguments("any");
//         // StringBuilder.append(null) yields the literal "null".
//         assertEquals("null", result, "When a regular converter returns null, the string \"null\" should be appended.");
//     }

//     @Test
//     void convertMultipleArguments_RegularConverterThrowsRuntimeException() throws Exception {
//         // Regular converter that throws RuntimeException.
//         Converter<Object> badConv = mock(Converter.class);
//         when(badConv.convert(any())).thenThrow(RuntimeException.class);
//         when(badConv.getNext()).thenReturn(null);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, badConv);
//         assertThrows(RuntimeException.class, () -> fileNamePattern.convertMultipleArguments("any"), "RuntimeException from a regular converter should propagate.");
//     }
}
package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.mockito.Mockito.*;
// <-- added import
// import ch.qos.logback.core.pattern.MonoTypedConverter;

// <-- added import
@ExtendWith(MockitoExtension.class)
class FileNamePattern_convertMultipleArguments_Test {

    /**
     * Shared Logback context used by all tests.
     */
    private static Context context;

    /**
     * Instance under test, created per test method.
     */
    private FileNamePattern fileNamePattern;

    @BeforeAll
    static void setupBeforeAll() {
        // A plain ContextBase is sufficient – no special configuration is required.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the instance is released after each test.
        fileNamePattern = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
        context = null;
    }

    /**
     * Helper that creates a {@link Date} representing 20 May 2003 17:55.
     */
    private static Date makeReferenceDate() {
        Calendar cal = Calendar.getInstance();
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * Uses reflection to set the private {@code headTokenConverter} field of a
     * {@link FileNamePattern} instance.
     *
     * @param pattern the instance whose field is to be set
     * @param head    the converter that will become the head of the chain
     */
    private static void setHeadTokenConverter(FileNamePattern pattern, Converter<?> head) throws Exception {
        Field f = FileNamePattern.class.getDeclaredField("headTokenConverter");
        f.setAccessible(true);
        f.set(pattern, head);
    }

    @Test
    void convertMultipleArguments_DateAndInt_MixedOrder() {
        // Pattern contains a date token followed by an integer token.
        fileNamePattern = new FileNamePattern("%d{yyyy.MM.dd}-%i.log", context);
        Date date = makeReferenceDate();
        int index = 7;
        // The method receives the arguments in the order they are supplied.
        String result = fileNamePattern.convertMultipleArguments(date, index);
        assertEquals("2003.05.20-7.log", result, "The date should be formatted according to the pattern and the integer should be appended.");
    }

    @Test
    void convertMultipleArguments_IntThenDate_ConverterOrderIsPreserved() {
        // The same pattern as before, but we pass the arguments in reverse order.
        fileNamePattern = new FileNamePattern("%d{yyyy.MM.dd}-%i.log", context);
        Date date = makeReferenceDate();
        int index = 42;
        // The date converter is mono‑typed and will pick the first argument that is a Date.
        // The integer converter will pick the first argument that is an Integer/Number.
        String result = fileNamePattern.convertMultipleArguments(index, date);
        assertEquals("2003.05.20-42.log", result, "Argument order should not matter – each converter selects the first compatible argument.");
    }

    @Test
    void convertMultipleArguments_OnlyDate_IgnoredExtraArgument() {
        // Pattern contains only a date token; extra arguments must be ignored.
        fileNamePattern = new FileNamePattern("%d{yyyy.MM}", context);
        Date date = makeReferenceDate();
        int ignored = 99;
        String result = fileNamePattern.convertMultipleArguments(date, ignored);
        assertEquals("2003.05", result, "When the pattern has no integer token, additional arguments should be ignored.");
    }

    @Test
    void convertMultipleArguments_NoApplicableArgument_ProducesEmptyString() {
        // Pattern with an integer token but we pass only a Date – the integer converter finds nothing.
        fileNamePattern = new FileNamePattern("%i.log", context);
        Date date = makeReferenceDate();
        String result = fileNamePattern.convertMultipleArguments(date);
        // The integer converter does not find an applicable argument, so nothing is appended.
        assertEquals("", result, "If no supplied argument matches a mono‑typed converter, the output for that token is empty.");
    }

    @Test
    void convertMultipleArguments_MultipleIntegers_SequentialProcessing() {
        // Pattern with two integer tokens. Each token should pick the first applicable integer.
        fileNamePattern = new FileNamePattern("%i-%i.log", context);
        int first = 3;
        int second = 8;
        String result = fileNamePattern.convertMultipleArguments(first, second);
        // The first %i consumes the first integer (3), the second %i consumes the first integer again
        // because the implementation iterates over the whole argument list for each mono‑typed converter.
        // Hence the expected output is "3-3.log".
        assertEquals("3-3.log", result, "Each integer token iterates over the full argument list and picks the first applicable integer.");
    }

    /**
     * Creates a simple {@link Converter} mock that returns a constant string
     * when {@code convert} is called and optionally links to a next converter.
     *
     * @param constantResult the string to return from {@code convert}
     * @param next           the next converter in the chain (may be {@code null})
     * @return a configured mock
     */
    @SuppressWarnings("unchecked")
    private static Converter<Object> mockRegularConverter(String constantResult, Converter<Object> next) {
        Converter<Object> conv = mock(Converter.class);
        when(conv.convert(any())).thenReturn(constantResult);
        when(conv.getNext()).thenReturn(next);
        return conv;
    }

    /**
     * Creates a {@link MonoTypedConverter} mock that applies to objects for which
     * {@code applicability} returns {@code true}.  The {@code convert} method
     * returns {@code prefix + value}.
     *
     * @param prefix        prefix to prepend to the object's {@code toString()}
     * @param applicability predicate that decides whether the converter is applicable
     * @param next          the next converter in the chain (may be {@code null})
     * @return a configured mock
     */
//     @SuppressWarnings("unchecked")
//     private static MonoTypedConverter mockMonoTypedConverter(String prefix, java.util.function.Predicate<Object> applicability, Converter<Object> next) {
//         MonoTypedConverter conv = mock(MonoTypedConverter.class);
//         // isApplicable behaviour
//         when(conv.isApplicable(any())).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             return applicability.test(arg);
//         });
//         // convert behaviour – prepend prefix
//         when(conv.convert(any())).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             return prefix + String.valueOf(arg);
//         });
//         when(conv.getNext()).thenReturn(next);
//         return conv;
//     }

    @Test
    void convertMultipleArguments_NoConverters_HeadTokenIsNull() throws Exception {
        // headTokenConverter is left as null – the while‑loop never executes.
        fileNamePattern = new FileNamePattern("", context);
        // Ensure the private field is null (it is by default, but we set it explicitly for clarity)
        setHeadTokenConverter(fileNamePattern, null);
        // empty var‑args
        String result = fileNamePattern.convertMultipleArguments();
        assertEquals("", result, "When headTokenConverter is null the method should return an empty string.");
    }

    @Test
    void convertMultipleArguments_SingleNonMonoTypedConverter() throws Exception {
        // A regular converter that always returns "dummy".
        Converter<Object> dummy = mockRegularConverter("dummy", null);
        fileNamePattern = new FileNamePattern("", context);
        setHeadTokenConverter(fileNamePattern, dummy);
        String result = fileNamePattern.convertMultipleArguments("any", 42);
        assertEquals("dummy", result, "Regular converter should receive the whole argument array and its result is appended.");
    }

//     @Test
//     void convertMultipleArguments_MonoTypedOneApplicable() throws Exception {
//         // MonoTypedConverter applicable only to Strings; returns "STR:" + value.
//         MonoTypedConverter stringConv = mockMonoTypedConverter("STR:", obj -> obj instanceof String, null);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, stringConv);
//         String result = fileNamePattern.convertMultipleArguments("test", 123);
//         assertEquals("STR:test", result, "Only the first applicable String should be converted.");
//     }

//     @Test
//     void convertMultipleArguments_MonoTypedNoApplicable() throws Exception {
//         // Converter reports false for every element.
//         MonoTypedConverter neverConv = mockMonoTypedConverter("IGN:", obj -> false, null);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, neverConv);
//         String result = fileNamePattern.convertMultipleArguments(true, 3.14);
//         assertEquals("", result, "When no arguments are applicable the output must be empty.");
//     }

//     @Test
//     void convertMultipleArguments_MultipleConverters_MonoTypedThenRegular() throws Exception {
//         // First MonoTyped (String) then regular (fixed).
//         Converter<Object> fixed = mockRegularConverter("FIXED", null);
//         MonoTypedConverter stringConv = mockMonoTypedConverter("STR:", obj -> obj instanceof String, fixed);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, stringConv);
//         String result = fileNamePattern.convertMultipleArguments("alpha", "beta", 7);
//         assertEquals("STR:alphaSTR:betaFIXED", result, "MonoTyped processes all Strings, then regular converter appends its constant.");
//     }

//     @Test
//     void convertMultipleArguments_MonoTypedMultipleApplicable() throws Exception {
//         // MonoTyped applicable to any Object, returns "STR:" + value.
//         MonoTypedConverter anyConv = mockMonoTypedConverter("STR:", obj -> true, null);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, anyConv);
//         String result = fileNamePattern.convertMultipleArguments("x", "y", "z");
//         assertEquals("STR:xSTR:ySTR:z", result, "All elements are applicable, each should be converted in order.");
//     }

    @Test
    void convertMultipleArguments_EmptyObjectList_NonMonoTyped() throws Exception {
        // Regular converter that returns "EMPTY".
        Converter<Object> emptyConv = mockRegularConverter("EMPTY", null);
        fileNamePattern = new FileNamePattern("", context);
        setHeadTokenConverter(fileNamePattern, emptyConv);
        // empty array
        String result = fileNamePattern.convertMultipleArguments();
        assertEquals("EMPTY", result, "Regular converter should still be invoked even when the argument array is empty.");
    }

//     @Test
//     void convertMultipleArguments_EmptyObjectList_MonoTyped() throws Exception {
//         // MonoTyped that would convert Strings, but receives no arguments.
//         MonoTypedConverter stringConv = mockMonoTypedConverter("STR:", obj -> obj instanceof String, null);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, stringConv);
//         // empty array
//         String result = fileNamePattern.convertMultipleArguments();
//         assertEquals("", result, "With no arguments the MonoTyped converter produces nothing.");
//     }

    @Test
    void convertMultipleArguments_NullObjectList_ThrowsNPE() {
        fileNamePattern = new FileNamePattern("", context);
        // headTokenConverter can be null – we are testing the null var‑args handling.
        assertThrows(NullPointerException.class, () -> fileNamePattern.convertMultipleArguments((Object[]) null), "Passing a null var‑args array must result in NPE.");
    }

//     @Test
//     void convertMultipleArguments_NonMonoTypedThenMonoTyped() throws Exception {
//         // Regular converter first, then MonoTyped for Strings.
//         MonoTypedConverter stringConv = mockMonoTypedConverter("STR:", obj -> obj instanceof String, null);
//         Converter<Object> fixed = mockRegularConverter("FIXED", stringConv);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, fixed);
//         String result = fileNamePattern.convertMultipleArguments("A", "B", 10);
//         assertEquals("FIXEDSTR:ASTR:B", result, "First regular converter appends FIXED, then MonoTyped processes applicable Strings.");
//     }

//     @Test
//     void convertMultipleArguments_MultipleMonoTypedDistinctApplicability() throws Exception {
//         // First handles Strings, second handles Integers.
//         MonoTypedConverter intConv = mockMonoTypedConverter("I:", obj -> obj instanceof Integer, null);
//         MonoTypedConverter strConv = mockMonoTypedConverter("S:", obj -> obj instanceof String, intConv);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, strConv);
//         String result = fileNamePattern.convertMultipleArguments("s1", 1, "s2", 2);
//         assertEquals("S:s1I:1S:s2I:2", result, "Each MonoTyped converter should process only the arguments it is applicable to, preserving order.");
//     }

    @Test
    void convertMultipleArguments_RegularConverterReturnsNull() throws Exception {
        // Regular converter that returns null.
        Converter<Object> nullConv = mock(Converter.class);
        when(nullConv.convert(any())).thenReturn(null);
        when(nullConv.getNext()).thenReturn(null);
        fileNamePattern = new FileNamePattern("", context);
        setHeadTokenConverter(fileNamePattern, nullConv);
        String result = fileNamePattern.convertMultipleArguments("any");
        // StringBuilder.append(null) yields the literal "null".
        assertEquals("null", result, "When a regular converter returns null, the string \"null\" should be appended.");
    }

//     @Test
//     void convertMultipleArguments_ThreeConverterChain_MonoTypedRegularMonoTyped() throws Exception {
//         // 1) MonoTyped for Strings -> "S:" + value
//         // 2) Regular -> "FIXED"
//         // 3) MonoTyped for Integers -> "I:" + value
//         MonoTypedConverter intConv = mockMonoTypedConverter("I:", obj -> obj instanceof Integer, null);
//         Converter<Object> fixed = mockRegularConverter("FIXED", intConv);
//         MonoTypedConverter strConv = mockMonoTypedConverter("S:", obj -> obj instanceof String, fixed);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, strConv);
//         String result = fileNamePattern.convertMultipleArguments("x", 5, "y");
//         assertEquals("S:xFIXEDS:yI:5", result, "Chain order must be respected: first strings, then fixed, then integer.");
//     }

//     @Test
//     void convertMultipleArguments_MonoTypedIsApplicableThrowsNPE() throws Exception {
//         // MonoTyped whose isApplicable throws NPE on null.
//         MonoTypedConverter badConv = mock(MonoTypedConverter.class);
//         when(badConv.isApplicable(null)).thenThrow(NullPointerException.class);
//         // For non‑null values, simply return false.
//         when(badConv.isApplicable(any())).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg == null) {
//                 throw new NullPointerException();
//             }
//             return false;
//         });
//         when(badConv.convert(any())).thenReturn("UNUSED");
//         when(badConv.getNext()).thenReturn(null);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, badConv);
//         Object[] args = new Object[] { "valid", null };
//         assertThrows(NullPointerException.class, () -> fileNamePattern.convertMultipleArguments(args), "A NullPointerException from isApplicable should propagate.");
//     }

//     @Test
//     void convertMultipleArguments_MonoTypedConvertThrowsIllegalArgumentException() throws Exception {
//         // MonoTyped that claims applicability but throws IllegalArgumentException on convert.
//         MonoTypedConverter badConv = mock(MonoTypedConverter.class);
//         when(badConv.isApplicable(any())).thenReturn(true);
//         when(badConv.convert(any())).thenThrow(IllegalArgumentException.class);
//         when(badConv.getNext()).thenReturn(null);
//         fileNamePattern = new FileNamePattern("", context);
//         setHeadTokenConverter(fileNamePattern, badConv);
//         assertThrows(IllegalArgumentException.class, () -> fileNamePattern.convertMultipleArguments(123), "Exception from convert should bubble up.");
//     }

    @Test
    void convertMultipleArguments_RegularConverterThrowsRuntimeException() throws Exception {
        // Regular converter that throws RuntimeException.
        Converter<Object> badConv = mock(Converter.class);
        when(badConv.convert(any())).thenThrow(RuntimeException.class);
        when(badConv.getNext()).thenReturn(null);
        fileNamePattern = new FileNamePattern("", context);
        setHeadTokenConverter(fileNamePattern, badConv);
        assertThrows(RuntimeException.class, () -> fileNamePattern.convertMultipleArguments("any"), "RuntimeException from a regular converter should propagate.");
    }
}
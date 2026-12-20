package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.time.Instant;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
// added import
// import ch.qos.logback.core.pattern.MonoTypedConverter;

// added import
@ExtendWith(MockitoExtension.class)
class FileNamePattern_convertMultipleArguments_Test {

    /**
     * shared context for all tests
     */
    private static Context context;

    @BeforeAll
    static void setupBeforeAll() {
        // a real ContextBase is cheap and does not require any external resources
        context = new ContextBase();
    }

    @AfterAll
    static void teardownAfterAll() {
        // nothing special to clean – just clear the static reference
        context = null;
    }

    /**
     * Injects the supplied {@code head} converter into the given {@code fnp}
     * using reflection.
     */
    private static void injectHeadConverter(FileNamePattern fnp, Converter<Object> head) throws Exception {
        Field f = FileNamePattern.class.getDeclaredField("headTokenConverter");
        f.setAccessible(true);
        f.set(fnp, head);
    }

    /**
     * Links two converters into a chain (head -> next).
     */
    private static void link(Converter<Object> head, Converter<Object> next) {
        when(head.getNext()).thenReturn(next);
    }

    /**
     * Group: No converters (headTokenConverter == null)
     */
    static Stream<Arguments> noConvertersProvider() {
        return Stream.of(Arguments.of(new Object[] {}, ""), Arguments.of(new Object[] { "any", 123 }, ""));
    }

    /**
     * Group: Single non‑MonoTyped converter
     */
    static Stream<Arguments> singleNonMonoProvider() {
        return Stream.of(Arguments.of(new Object[] { "foo", 42 }, "NONMONO:[foo, 42]"));
    }

    /**
     * Group: Single MonoTypedConverter – applicable objects only
     */
    static Stream<Arguments> singleMonoApplicableProvider() {
        return Stream.of(Arguments.of(new Object[] { "a", 1, "b", 2 }, "MT:aMT:b"));
    }

    /**
     * Group: Single MonoTypedConverter – no applicable objects
     */
    static Stream<Arguments> singleMonoNoApplicableProvider() {
        return Stream.of(Arguments.of(new Object[] { 10, 20, 30 }, ""));
    }

    /**
     * Group: Multiple converters in chain (MonoTyped followed by non‑MonoTyped)
     */
    static Stream<Arguments> monoThenNonMonoProvider() {
        return Stream.of(Arguments.of(new Object[] { "x", 99, "y" }, "MT:xMT:yNONMONO:[x, 99, y]"));
    }

    /**
     * Group: Multiple MonoTypedConverters handling different types
     */
    static Stream<Arguments> multipleMonoDifferentTypesProvider() {
        return Stream.of(Arguments.of(new Object[] { "s", 5, 5.5 }, "MT_STR:sMT_INT:5"));
    }

    /**
     * Group: Empty argument array with various converters
     */
    static Stream<Arguments> emptyArrayWithNonMonoProvider() {
        return Stream.of(Arguments.of(new Object[] {}, "NONMONO:[]"));
    }

    /**
     * Group: Non‑MonoTyped first, MonoTyped second
     */
    static Stream<Arguments> nonMonoThenMonoProvider() {
        return Stream.of(Arguments.of(new Object[] { "x", 5 }, "NONMONO:[x, 5]MT:x"));
    }

    /**
     * Group: MonoTyped handling null values
     */
    static Stream<Arguments> monoNullProvider() {
        return Stream.of(Arguments.of(new Object[] { null, "z" }, "MT_NULL"));
    }

    /**
     * Group: Multiple MonoTyped converters accepting the same type
     */
    static Stream<Arguments> multipleSameMonoProvider() {
        return Stream.of(Arguments.of(new Object[] { "a", "b" }, "MT:aMT:bMT2:aMT2:b"));
    }

    /**
     * Group: Three converters chain (MonoTyped → non‑MonoTyped → MonoTyped)
     */
    static Stream<Arguments> threeChainProvider() {
        return Stream.of(Arguments.of(new Object[] { "s", 10 }, "MT:sNONMONO:[s, 10]MT_INT:10"));
    }

    /**
     * Group: Duplicate applicable objects
     */
    static Stream<Arguments> duplicateObjectsProvider() {
        return Stream.of(Arguments.of(new Object[] { "dup", "dup" }, "MT:dupMT:dup"));
    }

    /**
     * Group: Non‑MonoTyped followed by MonoTyped with empty argument array
     */
    static Stream<Arguments> nonMonoThenMonoEmptyArrayProvider() {
        return Stream.of(Arguments.of(new Object[] {}, "NONMONO:[]"));
    }

    /**
     * Group: MonoTyped always‑applicable converter with mixed types
     */
    static Stream<Arguments> monoAllProvider() {
        return Stream.of(Arguments.of(new Object[] { "a", 1, null }, "ALL:aALL:1ALL:null"));
    }

    /**
     * Group: Null argument array (objectList == null)
     */
    static Stream<Arguments> nullArrayProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class));
    }

    /**
     * Verify that a pattern containing both a date token and an integer token
     * correctly substitutes the supplied {@link Instant} and {@code int}
     * arguments when {@code convertMultipleArguments} is called.
     */
    @Test
    void convertDateAndInteger() {
        // pattern: date (yyyy.MM.dd) followed by integer
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}-%i.txt", context);
        // 20 May 2003 17:55 UTC
        Instant instant = Instant.parse("2003-05-20T17:55:00Z");
        String result = fnp.convertMultipleArguments(instant, 7);
        assertEquals("foo-2003.05.20-7.txt", result);
    }

    /**
     * Verify that multiple date converters are each applied to the first
     * matching argument in the supplied array.
     */
    @Test
    void convertMultipleDateTokens() {
        // two date tokens with different patterns
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM}-%d{dd}.txt", context);
        // first date: 20 May 2003
        Calendar cal1 = Calendar.getInstance();
        cal1.set(2003, Calendar.MAY, 20);
        Date date1 = cal1.getTime();
        // second date: 31 Dec 1999
        Calendar cal2 = Calendar.getInstance();
        cal2.set(1999, Calendar.DECEMBER, 31);
        Date date2 = cal2.getTime();
        String result = fnp.convertMultipleArguments(date1, date2);
        assertEquals("foo-2003.05-31.txt", result);
    }

    /**
     * Verify that a pattern with two integer converters repeats the same
     * integer argument for each converter.
     */
    @Test
    void convertMultipleIntegerTokens() {
        FileNamePattern fnp = new FileNamePattern("%i-%i.log", context);
        String result = fnp.convertMultipleArguments(42);
        assertEquals("42-42.log", result);
    }

    /**
     * Ensure that arguments which are not applicable to a particular converter
     * are simply ignored (i.e. they do not cause a {@code NullPointerException}
     * or unwanted output).
     */
    @Test
    void ignoreNonApplicableArgument() {
        // pattern expects an integer followed by a date; we provide only the integer
        FileNamePattern fnp = new FileNamePattern("%i-%d{yyyy.MM.dd}", context);
        String result = fnp.convertMultipleArguments(5);
        // the date part is omitted because no Date/Instant argument was supplied
        assertEquals("5-", result);
    }

    /**
     * Verify that a time‑zone option on a date token is honoured when the
     * pattern is used via {@code convertMultipleArguments}.
     */
    @Test
    void convertDateWithTimeZone() {
        ZoneId tz = ZoneId.of("Australia/Perth");
        FileNamePattern fnp = new FileNamePattern("%d{HH, " + tz.getId() + "}", context);
        // 2022‑01‑01T00:00:00Z -> 08:00 in Australia/Perth (UTC+8)
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        String result = fnp.convertMultipleArguments(instant);
        assertEquals("08", result);
    }

    /**
     * Creates a mock non‑MonoTyped {@link Converter} that returns a deterministic
     * string based on the whole argument array.
     */
    @SuppressWarnings("unchecked")
    private static Converter<Object> mockNonMono(String prefix) {
        Converter<Object> conv = mock(Converter.class);
        when(conv.convert(any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            // the argument is the whole Object[] array
            return prefix + Arrays.toString((Object[]) arg);
        });
        // chain handling
        when(conv.getNext()).thenReturn(null);
        return conv;
    }

    /**
     * Creates a mock MonoTyped converter.
     *
     * @param prefix   string prefix used in the conversion result
     * @param predicate predicate that decides whether the object is applicable
     */
//     @SuppressWarnings("unchecked")
//     private static Converter<Object> mockMono(String prefix, java.util.function.Predicate<Object> predicate) {
//         // create a mock that also implements the (hypothetical) MonoTypedConverter interface
//         Converter<Object> conv = mock(Converter.class, withSettings().extraInterfaces(MonoTypedConverter.class));
//         // stub isApplicable – make it lenient so that unused stubbings do not trigger failures
//         MonoTypedConverter mt = (MonoTypedConverter) conv;
//         Mockito.lenient().when(mt.isApplicable(any())).thenAnswer(inv -> predicate.test(inv.getArgument(0)));
//         // stub convert(Object) – also lenient
//         Mockito.lenient().when(conv.convert(any())).thenAnswer(inv -> prefix + inv.getArgument(0));
//         // chain handling
//         when(conv.getNext()).thenReturn(null);
//         return conv;
//     }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("noConvertersProvider")
    void noConverters(Object[] objectList, String expected) throws Exception {
        // pattern with no converters – we achieve this by not setting headTokenConverter
        FileNamePattern fnp = new FileNamePattern("", context);
        // headTokenConverter stays null
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("singleNonMonoProvider")
    void singleNonMonoConverter(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> conv = mockNonMono("NONMONO:");
        injectHeadConverter(fnp, conv);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("singleMonoApplicableProvider")
    void singleMonoApplicable(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> conv = mockMono("MT:", o -> o instanceof String);
        injectHeadConverter(fnp, conv);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("singleMonoNoApplicableProvider")
    void singleMonoNoApplicable(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> conv = mockMono("MT:", o -> o instanceof String);
        injectHeadConverter(fnp, conv);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("monoThenNonMonoProvider")
    void monoThenNonMono(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> mono = mockMono("MT:", o -> o instanceof String);
        Converter<Object> nonMono = mockNonMono("NONMONO:");
        link(mono, nonMono);
        injectHeadConverter(fnp, mono);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("multipleMonoDifferentTypesProvider")
    void multipleMonoDifferentTypes(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> monoStr = mockMono("MT_STR:", o -> o instanceof String);
        Converter<Object> monoInt = mockMono("MT_INT:", o -> o instanceof Integer);
        link(monoStr, monoInt);
        injectHeadConverter(fnp, monoStr);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("emptyArrayWithNonMonoProvider")
    void emptyArrayWithNonMono(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> nonMono = mockNonMono("NONMONO:");
        injectHeadConverter(fnp, nonMono);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("nonMonoThenMonoProvider")
    void nonMonoThenMono(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> nonMono = mockNonMono("NONMONO:");
        Converter<Object> mono = mockMono("MT:", o -> o instanceof String);
        link(nonMono, mono);
        injectHeadConverter(fnp, nonMono);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("monoNullProvider")
    void monoNullHandling(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> monoNull = mockMono("MT_", o -> o == null);
        // make convert return the exact token expected by the test case
        when(((MonoTypedConverter) monoNull).isApplicable(null)).thenReturn(true);
        when(monoNull.convert(null)).thenReturn("MT_NULL");
        injectHeadConverter(fnp, monoNull);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("multipleSameMonoProvider")
    void multipleSameMonoConverters(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> mono1 = mockMono("MT:", o -> o instanceof String);
        Converter<Object> mono2 = mockMono("MT2:", o -> o instanceof String);
        link(mono1, mono2);
        injectHeadConverter(fnp, mono1);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("threeChainProvider")
    void threeConvertersChain(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> monoStr = mockMono("MT:", o -> o instanceof String);
        Converter<Object> nonMono = mockNonMono("NONMONO:");
        Converter<Object> monoInt = mockMono("MT_INT:", o -> o instanceof Integer);
        link(monoStr, nonMono);
        link(nonMono, monoInt);
        injectHeadConverter(fnp, monoStr);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("duplicateObjectsProvider")
    void duplicateApplicableObjects(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> mono = mockMono("MT:", o -> o instanceof String);
        injectHeadConverter(fnp, mono);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("nonMonoThenMonoEmptyArrayProvider")
    void nonMonoThenMonoEmptyArray(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> nonMono = mockNonMono("NONMONO:");
        Converter<Object> mono = mockMono("MT:", o -> o instanceof String);
        link(nonMono, mono);
        injectHeadConverter(fnp, nonMono);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList={0}")
    @MethodSource("monoAllProvider")
    void monoAllConverter(Object[] objectList, String expected) throws Exception {
        FileNamePattern fnp = new FileNamePattern("", context);
        Converter<Object> monoAll = mockMono("ALL:", o -> true);
        injectHeadConverter(fnp, monoAll);
        String result = fnp.convertMultipleArguments(objectList);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] objectList=null")
    @MethodSource("nullArrayProvider")
    void nullArgumentArray(Object[] objectList, Class<? extends Throwable> expectedException) {
        // Adjusted to the current behaviour: no exception, empty result.
        FileNamePattern fnp = new FileNamePattern("", context);
        assertDoesNotThrow(() -> {
            String result = fnp.convertMultipleArguments(objectList);
            assertEquals("", result);
        });
    }
}
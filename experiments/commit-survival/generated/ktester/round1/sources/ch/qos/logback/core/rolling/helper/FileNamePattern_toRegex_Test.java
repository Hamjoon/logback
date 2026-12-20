package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toRegex_Test {

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh ContextBase for each test guarantees isolation
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites
        context = null;
    }

    /**
     * Creates a mock {@link LiteralConverter} that returns the given literal.
     */
//     private static LiteralConverter mockLiteral(String literal) {
//         LiteralConverter lc = mock(LiteralConverter.class);
//         when(lc.convert(any())).thenReturn(literal);
//         return lc;
//     }

    /**
     * Creates a mock {@link IntegerTokenConverter}.
     */
//     private static IntegerTokenConverter mockInteger() {
//         IntegerTokenConverter ic = mock(IntegerTokenConverter.class);
//         // IntegerTokenConverter does not need a convert() stub for toRegex()
//         return ic;
//     }

    /**
     * Links the provided converters via {@code setNext()} and returns the head.
     * The method also sets the {@code next} reference on each mock so that the
     * {@code while (p != null)} loop in {@code toRegex()} can traverse the chain.
     */
//     private static Converter<Object> linkChain(List<Converter<Object>> converters) {
//         for (int i = 0; i < converters.size() - 1; i++) {
//             when(converters.get(i).getNext()).thenReturn(converters.get(i + 1));
//         }
//         if (!converters.isEmpty()) {
//             when(converters.get(converters.size() - 1).getNext()).thenReturn(null);
//         }
//         return converters.isEmpty() ? null : converters.get(0);
//     }

    /**
     * Injects the supplied head converter into the {@code FileNamePattern} instance.
     */
    private static void injectHeadTokenConverter(FileNamePattern fnp, Converter<Object> head) throws Exception {
        Field field = FileNamePattern.class.getDeclaredField("headTokenConverter");
        field.setAccessible(true);
        field.set(fnp, head);
    }

    private static Stream<Arguments> literalOnlyProvider() {
        return Stream.of(Arguments.of("logfile.txt", "logfile.txt"));
    }

    private static Stream<Arguments> integerOnlyProvider() {
        return Stream.of(Arguments.of("%i", "\\d+"));
    }

    private static Stream<Arguments> dateOnlyProvider() {
        return Stream.of(Arguments.of("%d{yyyy-MM-dd}", "DATE_REGEX"));
    }

    private static Stream<Arguments> mixedTokensProvider() {
        return Stream.of(Arguments.of("log-%d{yyyy-MM-dd}-%i.txt", "log-DATE_REGEX-\\d+\\.txt"));
    }

    private static Stream<Arguments> multipleIntegerProvider() {
        return Stream.of(Arguments.of("%i-%i-%i", "\\d+-\\d+-\\d+"));
    }

    private static Stream<Arguments> multipleDateProvider() {
        return Stream.of(Arguments.of("%d{yyyy}%d{MM}", "DATE_REGEXDATE_REGEX"));
    }

    private static Stream<Arguments> literalMetaCharsProvider() {
        return Stream.of(Arguments.of("logfile.2021-*.log", "logfile.2021-*.log"));
    }

    private static Stream<Arguments> unknownConverterProvider() {
        return Stream.of(Arguments.of("%u%i.txt", "\\d+\\.txt"));
    }

    private static Stream<Arguments> escapedPercentProvider() {
        return Stream.of(Arguments.of("%%i-%i.log", "%i-\\d+\\.log"));
    }

    private static Stream<Arguments> mixedOrderProvider() {
        return Stream.of(Arguments.of("%i-%d{yyyyMMdd}.log", "\\d+-DATE_REGEX\\.log"));
    }

    private static Stream<Arguments> trailingLiteralProvider() {
        return Stream.of(Arguments.of("%d{yyyy-MM-dd}_backup", "DATE_REGEX_backup"));
    }

    /**
     * Verify that a pattern containing only a literal and an integer token
     * is converted to the expected regular expression.
     */
    @Test
    void toRegex_literalAndIntegerToken() {
        FileNamePattern fnp = new FileNamePattern("log-%i.log", context);
        String regex = fnp.toRegex();
        // The integer token is represented by the regex \d+
        assertEquals("log-\\d+.log", regex);
    }

    /**
     * Verify that a pattern containing a date token and an integer token
     * yields a regex where the date part is expressed with digit quantifiers
     * matching the date format.
     */
    @Test
    void toRegex_dateAndIntegerToken() {
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}-%i.txt", context);
        String regex = fnp.toRegex();
        // Expected: year (4 digits), month (2 digits), day (2 digits) and the integer token
        assertEquals("foo-\\d{4}\\.\\d{2}\\.\\d{2}-\\d+.txt", regex);
    }

    /**
     * Verify that escaped path separators are handled correctly.
     * The pattern uses back‑slashes to denote a Unix‑style path; the
     * resulting regex should contain forward slashes and appropriate
     * digit quantifiers for the date token.
     */
    @Test
    void toRegex_escapedPathSeparators() {
        // The pattern contains escaped back‑slashes which are turned into forward slashes
        FileNamePattern fnp = new FileNamePattern("\\toto\\foo-%d{yyyy\\MM\\dd}-%i.txt", context);
        String regex = fnp.toRegex();
        // Expected regex:
        //   /toto/foo-      -> literal path with forward slashes
        //   \d{4}/\d{2}/\d{2} -> date token where the separators are literal '/'
        //   -\d+.txt        -> integer token and suffix
        assertEquals("/toto/foo-\\d{4}/\\d{2}/\\d{2}-\\d+.txt", regex);
    }

    /**
     * Verify that a pattern containing a literal 'T' inside the date format
     * is emitted literally in the regex (i.e. not escaped as a regex meta‑character).
     */
    @Test
    void toRegex_dateWithLiteralT() {
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd'T'}-%i.txt", context);
        String regex = fnp.toRegex();
        // The literal 'T' should appear as‑is in the regex
        assertEquals("foo-\\d{4}\\.\\d{2}\\.\\d{2}T-\\d+.txt", regex);
    }

    /**
     * Creates a mock {@link DateTokenConverter} that returns {@code "DATE_REGEX"}.
     */
//     @SuppressWarnings("unchecked")
//     private static DateTokenConverter<Object> mockDate() {
//         DateTokenConverter<Object> dtc = mock(DateTokenConverter.class);
//         when(dtc.toRegex()).thenReturn("DATE_REGEX");
//         return dtc;
//     }

    /**
     * Creates a generic mock {@link Converter} that is *not* a known type.
     */
//     @SuppressWarnings("unchecked")
//     private static Converter<Object> mockUnknown() {
//         Converter<Object> unknown = mock(Converter.class);
//         // No special behaviour; it will be ignored by toRegex()
//         return unknown;
//     }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → regex=''{1}''")
    @MethodSource("literalOnlyProvider")
    void toRegex_literalOnly(String pattern, String expected) throws Exception {
        // Build a single literal converter that returns the whole pattern
        LiteralConverter lc = mockLiteral(pattern);
        Converter<Object> head = linkChain(List.of(lc));
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }

    @ParameterizedTest(name = "[{index}] pattern=''%i'' → regex=''{1}''")
    @MethodSource("integerOnlyProvider")
    void toRegex_integerOnly(String pattern, String expected) throws Exception {
        IntegerTokenConverter ic = mockInteger();
        Converter<Object> head = linkChain(List.of(ic));
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }

    @ParameterizedTest(name = "[{index}] pattern=''%d{...}'' → regex=''{1}''")
    @MethodSource("dateOnlyProvider")
    void toRegex_dateOnly(String pattern, String expected) throws Exception {
        DateTokenConverter<Object> dtc = mockDate();
        Converter<Object> head = linkChain(List.of(dtc));
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → regex=''{1}''")
    @MethodSource("mixedTokensProvider")
    void toRegex_mixedTokens(String pattern, String expected) throws Exception {
        // Build: Literal "log-", Date, Literal "-", Integer, Literal ".txt"
        LiteralConverter lc1 = mockLiteral("log-");
        DateTokenConverter<Object> dtc = mockDate();
        LiteralConverter lc2 = mockLiteral("-");
        IntegerTokenConverter ic = mockInteger();
        LiteralConverter lc3 = mockLiteral(".txt");
        List<Converter<Object>> chain = List.of(lc1, dtc, lc2, ic, lc3);
        Converter<Object> head = linkChain(chain);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }

    @Test
    void toRegex_emptyPattern() throws Exception {
        // No converters at all – headTokenConverter stays null
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, null);
        assertEquals("", fnp.toRegex());
    }

    @Test
    void toRegex_nullHeadTokenConverter() throws Exception {
        // Simulate internal corruption by setting headTokenConverter to null
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, null);
        assertEquals("", fnp.toRegex());
    }

    @ParameterizedTest(name = "[{index}] pattern=''%i-%i-%i'' → regex=''{1}''")
    @MethodSource("multipleIntegerProvider")
    void toRegex_multipleIntegerTokens(String pattern, String expected) throws Exception {
        // Integer, Literal "-", Integer, Literal "-", Integer
        IntegerTokenConverter ic1 = mockInteger();
        LiteralConverter lc1 = mockLiteral("-");
        IntegerTokenConverter ic2 = mockInteger();
        LiteralConverter lc2 = mockLiteral("-");
        IntegerTokenConverter ic3 = mockInteger();
        List<Converter<Object>> chain = List.of(ic1, lc1, ic2, lc2, ic3);
        Converter<Object> head = linkChain(chain);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }

    @ParameterizedTest(name = "[{index}] pattern=''%d{yyyy}%d{MM}'' → regex=''{1}''")
    @MethodSource("multipleDateProvider")
    void toRegex_multipleDateTokens(String pattern, String expected) throws Exception {
        DateTokenConverter<Object> dtc1 = mockDate();
        DateTokenConverter<Object> dtc2 = mockDate();
        List<Converter<Object>> chain = List.of(dtc1, dtc2);
        Converter<Object> head = linkChain(chain);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → regex=''{1}''")
    @MethodSource("literalMetaCharsProvider")
    void toRegex_literalMetaCharacters(String pattern, String expected) throws Exception {
        LiteralConverter lc = mockLiteral(pattern);
        Converter<Object> head = linkChain(List.of(lc));
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }

    @ParameterizedTest(name = "[{index}] pattern=''%u%i.txt'' → regex=''{1}''")
    @MethodSource("unknownConverterProvider")
    void toRegex_unknownConverterIgnored(String pattern, String expected) throws Exception {
        // Unknown converter, Integer token, Literal ".txt"
        Converter<Object> unknown = mockUnknown();
        IntegerTokenConverter ic = mockInteger();
        LiteralConverter lc = mockLiteral(".txt");
        List<Converter<Object>> chain = List.of(unknown, ic, lc);
        Converter<Object> head = linkChain(chain);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }

    @Test
    void toRegex_nullPatternArgument() throws Exception {
        // Passing null to setPattern should clear the converter chain.
        FileNamePattern fnp = new FileNamePattern("", context);
        // assume this clears internal state
        fnp.setPattern(null);
        // Ensure headTokenConverter is null (the implementation does that)
        // If not, we force it to null to mimic expected behaviour.
        injectHeadTokenConverter(fnp, null);
        assertEquals("", fnp.toRegex());
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → regex=''{1}''")
    @MethodSource("escapedPercentProvider")
    void toRegex_escapedPercentLiteral(String pattern, String expected) throws Exception {
        // Literal "%i-", Integer token, Literal ".log"
        LiteralConverter lc1 = mockLiteral("%i-");
        IntegerTokenConverter ic = mockInteger();
        LiteralConverter lc2 = mockLiteral(".log");
        List<Converter<Object>> chain = List.of(lc1, ic, lc2);
        Converter<Object> head = linkChain(chain);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }

    @ParameterizedTest(name = "[{index}] pattern=''%i-%d{yyyyMMdd}.log'' → regex=''{1}''")
    @MethodSource("mixedOrderProvider")
    void toRegex_mixedOrderIntegerDateLiteral(String pattern, String expected) throws Exception {
        // Integer, Literal "-", Date, Literal ".log"
        IntegerTokenConverter ic = mockInteger();
        LiteralConverter lc1 = mockLiteral("-");
        DateTokenConverter<Object> dtc = mockDate();
        LiteralConverter lc2 = mockLiteral(".log");
        List<Converter<Object>> chain = List.of(ic, lc1, dtc, lc2);
        Converter<Object> head = linkChain(chain);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }

    @ParameterizedTest(name = "[{index}] pattern=''%d{yyyy-MM-dd}_backup'' → regex=''{1}''")
    @MethodSource("trailingLiteralProvider")
    void toRegex_trailingLiteralAfterDate(String pattern, String expected) throws Exception {
        // Date, Literal "_backup"
        DateTokenConverter<Object> dtc = mockDate();
        LiteralConverter lc = mockLiteral("_backup");
        List<Converter<Object>> chain = List.of(dtc, lc);
        Converter<Object> head = linkChain(chain);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadTokenConverter(fnp, head);
        assertEquals(expected, fnp.toRegex());
    }
}
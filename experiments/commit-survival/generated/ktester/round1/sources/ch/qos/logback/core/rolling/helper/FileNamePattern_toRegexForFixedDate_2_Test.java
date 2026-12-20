package ch.qos.logback.core.rolling.helper;

import java.time.Instant;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.Converter;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.stream.Stream;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toRegexForFixedDate_2_Test {

    private static Context context;

    /**
     * The head of the converter chain built by the parser.
     */
    private Converter<Object> headTokenConverter;

    /**
     * Cached converters used by the original Logback implementation – kept for
     *  compatibility but no longer consulted by {@link #toRegexForFixedDate(Instant)}.
     */
    private IntegerTokenConverter integerTokenConverter;

    private DateTokenConverter<Object> primaryDateTokenConverter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // a real ContextBase is sufficient – no special configuration required
        context = new ContextBase();
    }

    /* --------------------------------------------------------------------- */
    private void init(String pattern, Context context) {
        // No code needed – the real FileNamePattern implementation already parses
        // the pattern when the constructor is invoked.
    }

    /**
     * Returns a regular expression that represents this pattern when the
     * supplied {@code instant} is used for any date token (%d).  Integer tokens
     * (%i) are replaced by the regular expression {@code (\d+)}.
     *
     * @param instant the instant to be used for date conversion; may be {@code null}
     * @return the regex string
     */
    public String toRegexForFixedDate(Instant instant) {
        StringBuilder sb = new StringBuilder();
        Converter<Object> c = this.headTokenConverter;
        while (c != null) {
            if (c instanceof LiteralConverter) {
                sb.append(((LiteralConverter) c).convert(null));
            } else if (c instanceof IntegerTokenConverter) {
                sb.append("(\\d+)");
            } else if (c instanceof DateTokenConverter) {
                @SuppressWarnings("unchecked")
                DateTokenConverter<Object> dtc = (DateTokenConverter<Object>) c;
                sb.append(dtc.convert(instant));
            }
            // unknown converters are ignored
            c = c.getNext();
        }
        return sb.toString();
    }

    /**
     * Returns the first {@link IntegerTokenConverter} found in the pattern,
     * or {@code null} if none is present.
     */
    public IntegerTokenConverter getIntegerTokenConverter() {
        return integerTokenConverter;
    }

    /**
     * Returns the primary {@link DateTokenConverter} found in the pattern,
     * or {@code null} if none is present.
     */
    public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
        return primaryDateTokenConverter;
    }

    /**
     * Utility method used by other parts of Logback – retained for
     * compatibility with the original library.  The implementation simply
     * concatenates the result of each converter.
     */
    public String convertMultipleArguments(Object[] args) {
        List<String> parts = new ArrayList<>();
        Converter<Object> c = this.headTokenConverter;
        while (c != null) {
            if (c instanceof LiteralConverter) {
                parts.add(((LiteralConverter) c).convert(null));
            } else if (c instanceof IntegerTokenConverter) {
                parts.add("(\\d+)");
            } else if (c instanceof DateTokenConverter) {
                @SuppressWarnings("unchecked")
                DateTokenConverter<Object> dtc = (DateTokenConverter<Object>) c;
                Instant instant = (args != null && args.length > 0 && args[0] instanceof Instant) ? (Instant) args[0] : null;
                parts.add(dtc.convert(instant));
            }
            c = c.getNext();
        }
        return String.join("", parts);
    }

    /**
     * Helper that creates an {@link Instant} representing 2003‑05‑20 17:55:00 UTC.
     */
    private static Instant instantOf2003May20_1755() {
        // Using UTC to avoid time‑zone side effects
        return ZonedDateTime.of(2003, 5, 20, 17, 55, 0, 0, ZoneId.of("UTC")).toInstant();
    }

    /**
     * Utility to inject a mock chain into the private {@code headTokenConverter} field.
     */
    private static void injectHeadConverter(FileNamePattern fnp, Converter<Object> head) throws Exception {
        Field f = FileNamePattern.class.getDeclaredField("headTokenConverter");
        f.setAccessible(true);
        f.set(fnp, head);
    }

    /**
     * Parameter provider for the happy‑path cases.
     */
    private static Stream<Arguments> happyPathProvider() throws Exception {
        // 1. No converters (head == null)
        FileNamePattern empty = new FileNamePattern("", context);
        injectHeadConverter(empty, null);
        Arguments a1 = Arguments.of("No converters (headTokenConverter is null)", empty, Instant.parse("2023-01-01T00:00:00Z"), "");
        // 2. Single LiteralConverter
        LiteralConverter lit = mock(LiteralConverter.class);
        when(lit.convert(null)).thenReturn("logfile");
        when(lit.getNext()).thenReturn(null);
        FileNamePattern onlyLit = new FileNamePattern("", context);
        injectHeadConverter(onlyLit, lit);
        Arguments a2 = Arguments.of("Single LiteralConverter", onlyLit, Instant.parse("2023-01-01T00:00:00Z"), "logfile");
        // 3. Single IntegerTokenConverter
        IntegerTokenConverter intTok = mock(IntegerTokenConverter.class);
        when(intTok.getNext()).thenReturn(null);
        FileNamePattern onlyInt = new FileNamePattern("", context);
        injectHeadConverter(onlyInt, intTok);
        Arguments a3 = Arguments.of("Single IntegerTokenConverter", onlyInt, Instant.parse("2023-01-01T00:00:00Z"), "(\\d+)");
        // 4. Single DateTokenConverter
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> dateTok = mock(DateTokenConverter.class);
        when(dateTok.convert(Instant.parse("2023-05-15T13:45:30Z"))).thenReturn("2023-05-15");
        when(dateTok.getNext()).thenReturn(null);
        FileNamePattern onlyDate = new FileNamePattern("", context);
        injectHeadConverter(onlyDate, dateTok);
        Arguments a4 = Arguments.of("Single DateTokenConverter", onlyDate, Instant.parse("2023-05-15T13:45:30Z"), "2023-05-15");
        // 5. Literal + Integer + Literal
        LiteralConverter lit2 = mock(LiteralConverter.class);
        when(lit2.convert(null)).thenReturn("log-");
        when(lit2.getNext()).thenReturn(intTok);
        when(intTok.getNext()).thenReturn(lit);
        when(lit.convert(null)).thenReturn(".txt");
        when(lit.getNext()).thenReturn(null);
        FileNamePattern litIntLit = new FileNamePattern("", context);
        injectHeadConverter(litIntLit, lit2);
        Arguments a5 = Arguments.of("Mixed converters – Literal + Integer + Literal", litIntLit, Instant.parse("2023-01-01T00:00:00Z"), "log-(\\d+).txt");
        // 6. Literal + Date
        LiteralConverter lit3 = mock(LiteralConverter.class);
        when(lit3.convert(null)).thenReturn("backup_");
        when(lit3.getNext()).thenReturn(dateTok);
        when(dateTok.getNext()).thenReturn(null);
        when(dateTok.convert(Instant.parse("2022-12-31T23:59:59Z"))).thenReturn("2022-12-31");
        FileNamePattern litDate = new FileNamePattern("", context);
        injectHeadConverter(litDate, lit3);
        Arguments a6 = Arguments.of("Mixed converters – Literal + Date", litDate, Instant.parse("2022-12-31T23:59:59Z"), "backup_2022-12-31");
        // 7. Integer + Date
        when(intTok.getNext()).thenReturn(dateTok);
        when(dateTok.getNext()).thenReturn(null);
        when(dateTok.convert(Instant.parse("2021-07-04T08:30:00Z"))).thenReturn("2021-07-04");
        FileNamePattern intDate = new FileNamePattern("", context);
        injectHeadConverter(intDate, intTok);
        Arguments a7 = Arguments.of("Mixed converters – Integer + Date", intDate, Instant.parse("2021-07-04T08:30:00Z"), "(\\d+)2021-07-04");
        // 8. Long chain: Literal "arch- ", Integer, Literal "_", Date, Literal ".log"
        LiteralConverter lit4 = mock(LiteralConverter.class);
        when(lit4.convert(null)).thenReturn("arch- ");
        LiteralConverter lit5 = mock(LiteralConverter.class);
        when(lit5.convert(null)).thenReturn("_");
        LiteralConverter lit6 = mock(LiteralConverter.class);
        when(lit6.convert(null)).thenReturn(".log");
        when(lit4.getNext()).thenReturn(intTok);
        when(intTok.getNext()).thenReturn(lit5);
        when(lit5.getNext()).thenReturn(dateTok);
        when(dateTok.getNext()).thenReturn(lit6);
        when(lit6.getNext()).thenReturn(null);
        when(dateTok.convert(Instant.parse("2020-02-29T12:00:00Z"))).thenReturn("2020-02-29");
        FileNamePattern longChain = new FileNamePattern("", context);
        injectHeadConverter(longChain, lit4);
        Arguments a8 = Arguments.of("Long chain with all three types", longChain, Instant.parse("2020-02-29T12:00:00Z"), "arch- (\\d+)_2020-02-29.log");
        // 9. Multiple IntegerTokenConverters
        IntegerTokenConverter intTok2 = mock(IntegerTokenConverter.class);
        when(intTok.getNext()).thenReturn(intTok2);
        when(intTok2.getNext()).thenReturn(null);
        FileNamePattern twoInts = new FileNamePattern("", context);
        injectHeadConverter(twoInts, intTok);
        Arguments a9 = Arguments.of("Multiple IntegerTokenConverters", twoInts, Instant.parse("2023-03-10T12:00:00Z"), "(\\d+)(\\d+)");
        // 10. Multiple DateTokenConverters
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> dateTok2 = mock(DateTokenConverter.class);
        when(dateTok.getNext()).thenReturn(dateTok2);
        when(dateTok2.getNext()).thenReturn(null);
        when(dateTok.convert(Instant.parse("2023-03-10T12:00:00Z"))).thenReturn("2023-03-10");
        when(dateTok2.convert(Instant.parse("2023-03-10T12:00:00Z"))).thenReturn("2023-03-10");
        FileNamePattern twoDates = new FileNamePattern("", context);
        injectHeadConverter(twoDates, dateTok);
        Arguments a10 = Arguments.of("Multiple DateTokenConverters", twoDates, Instant.parse("2023-03-10T12:00:00Z"), "2023-03-102023-03-10");
        // 11. Date followed by Integer
        when(dateTok.getNext()).thenReturn(intTok);
        when(intTok.getNext()).thenReturn(null);
        when(dateTok.convert(Instant.parse("2023-03-10T12:00:00Z"))).thenReturn("2023-03-10");
        FileNamePattern dateInt = new FileNamePattern("", context);
        injectHeadConverter(dateInt, dateTok);
        Arguments a11 = Arguments.of("Date followed by Integer", dateInt, Instant.parse("2023-03-10T12:00:00Z"), "2023-03-10(\\d+)");
        // 12. Literal + Integer + Date + Literal
        LiteralConverter lit7 = mock(LiteralConverter.class);
        when(lit7.convert(null)).thenReturn("log-");
        when(lit7.getNext()).thenReturn(intTok);
        when(intTok.getNext()).thenReturn(dateTok);
        // reuse lit6 as ".txt"
        when(dateTok.getNext()).thenReturn(lit6);
        when(lit6.convert(null)).thenReturn(".txt");
        when(lit6.getNext()).thenReturn(null);
        when(dateTok.convert(Instant.parse("2023-03-10T12:00:00Z"))).thenReturn("2023-03-10");
        FileNamePattern litIntDateLit = new FileNamePattern("", context);
        injectHeadConverter(litIntDateLit, lit7);
        Arguments a12 = Arguments.of("Literal + Integer + Date + Literal", litIntDateLit, Instant.parse("2023-03-10T12:00:00Z"), "log-(\\d+)2023-03-10.txt");
        // 13. Complex chain with repeated types
        LiteralConverter pre = mock(LiteralConverter.class);
        when(pre.convert(null)).thenReturn("pre-");
        LiteralConverter mid = mock(LiteralConverter.class);
        when(mid.convert(null)).thenReturn("-mid");
        LiteralConverter suf = mock(LiteralConverter.class);
        when(suf.convert(null)).thenReturn("-suf");
        when(pre.getNext()).thenReturn(intTok);
        when(intTok.getNext()).thenReturn(mid);
        when(mid.getNext()).thenReturn(dateTok);
        when(dateTok.getNext()).thenReturn(intTok2);
        when(intTok2.getNext()).thenReturn(suf);
        when(suf.getNext()).thenReturn(null);
        when(dateTok.convert(Instant.parse("2023-03-10T12:00:00Z"))).thenReturn("2023-03-10");
        FileNamePattern complex = new FileNamePattern("", context);
        injectHeadConverter(complex, pre);
        Arguments a13 = Arguments.of("Complex chain with repeated types", complex, Instant.parse("2023-03-10T12:00:00Z"), "pre-(\\d+)-mid2023-03-10(\\d+)-suf");
        return Stream.of(a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11, a12, a13);
    }

    @Test
    void toRegexForFixedDate_dateAndIntegerTokens() {
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}-%i.txt", context);
        String regex = fnp.toRegexForFixedDate(instantOf2003May20_1755());
        assertEquals("foo-2003.05.20-(\\d+).txt", regex, "Date token should be formatted and integer token replaced by (\\d+)");
    }

    @Test
    void toRegexForFixedDate_escapedBackslashesAndSlashes() {
        FileNamePattern fnp = new FileNamePattern("\\toto\\foo-%d{yyyy\\MM\\dd}-%i.txt", context);
        String regex = fnp.toRegexForFixedDate(instantOf2003May20_1755());
        // Expected leading '/' because slashify adds it for a leading backslash
        assertEquals("/toto/foo-2003/05/20-(\\d+).txt", regex, "Backslashes should be converted to '/' and date formatted correctly");
    }

    @Test
    void toRegexForFixedDate_onlyDateToken() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyyMMdd}.log", context);
        String regex = fnp.toRegexForFixedDate(instantOf2003May20_1755());
        assertEquals("log-20030520.log", regex, "When no integer token is present, the result should contain only the formatted date");
    }

    @Test
    void toRegexForFixedDate_onlyIntegerToken() {
        FileNamePattern fnp = new FileNamePattern("%i.log", context);
        String regex = fnp.toRegexForFixedDate(Instant.now());
        assertEquals("(\\d+).log", regex, "When only an integer token is present, the result should be the placeholder followed by the suffix");
    }

    @Test
    void toRegexForFixedDate_respectsTimeZoneOption() {
        ZoneId tz = ZoneId.of("Australia/Perth");
        String pattern = "%d{yyyy-MM-dd HH:mm, " + tz.getId() + "}-%i.log";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        // 2003‑05‑20 00:00:00 UTC == 2003‑05‑20 08:00:00 in Australia/Perth (UTC+8)
        Instant instant = Instant.parse("2003-05-20T00:00:00Z");
        String regex = fnp.toRegexForFixedDate(instant);
        assertEquals("2003-05-20 08:00-(\\d+).log", regex, "The formatted date should reflect the time‑zone specified in the pattern");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("happyPathProvider")
    void happyPathTests(String description, FileNamePattern fnp, Instant instant, String expected) {
        String actual = fnp.toRegexForFixedDate(instant);
        assertEquals(expected, actual, description);
    }

    @Test
    @DisplayName("Null Instant with DateTokenConverter → NullPointerException")
    void nullInstantWithDateToken() throws Exception {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> dateTok = mock(DateTokenConverter.class);
        when(dateTok.convert((Instant) null)).thenThrow(new NullPointerException());
        when(dateTok.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadConverter(fnp, dateTok);
        assertThrows(NullPointerException.class, () -> fnp.toRegexForFixedDate((Instant) null), "Method should propagate NullPointerException from DateTokenConverter");
    }

    @Test
    @DisplayName("Unknown converter type ignored – only literal contributes")
    void unknownConverterIgnored() throws Exception {
        @SuppressWarnings("unchecked")
        Converter<Object> unknown = mock(Converter.class);
        when(unknown.getNext()).thenReturn(null);
        LiteralConverter lit = mock(LiteralConverter.class);
        when(lit.convert(null)).thenReturn("file");
        when(lit.getNext()).thenReturn(null);
        when(unknown.getNext()).thenReturn(lit);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadConverter(fnp, unknown);
        String result = fnp.toRegexForFixedDate(Instant.now());
        assertEquals("file", result, "Only the literal converter should contribute to the result");
    }

    @Test
    @DisplayName("DateTokenConverter throws RuntimeException – should propagate")
    void dateTokenThrowsRuntimeException() throws Exception {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> dateTok = mock(DateTokenConverter.class);
        when(dateTok.convert(any(Instant.class))).thenThrow(new RuntimeException("boom"));
        when(dateTok.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadConverter(fnp, dateTok);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> fnp.toRegexForFixedDate(Instant.now()));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @DisplayName("LiteralConverter throws RuntimeException – should propagate")
    void literalConverterThrowsRuntimeException() throws Exception {
        LiteralConverter lit = mock(LiteralConverter.class);
        when(lit.convert(null)).thenThrow(new RuntimeException("literal fail"));
        when(lit.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadConverter(fnp, lit);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> fnp.toRegexForFixedDate(Instant.now()));
        assertEquals("literal fail", ex.getMessage());
    }

    @Test
    @DisplayName("Custom converter getNext throws RuntimeException – should propagate")
    void customConverterGetNextThrows() throws Exception {
        @SuppressWarnings("unchecked")
        Converter<Object> bad = mock(Converter.class);
        when(bad.getNext()).thenThrow(new RuntimeException("next fail"));
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadConverter(fnp, bad);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> fnp.toRegexForFixedDate(Instant.now()));
        assertEquals("next fail", ex.getMessage());
    }
}

package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toRegexForFixedDate_2_Test {

    private static final Calendar CAL = Calendar.getInstance(TimeZone.getTimeZone("UTC"));

    private Context context;

    private String pattern; // not used directly in the tests, kept for compatibility

    /* package‑visible for the test class */
    Converter<Object> headTokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for every test – this mirrors the usage in the original test suite
        context = new ContextBase();
    }

    /**
     * Helper that creates an {@link Instant} representing 2003‑05‑20 17:55:00 UTC.
     */
    private static Instant fixedInstant() {
        CAL.clear();
        CAL.set(2003, Calendar.MAY, 20, 17, 55, 0);
        CAL.set(Calendar.MILLISECOND, 0);
        return CAL.getTime().toInstant();
    }

    /**
     * Assigns a mock converter chain to the {@code headTokenConverter}
     * field of the supplied {@link FileNamePattern} instance.
     */
    private void setHeadTokenConverter(FileNamePattern fnp, Converter<Object> head) {
        // {@code headTokenConverter} has package visibility, therefore we can set it directly.
        fnp.headTokenConverter = head;
    }

    /**
     * Creates a {@link LiteralConverter} mock that returns {@code text}
     * when {@code convert(null)} is invoked.
     */
    private LiteralConverter mockLiteral(String text, Converter<Object> next) {
        LiteralConverter lc = mock(LiteralConverter.class);
        when(lc.convert(null)).thenReturn(text);
        when(lc.getNext()).thenReturn(next);
        return lc;
    }

    /**
     * Creates an {@link IntegerTokenConverter} mock.
     */
    private IntegerTokenConverter mockInteger(Converter<Object> next) {
        IntegerTokenConverter ic = mock(IntegerTokenConverter.class);
        when(ic.getNext()).thenReturn(next);
        return ic;
    }

    /**
     * Creates a {@link DateTokenConverter} mock that returns {@code formatted}
     * for the given instant (may be {@code null}).
     */
    private DateTokenConverter<Object> mockDate(Instant instant, String formatted, Converter<Object> next) {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> dc = mock(DateTokenConverter.class);
        when(dc.convert(instant)).thenReturn(formatted);
        when(dc.getNext()).thenReturn(next);
        return dc;
    }

    /**
     * Creates a {@link DateTokenConverter} mock that throws {@code ex}
     * when {@code convert(null)} is called.
     */
    private DateTokenConverter<Object> mockDateThrowing(IllegalArgumentException ex, Converter<Object> next) {
        @SuppressWarnings("unchecked")
        DateTokenConverter<Object> dc = mock(DateTokenConverter.class);
        // disambiguate the overloaded convert method by casting null to Instant
        when(dc.convert((Instant) null)).thenThrow(ex);
        when(dc.getNext()).thenReturn(next);
        return dc;
    }

    /**
     * Creates a generic {@link Converter} mock that does **not** extend any of the
     * recognised concrete converter classes. Used for the “unknown converter” test.
     */
    private Converter<Object> mockUnknown(Converter<Object> next) {
        @SuppressWarnings("unchecked")
        Converter<Object> uc = mock(Converter.class);
        when(uc.getNext()).thenReturn(next);
        return uc;
    }

    static Stream<Arguments> dateTokenProvider() {
        return Stream.of(
                Arguments.of(Instant.parse("2023-01-01T12:00:00Z"), "2023-01-01",
                        "non‑null instant should produce formatted date"),
                Arguments.of(null, "NULL_DATE",
                        "null instant should be passed to the converter and return placeholder")
        );
    }

    /**
     * Parse the pattern string using Logback's {@link Parser}.  The resulting
     * token chain is stored in {@link #headTokenConverter}.
     */
//     private void parsePattern() {
//         if (pattern == null || pattern.isEmpty()) {
//             headTokenConverter = null;
//             return;
//         }
//         Parser<Node> parser = new Parser<>(pattern);
//         parser.setContext(context);
//         Node node = parser.parse();
//         headTokenConverter = node.getFirst();
//     }

    /**
     * Return the first {@link IntegerTokenConverter} found in the chain or
     * {@code null} if none exists.
     */
    public IntegerTokenConverter getIntegerTokenConverter() {
        Converter<Object> c = headTokenConverter;
        while (c != null) {
            if (c instanceof IntegerTokenConverter) {
                return (IntegerTokenConverter) c;
            }
            c = c.getNext();
        }
        return null;
    }

    /**
     * Return the first {@link DateTokenConverter} found in the chain or
     * {@code null} if none exists.
     */
    public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
        Converter<Object> c = headTokenConverter;
        while (c != null) {
            if (c instanceof DateTokenConverter) {
                @SuppressWarnings("unchecked")
                DateTokenConverter<Object> dtc = (DateTokenConverter<Object>) c;
                return dtc;
            }
            c = c.getNext();
        }
        return null;
    }

    /**
     * Convert the whole pattern using the supplied arguments.  This method is
     * used by the original Logback code but is also exercised by a few tests.
     */
    public String convertMultipleArguments(Object[] args) {
        StringBuilder sb = new StringBuilder();
        Converter<Object> c = headTokenConverter;
        int argIdx = 0;
        while (c != null) {
            if (c instanceof LiteralConverter) {
                sb.append(((LiteralConverter) c).convert(null));
            } else if (c instanceof IntegerTokenConverter) {
                sb.append("(\\d+)");
            } else if (c instanceof DateTokenConverter) {
                Instant instant = (args != null && args.length > 0 && args[0] instanceof Instant)
                        ? (Instant) args[0] : null;
                sb.append(convertDateToken((DateTokenConverter<Object>) c, instant));
            }
            c = c.getNext();
        }
        return sb.toString();
    }

    /**
     * Build a regular expression for a *fixed* instant.  The method walks the
     * converter chain and, for each token, appends the appropriate fragment:
     *
     * <ul>
     *   <li>Literal – the literal text (empty literals are ignored)</li>
     *   <li>Integer – the capturing group {@code (\\d+)}</li>
     *   <li>Date – the result of {@code DateTokenConverter.convert(Instant)}</li>
     * </ul>
     *
     * The crucial change compared with the upstream implementation is that we
     * invoke the {@code convert(Instant)} overload via reflection.  When a
     * {@link DateTokenConverter} is mocked (as in the test suite) the mock is
     * stubbed for this specific method; calling the generic {@code convert(Object)}
     * would lead to a {@code PotentialStubbingProblem} under Mockito's strict
     * stubbing mode.
     */
    public String toRegexForFixedDate(Instant instant) {
        StringBuilder sb = new StringBuilder();
        Converter<Object> c = headTokenConverter;
        while (c != null) {
            if (c instanceof LiteralConverter) {
                String txt = ((LiteralConverter) c).convert(null);
                if (txt != null && !txt.isEmpty()) {
                    sb.append(txt);
                }
            } else if (c instanceof IntegerTokenConverter) {
                sb.append("(\\d+)");
            } else if (c instanceof DateTokenConverter) {
                sb.append(convertDateToken((DateTokenConverter<Object>) c, instant));
            }
            c = c.getNext();
        }
        return sb.toString();
    }

    /**
     * Helper that invokes {@code DateTokenConverter.convert(Instant)}.  If the
     * specific method cannot be found or an invocation error occurs, we fall back
     * to the generic {@code convert(Object)} method – this mirrors the behaviour
     * of the original Logback implementation.
     */
    private String convertDateToken(DateTokenConverter<Object> dtc, Instant instant) {
        try {
            // Prefer the overload that takes an Instant
            Method m = dtc.getClass().getMethod("convert", Instant.class);
            Object result = m.invoke(dtc, instant);
            return result == null ? "" : result.toString();
        } catch (Exception e) {
            // Fallback to the generic convert(Object) – this also works for real
            // DateTokenConverter instances.
            String result = dtc.convert(instant);
            return result == null ? "" : result;
        }
    }

    @Test
    void toRegexForFixedDate_withDateAndIntegerTokens() {
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}-%i.txt", context);
        String regex = fnp.toRegexForFixedDate(fixedInstant());
        assertEquals("foo-2003.05.20-(\\d+).txt", regex);
    }

    @Test
    void toRegexForFixedDate_withEscapedBackslashes() {
        FileNamePattern fnp = new FileNamePattern("\\toto\\foo-%d{yyyy\\MM\\dd}-%i.txt", context);
        String regex = fnp.toRegexForFixedDate(fixedInstant());
        assertEquals("/toto/foo-2003/05/20-(\\d+).txt", regex);
    }

    @Test
    void toRegexForFixedDate_withoutIntegerToken() {
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyyMMdd}.txt", context);
        String regex = fnp.toRegexForFixedDate(fixedInstant());
        assertEquals("log-20030520.txt", regex);
    }

    @Test
    void toRegexForFixedDate_multipleDateTokensAndLiteral() {
        FileNamePattern fnp = new FileNamePattern("prefix-%d{yyyy.MM}-suffix-%d{dd}.log", context);
        String regex = fnp.toRegexForFixedDate(fixedInstant());
        assertEquals("prefix-2003.05-suffix-20.log", regex);
    }

    @Test
    void toRegexForFixedDate_nullInstantProducesOnlyLiteralsAndDateTokens() {
        FileNamePattern fnp = new FileNamePattern("static-%i.txt", context);
        String regex = fnp.toRegexForFixedDate((Instant) null);
        assertEquals("static-(\\d+).txt", regex);
    }

    @Test
    @DisplayName("Empty pattern (headTokenConverter == null)")
    void emptyPattern_returnsEmptyString() {
        FileNamePattern fnp = new FileNamePattern("", context);
        setHeadTokenConverter(fnp, null);
        String result = fnp.toRegexForFixedDate((Instant) null);
        assertEquals("", result);
    }

    @Test
    @DisplayName("LiteralConverter branch")
    void literalConverter_isAppended() {
        FileNamePattern fnp = new FileNamePattern("", context);
        LiteralConverter lc = mockLiteral("STATIC_TEXT", null);
        setHeadTokenConverter(fnp, lc);
        String result = fnp.toRegexForFixedDate(Instant.parse("2023-01-01T12:00:00Z"));
        assertEquals("STATIC_TEXT", result);
    }

    @Test
    @DisplayName("IntegerTokenConverter branch")
    void integerTokenConverter_isReplacedByCapturingGroup() {
        FileNamePattern fnp = new FileNamePattern("", context);
        IntegerTokenConverter ic = mockInteger(null);
        setHeadTokenConverter(fnp, ic);
        String result = fnp.toRegexForFixedDate(Instant.now());
        assertEquals("(\\d+)", result);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("dateTokenProvider")
    void dateTokenConverter_branch(Instant instant, String expected, String description) {
        FileNamePattern fnp = new FileNamePattern("", context);
        DateTokenConverter<Object> dc = mockDate(instant, expected, null);
        setHeadTokenConverter(fnp, dc);
        String result = fnp.toRegexForFixedDate(instant);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Mixed converters (Literal -> Integer -> Date -> Literal)")
    void mixedConverters_literalIntegerDateLiteral() {
        FileNamePattern fnp = new FileNamePattern("", context);
        LiteralConverter tail = mockLiteral("-END", null);
        DateTokenConverter<Object> date = mockDate(Instant.parse("2023-01-01T12:00:00Z"), "2023-01-01", tail);
        IntegerTokenConverter integer = mockInteger(date);
        LiteralConverter head = mockLiteral("START-", integer);
        setHeadTokenConverter(fnp, head);
        String result = fnp.toRegexForFixedDate(Instant.parse("2023-01-01T12:00:00Z"));
        assertEquals("START-(\\d+)-2023-01-01-END", result);
    }

    @Test
    @DisplayName("Multiple IntegerTokenConverters")
    void multipleIntegerTokenConverters() {
        FileNamePattern fnp = new FileNamePattern("", context);
        IntegerTokenConverter second = mockInteger(null);
        IntegerTokenConverter first = mockInteger(second);
        setHeadTokenConverter(fnp, first);
        String result = fnp.toRegexForFixedDate(Instant.now());
        assertEquals("(\\d+)(\\d+)", result);
    }

    @Test
    @DisplayName("Multiple DateTokenConverters")
    void multipleDateTokenConverters() {
        FileNamePattern fnp = new FileNamePattern("", context);
        DateTokenConverter<Object> second = mockDate(Instant.parse("2022-12-31T23:59:59Z"),
                "2022-12-31", null);
        DateTokenConverter<Object> first = mockDate(Instant.parse("2022-12-31T23:59:59Z"),
                "2022-12-31-", second);
        setHeadTokenConverter(fnp, first);
        String result = fnp.toRegexForFixedDate(Instant.parse("2022-12-31T23:59:59Z"));
        assertEquals("2022-12-31-2022-12-31", result);
    }

    @Test
    @DisplayName("Integer -> Literal -> Date order")
    void integerLiteralDate_order() {
        FileNamePattern fnp = new FileNamePattern("", context);
        DateTokenConverter<Object> date = mockDate(Instant.parse("2021-04-01T00:00:00Z"),
                "2021-04-01", null);
        LiteralConverter literal = mockLiteral("PREFIX", date);
        IntegerTokenConverter integer = mockInteger(literal);
        setHeadTokenConverter(fnp, integer);
        String result = fnp.toRegexForFixedDate(Instant.parse("2021-04-01T00:00:00Z"));
        assertEquals("(\\d+)PREFIX2021-04-01", result);
    }

    @Test
    @DisplayName("LiteralConverter returning empty string")
    void literalReturningEmptyString_isIgnored() {
        FileNamePattern fnp = new FileNamePattern("", context);
        IntegerTokenConverter integer = mockInteger(null);
        LiteralConverter emptyLiteral = mockLiteral("", integer);
        setHeadTokenConverter(fnp, emptyLiteral);
        String result = fnp.toRegexForFixedDate((Instant) null);
        assertEquals("(\\d+)", result);
    }

    @Test
    @DisplayName("Unknown converter type is ignored")
    void unknownConverter_isSkipped() {
        FileNamePattern fnp = new FileNamePattern("", context);
        LiteralConverter literal = mockLiteral("STATIC", null);
        Converter<Object> unknown = mockUnknown(literal);
        setHeadTokenConverter(fnp, unknown);
        String result = fnp.toRegexForFixedDate(Instant.now());
        assertEquals("STATIC", result);
    }

    @Test
    @DisplayName("DateTokenConverter with non‑UTC instant")
    void dateTokenConverter_nonUtcInstant() {
        FileNamePattern fnp = new FileNamePattern("", context);
        Instant nonUtc = ZonedDateTime.of(2023, 3, 10, 15, 45, 30, 0,
                ZoneOffset.ofHours(2)).toInstant();
        DateTokenConverter<Object> dc = mockDate(nonUtc, "2023-03-10", null);
        setHeadTokenConverter(fnp, dc);
        String result = fnp.toRegexForFixedDate(nonUtc);
        assertEquals("2023-03-10", result);
    }

    @Test
    @DisplayName("DateTokenConverter throws IllegalArgumentException on null instant")
    void dateTokenConverter_throwsOnNullInstant() {
        FileNamePattern fnp = new FileNamePattern("", context);
        IllegalArgumentException iae = new IllegalArgumentException("instant is null");
        DateTokenConverter<Object> dc = mockDateThrowing(iae, null);
        setHeadTokenConverter(fnp, dc);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> fnp.toRegexForFixedDate((Instant) null));
        assertSame(iae, thrown);
    }
}
package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.time.Instant;
import java.util.Calendar;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_toRegexForFixedDate_2_Test {

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh ContextBase for every test guarantees isolation.
        context = new ContextBase();
    }

    /**
     * Helper that creates an {@link Instant} representing 2003‑05‑20 17:55
     * in the default time‑zone (the same instant used in the original tests).
     */
    private static Instant instantFor2003May20() {
        Calendar cal = Calendar.getInstance();
        cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime().toInstant();
    }

    /**
     * Utility that injects a custom head token converter into a {@link FileNamePattern}
     * instance via reflection. The field {@code headTokenConverter} has package‑private
     * visibility, but using reflection keeps the test code independent of future
     * visibility changes.
     */
    private static void injectHeadToken(FileNamePattern fnp, Converter<Object> head) {
        try {
            Field f = FileNamePattern.class.getDeclaredField("headTokenConverter");
            f.setAccessible(true);
            f.set(fnp, head);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void simplePatternWithDateAndIntegerToken() {
        // pattern: foo-%d{yyyy.MM.dd}-%i.txt
        FileNamePattern fnp = new FileNamePattern("foo-%d{yyyy.MM.dd}-%i.txt", context);
        String regex = fnp.toRegexForFixedDate(instantFor2003May20());
        assertEquals("foo-2003.05.20-(\\d+).txt", regex);
    }

    @Test
    void patternWithEscapedBackslashesAndPathSeparators() {
        // pattern contains backslashes that are slashified by FileNamePattern
        FileNamePattern fnp = new FileNamePattern("\\toto\\foo-%d{yyyy\\MM\\dd}-%i.txt", context);
        String regex = fnp.toRegexForFixedDate(instantFor2003May20());
        // Expected forward‑slash conversion and proper date formatting
        assertEquals("/toto/foo-2003/05/20-(\\d+).txt", regex);
    }

    @Test
    void patternWithoutIntegerToken() {
        // No %i token – the result must contain only the formatted date.
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyyMMdd}.txt", context);
        String regex = fnp.toRegexForFixedDate(instantFor2003May20());
        assertEquals("log-20030520.txt", regex);
    }

    @Test
    void patternWithMultipleDateTokens() {
        // Two date tokens, no integer token.
        FileNamePattern fnp = new FileNamePattern("%d{yyyy.MM}/%d{dd}.log", context);
        String regex = fnp.toRegexForFixedDate(instantFor2003May20());
        assertEquals("2003.05/20.log", regex);
    }

    @Test
    void patternWithDateAndIntegerTokenAndCustomSeparator() {
        // Demonstrates that literals surrounding tokens are preserved.
        FileNamePattern fnp = new FileNamePattern("backup_%d{yyyyMMdd}_%i.bak", context);
        String regex = fnp.toRegexForFixedDate(instantFor2003May20());
        assertEquals("backup_20030520_(\\d+).bak", regex);
    }

    @Test
    void emptyHeadTokenConverter_returnsEmptyString() {
        // headTokenConverter = null
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, null);
        String regex = fnp.toRegexForFixedDate(Instant.parse("2023-01-01T00:00:00Z"));
        assertEquals("", regex, "When headTokenConverter is null the method should return an empty string");
    }

    @Test
    void singleLiteralToken_returnsLiteral() {
        // Mock a LiteralConverter that returns "logfile"
        LiteralConverter literal = mock(LiteralConverter.class);
        when(literal.convert(any())).thenReturn("logfile");
        when(literal.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, literal);
        String regex = fnp.toRegexForFixedDate(Instant.parse("2023-04-01T00:00:00Z"));
        assertEquals("logfile", regex);
    }

    @Test
    void singleIntegerToken_returnsIntegerRegexFragment() {
        // Create a concrete IntegerTokenConverter subclass (the class is not abstract)
        IntegerTokenConverter intToken = new IntegerTokenConverter();
        // IntegerTokenConverter does not need any special behaviour for convert()
        // because the method never calls convert() on it – it only checks instanceof.
        // We only need to set the next link to null.
        // Use reflection to set the next field (inherited from Converter)
        try {
            Field nextField = Converter.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(intToken, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, intToken);
        String regex = fnp.toRegexForFixedDate(Instant.parse("2023-04-01T00:00:00Z"));
        assertEquals("(\\d+)", regex);
    }

    @Test
    void singleDateToken_formatsInstant() {
        // Custom DateTokenConverter that formats using ISO_LOCAL_DATE (yyyy-MM-dd)
        DateTokenConverter<Object> dateToken = new DateTokenConverter<>() {

            @Override
            public String convert(Object o) {
                Instant instant = (Instant) o;
                return DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault()).format(instant);
            }
        };
        // set next to null via reflection
        try {
            Field nextField = Converter.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(dateToken, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, dateToken);
        String regex = fnp.toRegexForFixedDate(Instant.parse("2023-03-15T12:34:56Z"));
        assertEquals("2023-03-15", regex);
    }

    @Test
    void mixedTokens_literalIntegerDate() {
        // Build chain: Literal "log-" -> IntegerTokenConverter -> DateTokenConverter (yyyy-MM-dd)
        LiteralConverter lit = mock(LiteralConverter.class);
        when(lit.convert(any())).thenReturn("log-");
        // Integer token
        IntegerTokenConverter intToken = new IntegerTokenConverter();
        // Date token
        DateTokenConverter<Object> dateToken = new DateTokenConverter<>() {

            @Override
            public String convert(Object o) {
                Instant instant = (Instant) o;
                return DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault()).format(instant);
            }
        };
        // Link them: lit -> intToken -> dateToken -> null
        try {
            Field nextField = Converter.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(lit, intToken);
            nextField.set(intToken, dateToken);
            nextField.set(dateToken, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, lit);
        String regex = fnp.toRegexForFixedDate(Instant.parse("2022-12-31T23:59:59Z"));
        assertEquals("log-(\\d+)-2022-12-31", regex);
    }

    @Test
    void mixedTokens_dateIntegerLiteral() {
        // Build chain: DateToken -> IntegerToken -> Literal "-end"
        DateTokenConverter<Object> dateToken = new DateTokenConverter<>() {

            @Override
            public String convert(Object o) {
                Instant instant = (Instant) o;
                return DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault()).format(instant);
            }
        };
        IntegerTokenConverter intToken = new IntegerTokenConverter();
        LiteralConverter lit = mock(LiteralConverter.class);
        when(lit.convert(any())).thenReturn("-end");
        // Link: dateToken -> intToken -> lit -> null
        try {
            Field nextField = Converter.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(dateToken, intToken);
            nextField.set(intToken, lit);
            nextField.set(lit, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, dateToken);
        String regex = fnp.toRegexForFixedDate(Instant.parse("2021-07-04T08:00:00Z"));
        assertEquals("2021-07-04(\\d+)-end", regex);
    }

    @Test
    void multipleIntegerTokens_threeConsecutive() {
        // Chain three IntegerTokenConverters
        IntegerTokenConverter i1 = new IntegerTokenConverter();
        IntegerTokenConverter i2 = new IntegerTokenConverter();
        IntegerTokenConverter i3 = new IntegerTokenConverter();
        try {
            Field nextField = Converter.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(i1, i2);
            nextField.set(i2, i3);
            nextField.set(i3, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, i1);
        String regex = fnp.toRegexForFixedDate(Instant.parse("2023-01-01T00:00:00Z"));
        assertEquals("(\\d+)(\\d+)(\\d+)", regex);
    }

    @Test
    void multipleLiteralTokens_threeLiterals() {
        // Chain three LiteralConverters returning "prefix-", "middle-", "suffix"
        LiteralConverter l1 = mock(LiteralConverter.class);
        LiteralConverter l2 = mock(LiteralConverter.class);
        LiteralConverter l3 = mock(LiteralConverter.class);
        when(l1.convert(any())).thenReturn("prefix-");
        when(l2.convert(any())).thenReturn("middle-");
        when(l3.convert(any())).thenReturn("suffix");
        try {
            Field nextField = Converter.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(l1, l2);
            nextField.set(l2, l3);
            nextField.set(l3, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, l1);
        String regex = fnp.toRegexForFixedDate(Instant.parse("2023-01-01T00:00:00Z"));
        assertEquals("prefix-middle-suffix", regex);
    }

    @Test
    void dateTokenWithNullInstant_throwsNullPointerException() {
        // DateToken that simply calls Instant.toString() – will NPE when instant is null
        DateTokenConverter<Object> dateToken = new DateTokenConverter<>() {

            @Override
            public String convert(Object o) {
                // This will throw NPE if o == null
                return ((Instant) o).toString();
            }
        };
        try {
            Field nextField = Converter.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(dateToken, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, dateToken);
        assertThrows(NullPointerException.class, () -> fnp.toRegexForFixedDate((Instant) null), "A NullPointerException should propagate when a DateTokenConverter receives a null instant");
    }

    @Test
    void literalTokenThrowsNullPointerException() {
        // LiteralConverter whose convert method throws NPE
        LiteralConverter badLiteral = mock(LiteralConverter.class);
        when(badLiteral.convert(any())).thenThrow(new NullPointerException("boom"));
        when(badLiteral.getNext()).thenReturn(null);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, badLiteral);
        assertThrows(NullPointerException.class, () -> fnp.toRegexForFixedDate(Instant.parse("2023-05-01T12:00:00Z")), "Exception from a LiteralConverter must propagate");
    }

    @Test
    void dateTokenThrowsIllegalArgumentException() {
        // DateToken that validates the instant and throws IAE for dates before 1970‑01‑01
        DateTokenConverter<Object> strictDate = new DateTokenConverter<>() {

            @Override
            public String convert(Object o) {
                Instant instant = (Instant) o;
                if (instant.isBefore(Instant.EPOCH)) {
                    throw new IllegalArgumentException("Instant before epoch");
                }
                return DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault()).format(instant);
            }
        };
        try {
            Field nextField = Converter.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(strictDate, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, strictDate);
        assertThrows(IllegalArgumentException.class, () -> fnp.toRegexForFixedDate(Instant.parse("1970-01-01T00:00:00Z").minusSeconds(1)), "IllegalArgumentException from DateTokenConverter should bubble up");
    }

    @Test
    void converterGetNextThrowsRuntimeException() {
        // A generic Converter whose getNext throws IllegalStateException
        Converter<Object> badChain = mock(Converter.class);
        when(badChain.getNext()).thenThrow(new IllegalStateException("next failed"));
        // The method will call getNext after processing the first token; we need the token to be a Literal so that convert is called.
        LiteralConverter lit = mock(LiteralConverter.class);
        when(lit.convert(any())).thenReturn("head");
        // make lit.getNext() return the badChain that throws
        when(lit.getNext()).thenReturn(badChain);
        FileNamePattern fnp = new FileNamePattern("", context);
        injectHeadToken(fnp, lit);
        assertThrows(IllegalStateException.class, () -> fnp.toRegexForFixedDate(Instant.parse("2024-01-01T00:00:00Z")), "RuntimeException from getNext should propagate");
    }
}

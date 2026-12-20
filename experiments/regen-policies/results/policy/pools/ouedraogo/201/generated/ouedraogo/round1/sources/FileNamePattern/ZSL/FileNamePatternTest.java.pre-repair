package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import org.junit.Test;

import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class FileNamePatternTest {

    /** Helper to create a FileNamePattern without a real Context (null is accepted). */
    private FileNamePattern create(String pattern) {
        return new FileNamePattern(pattern, null);
    }

    @Test
    public void testPatternTrimming() {
        FileNamePattern fnp = create("   %d{yyyy-MM-dd}   ");
        assertEquals("%d{yyyy-MM-dd}", fnp.getPattern());
    }

    @Test
    public void testEqualsAndHashCode() {
        FileNamePattern a = create("%d{yyyy-MM-dd}");
        FileNamePattern b = create("%d{yyyy-MM-dd}");
        FileNamePattern c = create("%i");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
        assertFalse(a.equals(c));
    }

    @Test
    public void testGetPrimaryDateTokenConverter() {
        FileNamePattern fnp = create("%d{yyyy-MM-dd}");
        DateTokenConverter<Object> dtc = fnp.getPrimaryDateTokenConverter();
        assertNotNull(dtc);
        assertTrue(dtc.isPrimary());
    }

    @Test
    public void testGetIntegerTokenConverter() {
        FileNamePattern fnp = create("%i.log");
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        assertNotNull(itc);
    }

    @Test
    public void testHasIntegerTokenConverter() {
        FileNamePattern withInt = create("%i.log");
        FileNamePattern withoutInt = create("%d{yyyy-MM-dd}.txt");
        assertTrue(withInt.hasIntegerTokenCOnverter());
        assertFalse(withoutInt.hasIntegerTokenCOnverter());
    }

    @Test
    public void testConvertDateOnly() {
        FileNamePattern fnp = create("log-%d{yyyy-MM-dd}.txt");
        Date epoch = new Date(0L); // 1970-01-01 UTC
        String result = fnp.convert(epoch);
        assertEquals("log-1970-01-01.txt", result);
    }

    @Test
    public void testConvertIntOnly() {
        FileNamePattern fnp = create("%i.log");
        String result = fnp.convertInt(42);
        assertEquals("42.log", result);
    }

    @Test
    public void testConvertMultipleArguments_DateFirst() {
        FileNamePattern fnp = create("%d{yyyy-MM-dd}-%i.log");
        Date date = new Date(0L);
        String result = fnp.convertMultipleArguments(date, 7);
        assertEquals("1970-01-01-7.log", result);
    }

    @Test
    public void testConvertMultipleArguments_IntFirst() {
        FileNamePattern fnp = create("%d{yyyy-MM-dd}-%i.log");
        Date date = new Date(0L);
        String result = fnp.convertMultipleArguments(7, date);
        assertEquals("1970-01-01-7.log", result);
    }

    @Test
    public void testConvertMultipleArguments_IgnoresNonApplicable() {
        FileNamePattern fnp = create("%d{yyyy-MM-dd}-%i.log");
        // Pass a String that is not applicable to any converter
        String result = fnp.convertMultipleArguments("not-a-date", "also-not-an-int");
        // No converter should produce output, result should be empty
        assertEquals("", result);
    }

    @Test
    public void testToRegex() {
        FileNamePattern fnp = create("log-%d{yyyy-MM-dd}-%i.txt");
        String regex = fnp.toRegex();
        // The regex must contain a literal "log-" and ".txt"
        assertTrue(regex.startsWith("log-"));
        assertTrue(regex.endsWith(".txt"));
        // Integer token is represented by "\d+"
        assertTrue(regex.contains("\\d+"));
        // Date token is represented by its own regex (which contains digits and dash)
        assertTrue(regex.matches("log-\\d{4}-\\d{2}-\\d{2}-\\d+\\.txt"));
    }

    @Test
    public void testToRegexForFixedDate_Date() {
        FileNamePattern fnp = create("log-%d{yyyy-MM-dd}-%i.txt");
        Date date = Date.from(Instant.parse("2020-03-15T00:00:00Z"));
        String regex = fnp.toRegexForFixedDate(date);
        assertEquals("log-2020-03-15-(\\d+).txt", regex);
    }

    @Test
    public void testToRegexForFixedDate_Instant() {
        FileNamePattern fnp = create("log-%d{yyyy-MM-dd}-%i.txt");
        Instant instant = Instant.parse("2021-12-31T00:00:00Z");
        String regex = fnp.toRegexForFixedDate(instant);
        assertEquals("log-2021-12-31-(\\d+).txt", regex);
    }

    @Test
    public void testEscapeRightParantesis() {
        FileNamePattern fnp = create("a)bc");
        // The method ignores its argument and works on the internal pattern
        String escaped = fnp.escapeRightParantesis(null);
        assertEquals("a\\)bc", escaped);
        // toString must still return the original (unescaped) pattern
        assertEquals("a)bc", fnp.toString());
    }

    @Test
    public void testStaticPatternWithoutTokens() {
        FileNamePattern fnp = create("static-name.log");
        assertNull(fnp.getPrimaryDateTokenConverter());
        assertNull(fnp.getIntegerTokenConverter());
        assertEquals("static-name.log", fnp.convert(new Object()));
        assertEquals("static-name.log", fnp.toRegex());
        assertEquals("static-name.log", fnp.toRegexForFixedDate(new Date()));
    }
}

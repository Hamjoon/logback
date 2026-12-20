package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverterTest {

    /**
     * Helper to create a converter with the given option list and start it.
     */
    private DateTokenConverter<Object> createAndStart(List<String> options) {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        if (options != null) {
            converter.setOptionList(options);
        }
        converter.start();
        return converter;
    }

    @Test
    public void testStartWithNoOptionsUsesDefaultPatternAndPrimary() {
        DateTokenConverter<Object> converter = createAndStart(null);

        // default pattern should be CoreConstants.DAILY_DATE_PATTERN
        assertEquals(CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());

        // no explicit zone, therefore zoneId stays null
        assertNull(converter.getZoneId());

        // primary flag must be true when AUX token is absent
        assertTrue(converter.isPrimary());

        // conversion of a known date should follow the default pattern.
        // We verify the output matches the regex produced by DatePatternToRegexUtil.
        Date date = new Date(0L); // epoch
        String formatted = converter.convert(date);
        String expectedRegex = new DatePatternToRegexUtil(converter.getDatePattern()).toRegex();

        assertTrue("Formatted date does not match expected regex",
                formatted.matches(expectedRegex));
    }

    @Test
    public void testStartWithCustomPatternAndZone() {
        List<String> options = Arrays.asList("yyyy/MM/dd HH:mm:ss", "UTC");
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals("yyyy/MM/dd HH:mm:ss", converter.getDatePattern());
        assertEquals(ZoneId.of("UTC"), converter.getZoneId());
        assertTrue(converter.isPrimary());

        // Epoch instant should be formatted as 1970/01/01 00:00:00 in UTC.
        Instant instant = Instant.ofEpochSecond(0);
        String formatted = converter.convert(instant);
        assertEquals("1970/01/01 00:00:00", formatted);
    }

    @Test
    public void testAuxiliaryTokenMakesConverterNonPrimary() {
        List<String> options = Arrays.asList("yyyy-MM-dd", "AUX");
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals("yyyy-MM-dd", converter.getDatePattern());
        assertTrue(converter.getZoneId() == null); // no zone supplied
        assertFalse("Converter should be marked as non‑primary when AUX token is present",
                converter.isPrimary());
    }

    @Test
    public void testConvertDateAndInstantDirectMethods() {
        List<String> options = Arrays.asList("yyyy-MM-dd");
        DateTokenConverter<Object> converter = createAndStart(options);

        Date date = new Date(1622505600000L); // 2021‑06‑01 00:00:00 UTC
        Instant instant = Instant.ofEpochMilli(1622505600000L);

        String fromDate = converter.convert(date);
        String fromInstant = converter.convert(instant);

        assertEquals("2021-06-01", fromDate);
        assertEquals("2021-06-01", fromInstant);
    }

    @Test
    public void testConvertObjectDispatchesCorrectly() {
        List<String> options = Arrays.asList("yyyy-MM-dd");
        DateTokenConverter<Object> converter = createAndStart(options);

        Date date = new Date(0L);
        Instant instant = Instant.ofEpochMilli(0L);

        assertEquals(converter.convert(date), converter.convert((Object) date));
        assertEquals(converter.convert(instant), converter.convert((Object) instant));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObjectRejectsNull() {
        DateTokenConverter<Object> converter = createAndStart(null);
        converter.convert((Object) null);
    }

    @Test
    public void testConvertObjectRejectsUnsupportedType() {
        DateTokenConverter<Object> converter = createAndStart(null);
        try {
            converter.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
        }
    }

    @Test
    public void testIsApplicableForSupportedAndUnsupportedTypes() {
        DateTokenConverter<Object> converter = createAndStart(null);

        assertTrue(converter.isApplicable(new Date()));
        assertTrue(converter.isApplicable(Instant.now()));
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(123));
    }

    @Test
    public void testToRegexMatchesFormattedOutput() {
        List<String> options = Arrays.asList("yyyyMMddHHmmss");
        DateTokenConverter<Object> converter = createAndStart(options);

        String regex = converter.toRegex();
        // Use an instant that will produce a 14‑digit timestamp.
        Instant instant = Instant.ofEpochSecond(0);
        String formatted = converter.convert(instant);
        assertTrue("Formatted string should match regex produced by toRegex()", formatted.matches(regex));
    }

    @Test
    public void testPrimaryFlagDefaultsToTrueEvenWhenZoneIsSpecified() {
        List<String> options = Arrays.asList("yyyy-MM-dd", "America/New_York");
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals(ZoneId.of("America/New_York"), converter.getZoneId());
        assertTrue(converter.isPrimary());
    }
}

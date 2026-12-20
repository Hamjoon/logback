package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverterTest {

    /**
     * Helper that creates a {@link DateTokenConverter}, assigns the given option list
     * and invokes {@code start()} so that the internal {@link CachingDateFormatter}
     * is initialised.
     */
    private DateTokenConverter<Object> createAndStart(List<String> options) {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        // DynamicConverter provides a public setter for the option list.
        converter.setOptionList(options);
        converter.start();
        return converter;
    }

    @Test
    public void start_WithNoOptions_UsesDefaultPatternAndSystemZone() {
        List<String> options = new ArrayList<>(); // empty list → no options
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals("Default pattern should be DAILY_DATE_PATTERN",
                CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());

        // When no zone is supplied the converter keeps a null ZoneId (meaning system default)
        assertNull("ZoneId should be null when not supplied", converter.getZoneId());

        // By default the converter is primary
        assertTrue("Converter should be primary by default", converter.isPrimary());
    }

    @Test
    public void start_WithPatternOnly_UsesGivenPattern() {
        String pattern = "yyyy/MM/dd";
        List<String> options = new ArrayList<>();
        options.add(pattern);               // first option = pattern
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals(pattern, converter.getDatePattern());
        assertNull(converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void start_WithPatternAndZone_InitialisesZoneId() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        String zone = "UTC";
        List<String> options = new ArrayList<>();
        options.add(pattern);
        options.add(zone);                  // second option = zone id
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals(pattern, converter.getDatePattern());
        assertEquals(ZoneId.of(zone), converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void start_WithAuxiliaryToken_MarksConverterAsNonPrimary() {
        String pattern = "yyyy-MM-dd";
        List<String> options = new ArrayList<>();
        options.add(pattern);
        options.add(DateTokenConverter.AUXILIARY_TOKEN); // auxiliary token
        DateTokenConverter<Object> converter = createAndStart(options);

        assertFalse("Auxiliary token should make the converter non‑primary", converter.isPrimary());
    }

    @Test
    public void start_WithPatternZoneAndAuxiliary_CombinationWorks() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        String zone = "America/New_York";
        List<String> options = new ArrayList<>();
        options.add(pattern);
        options.add(zone);
        options.add(DateTokenConverter.AUXILIARY_TOKEN);
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals(pattern, converter.getDatePattern());
        assertEquals(ZoneId.of(zone), converter.getZoneId());
        assertFalse(converter.isPrimary());
    }

    @Test
    public void convert_Date_ProducesExpectedString_Utc() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        List<String> options = new ArrayList<>();
        options.add(pattern);
        options.add("UTC");
        DateTokenConverter<Object> converter = createAndStart(options);

        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        String result = converter.convert(epoch);
        assertEquals("1970-01-01 00:00:00", result);
    }

    @Test
    public void convert_Instant_ProducesExpectedString_ZoneAmericaNewYork() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        List<String> options = new ArrayList<>();
        options.add(pattern);
        options.add("America/New_York");
        DateTokenConverter<Object> converter = createAndStart(options);

        Instant epoch = Instant.ofEpochMilli(0L); // 1970‑01‑01T00:00:00Z
        // In New York (UTC‑5 at epoch) the local time is 1969‑12‑31 19:00:00
        String result = converter.convert(epoch);
        assertEquals("1969-12-31 19:00:00", result);
    }

    @Test
    public void convert_Object_WithDate_DelegatesCorrectly() {
        String pattern = "yyyyMMdd";
        List<String> options = new ArrayList<>();
        options.add(pattern);
        DateTokenConverter<Object> converter = createAndStart(options);

        Date date = new Date(123456789000L); // arbitrary timestamp
        assertEquals(converter.convert(date), converter.convert((Object) date));
    }

    @Test
    public void convert_Object_WithInstant_DelegatesCorrectly() {
        String pattern = "yyyyMMdd";
        List<String> options = new ArrayList<>();
        options.add(pattern);
        DateTokenConverter<Object> converter = createAndStart(options);

        Instant instant = Instant.ofEpochMilli(123456789000L);
        assertEquals(converter.convert(instant), converter.convert((Object) instant));
    }

    @Test(expected = IllegalArgumentException.class)
    public void convert_Object_Null_ThrowsException() {
        List<String> options = new ArrayList<>();
        DateTokenConverter<Object> converter = createAndStart(options);
        converter.convert((Object) null);
    }

    @Test
    public void convert_Object_UnsupportedType_ThrowsExceptionWithMessage() {
        List<String> options = new ArrayList<>();
        DateTokenConverter<Object> converter = createAndStart(options);
        try {
            converter.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
            assertTrue(e.getMessage().contains("java.lang.String"));
        }
    }

    @Test
    public void isApplicable_ReturnsTrueForDateAndInstant() {
        List<String> options = new ArrayList<>();
        DateTokenConverter<Object> converter = createAndStart(options);

        assertTrue(converter.isApplicable(new Date()));
        assertTrue(converter.isApplicable(Instant.now()));
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(null));
    }

    @Test
    public void toRegex_ReturnsNonNullAndContainsDigitPattern() {
        String pattern = "yyyy-MM-dd";
        List<String> options = new ArrayList<>();
        options.add(pattern);
        DateTokenConverter<Object> converter = createAndStart(options);

        String regex = converter.toRegex();
        assertNotNull("Regex should not be null", regex);
        // A very relaxed check: the regex for a year contains at least four digits.
        assertTrue("Regex should contain a digit class", regex.matches(".*\\\\d{4}.*"));
    }

    @Test
    public void getDatePattern_AfterStartReflectsSuppliedPattern() {
        String pattern = "dd/MM/yyyy HH:mm";
        List<String> options = new ArrayList<>();
        options.add(pattern);
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals(pattern, converter.getDatePattern());
    }

    @Test
    public void getZoneId_ReturnsNullWhenNoZoneSpecified() {
        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd");
        DateTokenConverter<Object> converter = createAndStart(options);

        assertNull(converter.getZoneId());
    }

    @Test
    public void getZoneId_ReturnsProvidedZone() {
        String zone = "Europe/Paris";
        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd");
        options.add(zone);
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals(ZoneId.of(zone), converter.getZoneId());
    }
}

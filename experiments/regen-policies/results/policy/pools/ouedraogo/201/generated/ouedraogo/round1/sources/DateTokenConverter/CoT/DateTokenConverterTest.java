package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import org.junit.Before;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverterTest {

    private DateTokenConverter<Object> converter;

    @Before
    public void setUp() {
        converter = new DateTokenConverter<>();
    }

    /* ----------------------------------------------------------------------
     *  List of public methods (signatures) extracted from DateTokenConverter
     * ---------------------------------------------------------------------- */
    // public void start()
    // public String convert(Date date)
    // public String convert(Instant instant)
    // public String convert(Object o)
    // public String getDatePattern()
    // public ZoneId getZoneId()
    // public boolean isApplicable(Object o)
    // public String toRegex()
    // public boolean isPrimary()

    /* ------------------------------ Basic Tests -------------------------- */

    @Test
    public void testStartWithDefaultPattern() {
        // No options -> defaults are used
        converter.start();
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, converter.getDatePattern());
        assertNull(converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void testStartWithCustomPatternAndZone() {
        List<String> options = Arrays.asList("yyyy-MM-dd", "UTC");
        converter.setOptionList(options);
        converter.start();

        assertEquals("yyyy-MM-dd", converter.getDatePattern());
        assertEquals(ZoneId.of("UTC"), converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void testStartWithAuxiliaryToken() {
        List<String> options = Arrays.asList("yyyy-MM-dd", DateTokenConverter.AUXILIARY_TOKEN);
        converter.setOptionList(options);
        converter.start();

        assertEquals("yyyy-MM-dd", converter.getDatePattern());
        assertTrue(converter.isPrimary() == false);
    }

    @Test
    public void testStartWithInvalidZoneThrowsException() {
        List<String> options = Arrays.asList("yyyy-MM-dd", "Invalid/Zone");
        converter.setOptionList(options);
        try {
            converter.start();
            fail("Expected java.time.DateTimeException to be thrown");
        } catch (java.time.DateTimeException e) {
            // expected
        }
    }

    @Test
    public void testConvertDateAndInstantConsistency() {
        List<String> options = Arrays.asList("yyyy-MM-dd HH:mm:ss", "UTC");
        converter.setOptionList(options);
        converter.start();

        long epochMilli = 1609459200123L; // 2021-01-01T00:00:00.123Z
        Date date = new Date(epochMilli);
        Instant instant = Instant.ofEpochMilli(epochMilli);

        String fromDate = converter.convert(date);
        String fromInstant = converter.convert(instant);

        assertEquals(fromDate, fromInstant);
    }

    @Test
    public void testConvertObjectWithDate() {
        List<String> options = Arrays.asList("yyyy/MM/dd", "UTC");
        converter.setOptionList(options);
        converter.start();

        Date now = new Date();
        String viaObject = converter.convert((Object) now);
        String viaDirect = converter.convert(now);

        assertEquals(viaDirect, viaObject);
    }

    @Test
    public void testConvertObjectWithInstant() {
        List<String> options = Arrays.asList("yyyy/MM/dd HH:mm", "UTC");
        converter.setOptionList(options);
        converter.start();

        Instant now = Instant.now();
        String viaObject = converter.convert((Object) now);
        String viaDirect = converter.convert(now);

        assertEquals(viaDirect, viaObject);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObjectWithNullThrows() {
        converter.start(); // any start is fine
        converter.convert((Object) null);
    }

    @Test
    public void testConvertObjectWithUnsupportedTypeThrows() {
        converter.start();
        try {
            converter.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
        }
    }

    @Test
    public void testIsApplicable() {
        converter.start();
        assertTrue(converter.isApplicable(new Date()));
        assertTrue(converter.isApplicable(Instant.now()));
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(123));
    }

    @Test
    public void testToRegexNotEmpty() {
        List<String> options = Arrays.asList("yyyy-MM-dd", "UTC");
        converter.setOptionList(options);
        converter.start();

        String regex = converter.toRegex();
        assertNotNull(regex);
        assertFalse(regex.isEmpty());

        // The regex for a year-month-day pattern should contain a digit class
        assertTrue(regex.contains("\\d"));
    }

    /* --------------------------- Edge‑Case Tests -------------------------- */

    @Test
    public void testStartWithOnlyAuxiliaryToken() {
        // First option is pattern, second is AUX, no zone
        List<String> options = Arrays.asList("yyyyMMdd", DateTokenConverter.AUXILIARY_TOKEN);
        converter.setOptionList(options);
        converter.start();

        assertEquals("yyyyMMdd", converter.getDatePattern());
        assertNull(converter.getZoneId());
        assertFalse(converter.isPrimary());
    }

    @Test
    public void testStartWithMultipleZoneOptions_LastOneWins() {
        // According to the implementation the last non‑AUX option sets the zone
        List<String> options = Arrays.asList("yyyy-MM-dd", "UTC", "America/New_York");
        converter.setOptionList(options);
        converter.start();

        assertEquals(ZoneId.of("America/New_York"), converter.getZoneId());
    }

    @Test
    public void testConvertDateWhenZoneIsNullUsesDefaultZone() {
        // No zone supplied – formatter should use the JVM default zone
        List<String> options = Arrays.asList("yyyy-MM-dd HH:mm:ss");
        converter.setOptionList(options);
        converter.start();

        Date now = new Date();
        // Use java.time formatter with system default zone to compute expected value
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                .withZone(ZoneId.systemDefault());
        String expected = fmt.format(now.toInstant());

        assertEquals(expected, converter.convert(now));
    }

    @Test
    public void testConvertObjectWithSubclassOfDate() {
        // java.sql.Date extends java.util.Date – should be accepted
        List<String> options = Arrays.asList("yyyyMMdd");
        converter.setOptionList(options);
        converter.start();

        java.sql.Date sqlDate = new java.sql.Date(System.currentTimeMillis());
        String result = converter.convert((Object) sqlDate);
        assertNotNull(result);
        assertEquals(8, result.length()); // yyyyMMdd -> 8 characters
    }
}

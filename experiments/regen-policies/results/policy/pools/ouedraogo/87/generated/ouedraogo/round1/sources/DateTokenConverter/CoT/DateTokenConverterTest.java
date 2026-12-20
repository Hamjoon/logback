package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.DateTimeException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverterTest {

    /** ----------------------------------------------------------------------
     *  Public methods of {@link DateTokenConverter}
     *  ---------------------------------------------------------------------- */
    // void start()
    // String convert(Date date)
    // String convert(Instant instant)
    // String convert(Object o)
    // String getDatePattern()
    // ZoneId getZoneId()
    // boolean isApplicable(Object o)
    // String toRegex()
    // boolean isPrimary()

    /** ----------------------------------------------------------------------
     *  Basic functionality tests
     *  ---------------------------------------------------------------------- */

    @Test
    public void testStartUsesDefaultPatternWhenNoOptionProvided() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        // no options set
        converter.start();

        assertEquals(CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());
        // default zoneId should be null (system default used by CachingDateFormatter)
        assertNull(converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void testStartWithCustomPatternAndUtcZone() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        List<String> options = Arrays.asList(pattern, "UTC");
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(options);
        converter.start();

        assertEquals(pattern, converter.getDatePattern());
        assertEquals(ZoneId.of("UTC"), converter.getZoneId());
        assertTrue(converter.isPrimary());

        // verify formatting of a known instant
        Instant instant = Instant.ofEpochSecond(0L); // 1970-01-01T00:00:00Z
        String expected = new CachingDateFormatter(pattern, ZoneId.of("UTC")).format(0L);
        assertEquals(expected, converter.convert(instant));
    }

    @Test
    public void testConvertDateDelegatesToCachingDateFormatter() {
        String pattern = "yyyy/MM/dd";
        List<String> options = Arrays.asList(pattern);
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(options);
        converter.start();

        Date date = new Date(123456789L); // arbitrary timestamp
        String expected = new CachingDateFormatter(pattern).format(date.getTime());
        assertEquals(expected, converter.convert(date));
    }

    @Test
    public void testConvertInstantDelegatesToCachingDateFormatter() {
        String pattern = "dd-MM-yyyy HH:mm";
        List<String> options = Arrays.asList(pattern, "Europe/Paris");
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(options);
        converter.start();

        Instant instant = Instant.ofEpochMilli(987654321L);
        String expected = new CachingDateFormatter(pattern, ZoneId.of("Europe/Paris"))
                .format(instant.toEpochMilli());
        assertEquals(expected, converter.convert(instant));
    }

    @Test
    public void testConvertObjectDatePath() {
        String pattern = "MM/dd/yyyy";
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(Arrays.asList(pattern));
        converter.start();

        Date date = new Date(0L);
        String expected = new CachingDateFormatter(pattern).format(0L);
        assertEquals(expected, converter.convert((Object) date));
    }

    @Test
    public void testConvertObjectInstantPath() {
        String pattern = "yyyyMMdd";
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(Arrays.asList(pattern, "UTC"));
        converter.start();

        Instant instant = Instant.ofEpochSecond(1L);
        String expected = new CachingDateFormatter(pattern, ZoneId.of("UTC"))
                .format(instant.toEpochMilli());
        assertEquals(expected, converter.convert((Object) instant));
    }

    @Test
    public void testIsApplicableReturnsTrueForSupportedTypes() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        assertTrue(converter.isApplicable(new Date()));
        assertTrue(converter.isApplicable(Instant.now()));
        assertFalse(converter.isApplicable("not a date"));
        assertFalse(converter.isApplicable(123));
    }

    @Test
    public void testToRegexProducesNonEmptyPattern() {
        String pattern = "yyyy-MM-dd";
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(Arrays.asList(pattern));
        converter.start();

        String regex = converter.toRegex();
        assertNotNull(regex);
        assertFalse(regex.isEmpty());
        // a very simple sanity check: the regex should contain digit character class
        assertTrue(regex.contains("\\d"));
    }

    @Test
    public void testAuxiliaryTokenMakesConverterNonPrimary() {
        List<String> options = Arrays.asList(CoreConstants.DAILY_DATE_PATTERN, "AUX");
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(options);
        converter.start();

        assertFalse(converter.isPrimary());
    }

    /** ----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     *  ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObjectRejectsNullArgument() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(Arrays.asList(CoreConstants.DAILY_DATE_PATTERN));
        converter.start();
        converter.convert((Object) null);
    }

    @Test
    public void testConvertObjectRejectsUnsupportedType() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(Arrays.asList(CoreConstants.DAILY_DATE_PATTERN));
        converter.start();

        try {
            converter.convert("string");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testConvertDateWithNullThrowsNPE() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(Arrays.asList(CoreConstants.DAILY_DATE_PATTERN));
        converter.start();
        converter.convert((Date) null);
    }

    @Test(expected = NullPointerException.class)
    public void testConvertInstantWithNullThrowsNPE() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(Arrays.asList(CoreConstants.DAILY_DATE_PATTERN));
        converter.start();
        converter.convert((Instant) null);
    }

    @Test
    public void testStartWithInvalidZoneIdThrowsDateTimeException() {
        List<String> options = Arrays.asList(CoreConstants.DAILY_DATE_PATTERN, "Invalid/Zone");
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(options);
        try {
            converter.start();
            fail("Expected DateTimeException due to invalid zone id");
        } catch (DateTimeException e) {
            // expected
        }
    }

    @Test
    public void testStartWithMultipleOptionsProcessesBothAuxAndZone() {
        List<String> options = Arrays.asList("yyyyMMdd", "AUX", "America/New_York");
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(options);
        converter.start();

        assertFalse(converter.isPrimary());
        assertEquals(ZoneId.of("America/New_York"), converter.getZoneId());
        assertEquals("yyyyMMdd", converter.getDatePattern());
    }
}

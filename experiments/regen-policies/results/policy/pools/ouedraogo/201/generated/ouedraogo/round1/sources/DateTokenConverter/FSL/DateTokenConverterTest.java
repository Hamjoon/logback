package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class DateTokenConverterTest {

    /**
     * Helper that creates a fresh converter, applies the given option list (may be null)
     * and starts it.
     */
    private DateTokenConverter<Object> startConverter(List<String> options) {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        if (options != null) {
            converter.setOptionList(options);
        }
        converter.start();
        return converter;
    }

    @Test
    public void start_WithNoOptions_UsesDefaultPatternAndPrimary() {
        DateTokenConverter<Object> conv = startConverter(null);

        assertEquals(CoreConstants.DAILY_DATE_PATTERN, conv.getDatePattern());
        assertNull("ZoneId should be null when not supplied", conv.getZoneId());
        assertTrue("Converter should be primary by default", conv.isPrimary());
    }

    @Test
    public void start_WithCustomPattern_SetsPattern() {
        List<String> opts = Collections.singletonList("yyyy-MM-dd");
        DateTokenConverter<Object> conv = startConverter(opts);

        assertEquals("yyyy-MM-dd", conv.getDatePattern());
        assertTrue(conv.isPrimary());
    }

    @Test
    public void start_WithAuxiliaryToken_MarksAsNonPrimary() {
        List<String> opts = Arrays.asList("yyyyMMdd", "AUX");
        DateTokenConverter<Object> conv = startConverter(opts);

        assertEquals("yyyyMMdd", conv.getDatePattern());
        assertFalse("Auxiliary token should make converter non‑primary", conv.isPrimary());
    }

    @Test
    public void start_WithZoneId_SetsZoneId() {
        List<String> opts = Arrays.asList("yyyy-MM-dd HH:mm:ss", "UTC");
        DateTokenConverter<Object> conv = startConverter(opts);

        assertEquals("yyyy-MM-dd HH:mm:ss", conv.getDatePattern());
        assertEquals(ZoneId.of("UTC"), conv.getZoneId());
        assertTrue(conv.isPrimary());
    }

    @Test
    public void start_WithPatternZoneAndAuxiliary_MixesAllFlagsCorrectly() {
        List<String> opts = Arrays.asList("yyyy/MM/dd", "America/New_York", "aux");
        DateTokenConverter<Object> conv = startConverter(opts);

        assertEquals("yyyy/MM/dd", conv.getDatePattern());
        assertEquals(ZoneId.of("America/New_York"), conv.getZoneId());
        assertFalse("Presence of AUX token must make converter non‑primary", conv.isPrimary());
    }

    @Test
    public void convertDate_UsesPatternAndZone() {
        // pattern with explicit hour, minute and second, zone UTC
        List<String> opts = Arrays.asList("yyyy-MM-dd HH:mm:ss", "UTC");
        DateTokenConverter<Object> conv = startConverter(opts);

        // epoch 0 = 1970‑01‑01 00:00:00 UTC
        Date epoch = new Date(0L);
        String result = conv.convert(epoch);
        assertEquals("1970-01-01 00:00:00", result);
    }

    @Test
    public void convertInstant_UsesPatternAndZone() {
        List<String> opts = Arrays.asList("yyyyMMddHHmmss", "UTC");
        DateTokenConverter<Object> conv = startConverter(opts);

        Instant instant = Instant.ofEpochSecond(1_600_000_000L); // 2020‑09‑13T12:26:40Z
        String result = conv.convert(instant);
        // Expected format: 20200913122640
        assertEquals("20200913122640", result);
    }

    @Test
    public void convertObject_WithDate_DelegatesToDateConversion() {
        List<String> opts = Collections.singletonList("yyyy-MM-dd");
        DateTokenConverter<Object> conv = startConverter(opts);

        Date now = new Date(1_600_000_000_000L); // 2020‑09‑13T12:26:40Z
        String expected = conv.convert(now); // direct call for reference
        assertEquals(expected, conv.convert((Object) now));
    }

    @Test
    public void convertObject_WithInstant_DelegatesToInstantConversion() {
        List<String> opts = Collections.singletonList("yyyy-MM-dd");
        DateTokenConverter<Object> conv = startConverter(opts);

        Instant instant = Instant.ofEpochMilli(1_600_000_000_000L);
        String expected = conv.convert(instant);
        assertEquals(expected, conv.convert((Object) instant));
    }

    @Test(expected = IllegalArgumentException.class)
    public void convertObject_Null_ThrowsException() {
        DateTokenConverter<Object> conv = startConverter(null);
        conv.convert((Object) null);
    }

    @Test
    public void convertObject_UnsupportedType_ThrowsExceptionWithMessage() {
        DateTokenConverter<Object> conv = startConverter(null);
        try {
            conv.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
            assertTrue(e.getMessage().contains("String"));
        }
    }

    @Test
    public void isApplicable_ReturnsTrueForDateAndInstant() {
        DateTokenConverter<Object> conv = startConverter(null);
        assertTrue(conv.isApplicable(new Date()));
        assertTrue(conv.isApplicable(Instant.now()));
        assertFalse(conv.isApplicable("string"));
        assertFalse(conv.isApplicable(123));
    }

    @Test
    public void toRegex_GeneratesCorrectPatternForSimpleDate() {
        List<String> opts = Collections.singletonList("yyyy-MM-dd");
        DateTokenConverter<Object> conv = startConverter(opts);

        String regex = conv.toRegex();
        assertNotNull(regex);
        // The regex produced by DatePatternToRegexUtil for "yyyy-MM-dd"
        // matches a 4‑digit year, a hyphen, 2‑digit month, hyphen, 2‑digit day.
        assertTrue("Regex should match a valid date string",
                Pattern.matches(regex, "2023-08-15"));
        assertFalse("Regex should reject an invalid date string",
                Pattern.matches(regex, "2023/08/15"));
    }

    @Test
    public void getDatePattern_ReturnsPatternUsedDuringStart() {
        List<String> opts = Collections.singletonList("dd/MM/yyyy");
        DateTokenConverter<Object> conv = startConverter(opts);
        assertEquals("dd/MM/yyyy", conv.getDatePattern());
    }

    @Test
    public void getZoneId_ReturnsNullWhenNotConfigured() {
        DateTokenConverter<Object> conv = startConverter(Collections.singletonList("yyyyMMdd"));
        assertNull(conv.getZoneId());
    }

    @Test
    public void getZoneId_ReturnsConfiguredZone() {
        List<String> opts = Arrays.asList("yyyyMMdd", "Europe/Paris");
        DateTokenConverter<Object> conv = startConverter(opts);
        assertEquals(ZoneId.of("Europe/Paris"), conv.getZoneId());
    }
}

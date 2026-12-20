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
     * Helper that creates a {@link DateTokenConverter}, injects the supplied option list
     * and calls {@code start()}.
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
    public void testDefaultPatternAndConversion() {
        // No options -> default pattern should be used
        DateTokenConverter<Object> converter = createAndStart(null);

        assertEquals(CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());
        assertNull(converter.getZoneId()); // no zone supplied

        // Use a concrete date for deterministic output
        Date date = new Date(0L); // epoch
        String expected = new CachingDateFormatter(CoreConstants.DAILY_DATE_PATTERN)
                .format(date.getTime());

        assertEquals(expected, converter.convert(date));
        assertEquals(expected, converter.convert((Object) date));

        // Instant conversion should be identical
        Instant instant = Instant.ofEpochMilli(0L);
        assertEquals(expected, converter.convert(instant));
        assertEquals(expected, converter.convert((Object) instant));
    }

    @Test
    public void testCustomPatternAndTimezoneConversion() {
        // pattern + explicit timezone (UTC)
        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd HH:mm:ss Z");
        options.add("UTC");
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals("yyyy-MM-dd HH:mm:ss Z", converter.getDatePattern());
        assertEquals(ZoneId.of("UTC"), converter.getZoneId());

        // Choose a known instant (e.g., 2022-01-01T12:34:56Z)
        Instant instant = Instant.parse("2022-01-01T12:34:56Z");
        Date date = Date.from(instant);

        String expected = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss Z", ZoneId.of("UTC"))
                .format(instant.toEpochMilli());

        assertEquals(expected, converter.convert(date));
        assertEquals(expected, converter.convert(instant));
        assertEquals(expected, converter.convert((Object) date));
        assertEquals(expected, converter.convert((Object) instant));
    }

    @Test
    public void testAuxiliaryTokenMakesPrimaryFalse() {
        List<String> options = new ArrayList<>();
        options.add("yyyyMMdd");
        options.add(DateTokenConverter.AUXILIARY_TOKEN);
        DateTokenConverter<Object> converter = createAndStart(options);

        assertFalse("Converter should be marked as auxiliary (non‑primary)", converter.isPrimary());
        assertEquals("yyyyMMdd", converter.getDatePattern());
    }

    @Test
    public void testConvertObjectInvalidArguments() {
        DateTokenConverter<Object> converter = createAndStart(null);

        // null argument
        try {
            converter.convert((Object) null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null argument forbidden", e.getMessage());
        }

        // unsupported type
        try {
            converter.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
        }
    }

    @Test
    public void testIsApplicable() {
        DateTokenConverter<Object> converter = createAndStart(null);

        assertTrue(converter.isApplicable(new Date()));
        assertTrue(converter.isApplicable(Instant.now()));
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(123));
    }

    @Test
    public void testToRegexMatchesUtility() {
        List<String> options = new ArrayList<>();
        options.add("yyyy/MM/dd HH-mm-ss");
        DateTokenConverter<Object> converter = createAndStart(options);

        String expectedRegex = new DatePatternToRegexUtil("yyyy/MM/dd HH-mm-ss").toRegex();
        assertEquals(expectedRegex, converter.toRegex());
    }
}

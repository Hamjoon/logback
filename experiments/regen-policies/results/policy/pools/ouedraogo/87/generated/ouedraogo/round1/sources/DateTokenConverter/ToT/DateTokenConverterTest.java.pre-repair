package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class DateTokenConverterTest {

    /**
     * Helper that creates a fresh {@link DateTokenConverter} and starts it with the given option list.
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
    public void testStartWithDefaultPattern() {
        // no options → default pattern, primary = true, no zone
        DateTokenConverter<Object> conv = createAndStart(null);

        assertEquals(CoreConstants.DAILY_DATE_PATTERN, conv.getDatePattern());
        assertNull(conv.getZoneId());
        assertTrue(conv.isPrimary());

        // Verify that the formatted string matches the generated regex
        Date now = new Date();
        String formatted = conv.convert(now);
        String regex = conv.toRegex();
        assertTrue("Formatted date should match regex", Pattern.matches(regex, formatted));
    }

    @Test
    public void testStartWithCustomPatternAndZone() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        String zone = "UTC";
        List<String> opts = Arrays.asList(pattern, zone);
        DateTokenConverter<Object> conv = createAndStart(opts);

        assertEquals(pattern, conv.getDatePattern());
        assertEquals(ZoneId.of(zone), conv.getZoneId());
        assertTrue(conv.isPrimary());

        // Use the same pattern/zone with Java's formatter to compute the expected string
        Instant instant = Instant.ofEpochSecond(0); // 1970‑01‑01T00:00:00Z
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.of(zone));
        String expected = dtf.format(instant);

        assertEquals(expected, conv.convert(instant));
        assertEquals(expected, conv.convert(new Date(0L)));
    }

    @Test
    public void testStartWithAuxiliaryTokenMakesConverterNonPrimary() {
        List<String> opts = Arrays.asList(CoreConstants.DAILY_DATE_PATTERN, DateTokenConverter.AUXILIARY_TOKEN);
        DateTokenConverter<Object> conv = createAndStart(opts);

        assertFalse("Converter should be marked as non‑primary when AUX token is present", conv.isPrimary());
        // other properties remain sane
        assertEquals(CoreConstants.DAILY_DATE_PATTERN, conv.getDatePattern());
    }

    @Test
    public void testConvertDate() {
        String pattern = "yyyyMMdd";
        DateTokenConverter<Object> conv = createAndStart(Collections.singletonList(pattern));

        Date date = new Date(1638316800000L); // 2021‑12‑01T00:00:00Z
        String expected = DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.systemDefault()).format(date.toInstant());
        assertEquals(expected, conv.convert(date));
    }

    @Test
    public void testConvertInstant() {
        String pattern = "dd/MM/yyyy HH:mm";
        DateTokenConverter<Object> conv = createAndStart(Collections.singletonList(pattern));

        Instant instant = Instant.parse("2022-03-15T12:30:00Z");
        String expected = DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.systemDefault()).format(instant);
        assertEquals(expected, conv.convert(instant));
    }

    @Test
    public void testConvertObjectWithDate() {
        DateTokenConverter<Object> conv = createAndStart(null);
        Date now = new Date();
        assertEquals(conv.convert(now), conv.convert((Object) now));
    }

    @Test
    public void testConvertObjectWithInstant() {
        DateTokenConverter<Object> conv = createAndStart(null);
        Instant instant = Instant.now();
        assertEquals(conv.convert(instant), conv.convert((Object) instant));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObjectNullThrows() {
        DateTokenConverter<Object> conv = createAndStart(null);
        conv.convert((Object) null);
    }

    @Test
    public void testConvertObjectUnsupportedThrows() {
        DateTokenConverter<Object> conv = createAndStart(null);
        try {
            conv.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
        }
    }

    @Test
    public void testIsApplicable() {
        DateTokenConverter<Object> conv = createAndStart(null);
        assertTrue(conv.isApplicable(new Date()));
        assertTrue(conv.isApplicable(Instant.now()));
        assertFalse(conv.isApplicable("string"));
        assertFalse(conv.isApplicable(123));
    }

    @Test
    public void testToRegexProducesMatchingPattern() {
        String pattern = "yyyy-MM-dd";
        DateTokenConverter<Object> conv = createAndStart(Collections.singletonList(pattern));

        String regex = conv.toRegex();
        // The regex generated by DatePatternToRegexUtil should match a correctly formatted date.
        String formatted = conv.convert(new Date(0L)); // epoch start
        assertTrue("Regex should match the formatted date", Pattern.matches(regex, formatted));

        // Also ensure that an obviously wrong string does not match.
        assertFalse(Pattern.matches(regex, "invalid-date"));
    }

    @Test
    public void testGetterMethods() {
        String pattern = "MM/dd/yyyy";
        String zone = "America/New_York";
        List<String> opts = Arrays.asList(pattern, zone);
        DateTokenConverter<Object> conv = createAndStart(opts);

        assertEquals(pattern, conv.getDatePattern());
        assertEquals(ZoneId.of(zone), conv.getZoneId());
    }
}

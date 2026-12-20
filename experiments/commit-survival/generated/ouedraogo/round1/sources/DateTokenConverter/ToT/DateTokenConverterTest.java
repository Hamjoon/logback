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
import java.util.Locale;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DateTokenConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>default initialization (no options)</li>
 *   <li>custom date pattern handling</li>
 *   <li>time‑zone support</li>
 *   <li>auxiliary token flag</li>
 *   <li>conversion of {@link Date}, {@link Instant} and generic {@code Object}</li>
 *   <li>error handling for {@code null} and unsupported types</li>
 *   <li>applicability checks</li>
 *   <li>regex generation and verification</li>
 * </ul>
 *
 * No mocking frameworks are used – every object is created via its public
 * constructors or the API exposed by the super‑classes.
 */
public class DateTokenConverterTest {

    /**
     * Helper that creates a fresh {@link DateTokenConverter} with the supplied
     * option list and starts it.
     */
    private DateTokenConverter<Object> createAndStart(List<String> options) {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        if (options != null) {
            converter.setOptionList(options);
        }
        converter.start();
        return converter;
    }

    /* --------------------------------------------------------------------- */
    /* 1. start() – default behaviour (no options)                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void start_Defaults_NoOptions() {
        DateTokenConverter<Object> conv = createAndStart(null);

        // default pattern comes from CoreConstants.DAILY_DATE_PATTERN
        assertEquals(CoreConstants.DAILY_DATE_PATTERN, conv.getDatePattern());

        // no zone supplied → null (CachingDateFormatter will use system default)
        assertNull(conv.getZoneId());

        // primary by default
        assertTrue(conv.isPrimary());

        // the internal CachingDateFormatter must be non‑null
        // (indirect verification – we call convert and expect no NPE)
        Date now = new Date();
        assertNotNull(conv.convert(now));
    }

    /* --------------------------------------------------------------------- */
    /* 2. start() – custom pattern and explicit zone                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void start_CustomPatternAndZone() {
        List<String> opts = Arrays.asList("yyyy-MM-dd HH:mm:ss", "UTC");
        DateTokenConverter<Object> conv = createAndStart(opts);

        assertEquals("yyyy-MM-dd HH:mm:ss", conv.getDatePattern());
        assertEquals(ZoneId.of("UTC"), conv.getZoneId());
        assertTrue(conv.isPrimary());

        // epoch 0 should be formatted as 1970‑01‑01 00:00:00 in UTC
        Date epoch = new Date(0L);
        assertEquals("1970-01-01 00:00:00", conv.convert(epoch));
    }

    /* --------------------------------------------------------------------- */
    /* 3. start() – auxiliary token flag                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void start_AuxiliaryToken_MarksNotPrimary() {
        List<String> opts = Arrays.asList("yyyyMMdd", "AUX");
        DateTokenConverter<Object> conv = createAndStart(opts);

        assertFalse(conv.isPrimary());
    }

    /* --------------------------------------------------------------------- */
    /* 4. convert(Date) – formatting respects zone                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void convertDate_RespectsZone() {
        // New York is UTC‑5 (standard time) – 1970‑01‑01 00:00:00Z becomes 1969‑12‑31 19:00:00
        List<String> opts = Arrays.asList("yyyy-MM-dd HH:mm:ss", "America/New_York");
        DateTokenConverter<Object> conv = createAndStart(opts);

        Date epoch = new Date(0L);
        assertEquals("1969-12-31 19:00:00", conv.convert(epoch));
    }

    /* --------------------------------------------------------------------- */
    /* 5. convert(Instant) – same behaviour as Date conversion               */
    /* --------------------------------------------------------------------- */
    @Test
    public void convertInstant_EqualToDateConversion() {
        List<String> opts = Arrays.asList("yyyy/MM/dd HH:mm", "UTC");
        DateTokenConverter<Object> conv = createAndStart(opts);

        Instant instant = Instant.ofEpochMilli(1_600_000_000_000L); // 2020‑09‑13 12:26:40 UTC
        String expected = "2020/09/13 12:26";
        assertEquals(expected, conv.convert(instant));
    }

    /* --------------------------------------------------------------------- */
    /* 6. convert(Object) – null argument                                      */
    /* --------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void convertObject_Null_Throws() {
        DateTokenConverter<Object> conv = createAndStart(null);
        conv.convert((Object) null); // should throw
    }

    /* --------------------------------------------------------------------- */
    /* 7. convert(Object) – unsupported type                                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void convertObject_UnsupportedType_Throws() {
        DateTokenConverter<Object> conv = createAndStart(null);
        try {
            conv.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* 8. isApplicable – true for Date and Instant, false otherwise          */
    /* --------------------------------------------------------------------- */
    @Test
    public void isApplicable_VariousTypes() {
        DateTokenConverter<Object> conv = createAndStart(null);

        assertTrue(conv.isApplicable(new Date()));
        assertTrue(conv.isApplicable(Instant.now()));
        assertFalse(conv.isApplicable("string"));
        assertFalse(conv.isApplicable(123));
        assertFalse(conv.isApplicable(null));
    }

    /* --------------------------------------------------------------------- */
    /* 9. toRegex – generated regex matches formatted output                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void toRegex_MatchesFormattedDate() {
        // Use a pattern that contains year, month, day and literal dashes
        List<String> opts = Arrays.asList("yyyy-MM-dd");
        DateTokenConverter<Object> conv = createAndStart(opts);

        String regex = conv.toRegex();
        assertNotNull(regex);
        // format a sample date
        Date sample = new Date(1_600_000_000_000L); // 2020‑09‑13
        String formatted = conv.convert(sample);

        // The formatted string must satisfy the regex
        assertTrue("Formatted date '" + formatted + "' does not match regex '" + regex + "'",
                formatted.matches(regex));
    }

    /* --------------------------------------------------------------------- */
    /* 10. getDatePattern / getZoneId expose the values set in start()       */
    /* --------------------------------------------------------------------- */
    @Test
    public void getters_ReflectStartConfiguration() {
        List<String> opts = Arrays.asList("dd/MM/yyyy HH:mm:ss", "Europe/Paris");
        DateTokenConverter<Object> conv = createAndStart(opts);

        assertEquals("dd/MM/yyyy HH:mm:ss", conv.getDatePattern());
        assertEquals(ZoneId.of("Europe/Paris"), conv.getZoneId());
    }

    /* --------------------------------------------------------------------- */
    /* 11. start() – multiple options: pattern, AUX token, and zone          */
    /* --------------------------------------------------------------------- */
    @Test
    public void start_MultipleOptions_OrderIrrelevant() {
        // pattern first, then AUX, then zone
        List<String> opts = Arrays.asList("MM-dd-yyyy", "AUX", "Asia/Tokyo");
        DateTokenConverter<Object> conv = createAndStart(opts);

        assertEquals("MM-dd-yyyy", conv.getDatePattern());
        assertEquals(ZoneId.of("Asia/Tokyo"), conv.getZoneId());
        assertFalse(conv.isPrimary());
    }

    /* --------------------------------------------------------------------- */
    /* 12. verify that start() correctly handles an empty option list (no pattern) */
    /* --------------------------------------------------------------------- */
    @Test
    public void start_EmptyOptionList_UsesDefaultPattern() {
        List<String> opts = Arrays.asList(); // empty list
        DateTokenConverter<Object> conv = createAndStart(opts);

        assertEquals(CoreConstants.DAILY_DATE_PATTERN, conv.getDatePattern());
        assertNull(conv.getZoneId());
    }

    /* --------------------------------------------------------------------- */
    /* 13. convert(Date) – sanity check for locale‑independent formatting      */
    /* --------------------------------------------------------------------- */
    @Test
    public void convertDate_LocaleIndependence() {
        // The formatter does not expose locale, but we can still ensure the output
        // contains only digits and separators defined by the pattern.
        List<String> opts = Arrays.asList("yyyyMMddHHmmss");
        DateTokenConverter<Object> conv = createAndStart(opts);

        Date now = new Date();
        String result = conv.convert(now);
        // Expect exactly 14 digits
        assertEquals(14, result.length());
        assertTrue(result.matches("\\d{14}"));
    }
}

package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.DateTimeException;
import java.util.Locale;

/**
 * Comprehensive JUnit‑4 test suite for {@link CachingDateFormatter}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>Basic functionality of {@code format(long)}</li>
 *   <li>Caching behaviour (same timestamp → same cached string instance)</li>
 *   <li>Cache refresh when the timestamp changes</li>
 *   <li>Locale and ZoneId handling</li>
 *   <li>Edge‑case and exceptional inputs (null pattern, invalid pattern, out‑of‑range timestamps)</li>
 * </ul>
 */
public class CachingDateFormatterTest {

    // ----------------------------------------------------------------------
    // Helper – a deterministic timestamp (2021‑03‑14 15:09:26.123 UTC)
    // ----------------------------------------------------------------------
    private static final long FIXED_EPOCH_MILLIS = 1615734566123L;
    private static final Instant FIXED_INSTANT = Instant.ofEpochMilli(FIXED_EPOCH_MILLIS);

    // ----------------------------------------------------------------------
    // 1. Constructor tests
    // ----------------------------------------------------------------------
    @Test
    public void constructor_WithPatternOnly_UsesSystemDefaultZoneAndLocale() {
        // Use a pattern that includes milliseconds to make the result unambiguous
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        // Build the expected string with the same settings the class should have used
        DateTimeFormatter expectedDtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(ZoneId.systemDefault())
                .withLocale(Locale.getDefault());

        String expected = expectedDtf.format(FIXED_INSTANT);
        String actual = formatter.format(FIXED_EPOCH_MILLIS);
        assertEquals("Formatter should use system default zone and locale when none are supplied",
                expected, actual);
    }

    @Test
    public void constructor_WithPatternAndZone_UsesGivenZone() {
        String pattern = "yyyy-MM-dd HH:mm:ss";
        ZoneId utc = ZoneId.of("UTC");

        CachingDateFormatter formatter = new CachingDateFormatter(pattern, utc);

        DateTimeFormatter expectedDtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(utc)
                .withLocale(Locale.getDefault());

        String expected = expectedDtf.format(FIXED_INSTANT);
        String actual = formatter.format(FIXED_EPOCH_MILLIS);
        assertEquals("Formatter should honour the supplied ZoneId", expected, actual);
    }

    @Test
    public void constructor_WithPatternZoneAndLocale_UsesGivenLocale() {
        String pattern = "EEEE, MMM d, yyyy HH:mm:ss";
        ZoneId utc = ZoneId.of("UTC");
        Locale french = Locale.FRENCH;

        CachingDateFormatter formatter = new CachingDateFormatter(pattern, utc, french);

        DateTimeFormatter expectedDtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(utc)
                .withLocale(french);

        String expected = expectedDtf.format(FIXED_INSTANT);
        String actual = formatter.format(FIXED_EPOCH_MILLIS);
        assertEquals("Formatter should honour the supplied Locale", expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_NullPattern_ThrowsNullPointerException() {
        new CachingDateFormatter(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_InvalidPattern_ThrowsIllegalArgumentException() {
        // The pattern "invalid-" is not a valid DateTimeFormatter pattern
        new CachingDateFormatter("invalid-");
    }

    // ----------------------------------------------------------------------
    // 2. Basic format() tests
    // ----------------------------------------------------------------------
    @Test
    public void format_ReturnsCorrectString_ForGivenTimestamp() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        String result = formatter.format(FIXED_EPOCH_MILLIS);

        DateTimeFormatter expectedDtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(ZoneId.systemDefault())
                .withLocale(Locale.getDefault());

        assertEquals("Formatted string should match DateTimeFormatter output",
                expectedDtf.format(FIXED_INSTANT), result);
    }

    // ----------------------------------------------------------------------
    // 3. Caching behaviour tests
    // ----------------------------------------------------------------------
    @Test
    public void format_SameTimestamp_ReturnsSameCachedStringInstance() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        String firstCall = formatter.format(FIXED_EPOCH_MILLIS);
        String secondCall = formatter.format(FIXED_EPOCH_MILLIS);

        // The implementation caches the string instance for the duration of a millisecond.
        // Therefore the two returned references must be identical (==), not just equal.
        assertSame("When the timestamp does not change, format() should return the cached string instance",
                firstCall, secondCall);
    }

    @Test
    public void format_DifferentTimestamp_UpdatesCache() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        long t1 = FIXED_EPOCH_MILLIS;
        long t2 = t1 + 1; // next millisecond

        String first = formatter.format(t1);
        String second = formatter.format(t2);

        assertNotEquals("A different timestamp must produce a different formatted string", first, second);
        // Also ensure that the second call does not return the same object reference
        assertNotSame("Cache must be refreshed for a new timestamp", first, second);
    }

    // ----------------------------------------------------------------------
    // 4. Edge‑case / exceptional inputs for format()
    // ----------------------------------------------------------------------
    @Test(expected = DateTimeException.class)
    public void format_TimestampOutOfRange_ThrowsDateTimeException() {
        // Instant.ofEpochMilli throws DateTimeException for values outside the supported range.
        // Use a value far beyond Long.MAX_VALUE milliseconds (practically impossible but triggers the exception)
        long outOfRange = Long.MAX_VALUE;
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd");
        formatter.format(outOfRange);
    }

    @Test
    public void format_NegativeTimestamp_FormatsCorrectly() {
        // Negative timestamps represent dates before the Unix epoch.
        long beforeEpoch = -123456789L; // approx 1966‑02‑02 02:26:51.211 UTC
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS", ZoneId.of("UTC"));

        String result = formatter.format(beforeEpoch);
        String expected = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
                .withZone(ZoneId.of("UTC"))
                .format(Instant.ofEpochMilli(beforeEpoch));

        assertEquals("Formatter should correctly handle negative (pre‑epoch) timestamps", expected, result);
    }

    // ----------------------------------------------------------------------
    // 5. Verify that Locale fallback works when null is supplied
    // ----------------------------------------------------------------------
    @Test
    public void constructor_NullLocale_UsesDefaultLocale() {
        String pattern = "EEEE, MMM d, yyyy";
        ZoneId utc = ZoneId.of("UTC");

        // Explicitly pass null for Locale
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, utc, null);

        DateTimeFormatter expectedDtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(utc)
                .withLocale(Locale.getDefault());

        String expected = expectedDtf.format(FIXED_INSTANT);
        String actual = formatter.format(FIXED_EPOCH_MILLIS);
        assertEquals("When Locale is null the formatter should fall back to Locale.getDefault()", expected, actual);
    }
}

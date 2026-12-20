package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Unit tests for {@link CachingDateFormatter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct formatting based on pattern, zone and locale.</li>
 *   <li>Cache reuse when the same millisecond timestamp is formatted multiple times.</li>
 *   <li>Cache invalidation when the timestamp changes.</li>
 *   <li>Behaviour when {@code null} zone or locale arguments are supplied.</li>
 * </ul>
 */
public class CachingDateFormatterTest {

    /**
     * Verify that the formatter returns the expected string for a known instant,
     * using an explicit pattern, zone and locale.
     */
    @Test
    public void testPatternZoneAndLocaleFormatting() {
        // Arrange
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS z";
        ZoneId zone = ZoneId.of("America/New_York");
        Locale locale = Locale.US;
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, zone, locale);

        // A fixed instant (2021‑03‑14 07:30:15.123 UTC)
        long epochMilli = 1615709415123L;
        Instant instant = Instant.ofEpochMilli(epochMilli);

        // Expected string using the same configuration directly via DateTimeFormatter
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(zone)
                .withLocale(locale);
        String expected = dtf.format(instant);

        // Act
        String actual = formatter.format(epochMilli);

        // Assert
        assertEquals("Formatted output must match the reference formatter", expected, actual);
    }

    /**
     * Verify that when the same millisecond timestamp is formatted twice,
     * the cached string instance is returned (reference equality).
     */
    @Test
    public void testCacheReuseWithinSameMillisecond() {
        // Arrange
        String pattern = "HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        long now = System.currentTimeMillis();

        // Act
        String first = formatter.format(now);
        String second = formatter.format(now);

        // Assert
        assertSame("Result should be cached and therefore the same object reference", first, second);
    }

    /**
     * Verify that when the timestamp changes, the cache is refreshed and a new
     * string (different reference) is produced.
     */
    @Test
    public void testCacheRefreshWhenTimestampChanges() {
        // Arrange
        String pattern = "HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        long ts1 = 1_600_000_000_000L; // arbitrary millisecond
        long ts2 = ts1 + 1; // next millisecond

        // Act
        String first = formatter.format(ts1);
        String second = formatter.format(ts2);

        // Assert
        assertNotEquals("Different timestamps must yield different formatted values", first, second);
        assertNotSame("Different timestamps must not return the same cached reference", first, second);
    }

    /**
     * Verify that locale influences the formatted output when the pattern
     * contains locale‑sensitive symbols (e.g., month name).
     */
    @Test
    public void testLocaleEffectOnFormatting() {
        // Arrange
        String pattern = "dd MMM yyyy";
        ZoneId zone = ZoneId.of("UTC");

        CachingDateFormatter usFormatter = new CachingDateFormatter(pattern, zone, Locale.US);
        CachingDateFormatter frFormatter = new CachingDateFormatter(pattern, zone, Locale.FRANCE);

        long epochMilli = 1622505600000L; // 2021‑06‑01 00:00:00 UTC
        Instant instant = Instant.ofEpochMilli(epochMilli);

        DateTimeFormatter usDtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(zone)
                .withLocale(Locale.US);
        DateTimeFormatter frDtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(zone)
                .withLocale(Locale.FRANCE);

        String expectedUs = usDtf.format(instant);
        String expectedFr = frDtf.format(instant);

        // Act
        String actualUs = usFormatter.format(epochMilli);
        String actualFr = frFormatter.format(epochMilli);

        // Assert
        assertEquals("US locale formatting must match expected", expectedUs, actualUs);
        assertEquals("French locale formatting must match expected", expectedFr, actualFr);
        assertNotEquals("US and French formatted strings must differ", actualUs, actualFr);
    }

    /**
     * Verify that when {@code null} zone is supplied, the formatter falls back
     * to the system default zone. The test uses the current system default zone
     * to build the expected string.
     */
    @Test
    public void testDefaultZoneWhenNullProvided() {
        // Arrange
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS Z";
        ZoneId systemZone = ZoneId.systemDefault(); // expected fallback zone
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, null, Locale.US);

        long epochMilli = 1_640_995_123_456L; // arbitrary instant
        Instant instant = Instant.ofEpochMilli(epochMilli);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(systemZone)
                .withLocale(Locale.US);
        String expected = dtf.format(instant);

        // Act
        String actual = formatter.format(epochMilli);

        // Assert
        assertEquals("Formatter must use system default zone when null is supplied", expected, actual);
    }

    /**
     * Verify that when {@code null} locale is supplied, the formatter falls back
     * to {@link Locale#getDefault()}.
     */
    @Test
    public void testDefaultLocaleWhenNullProvided() {
        // Arrange
        String pattern = "dd MMMM yyyy";
        Locale defaultLocale = Locale.getDefault();
        ZoneId zone = ZoneId.of("UTC");
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, zone, null);

        long epochMilli = 1630454400000L; // 2021‑09‑01 00:00:00 UTC
        Instant instant = Instant.ofEpochMilli(epochMilli);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(zone)
                .withLocale(defaultLocale);
        String expected = dtf.format(instant);

        // Act
        String actual = formatter.format(epochMilli);

        // Assert
        assertEquals("Formatter must use default locale when null is supplied", expected, actual);
    }
}

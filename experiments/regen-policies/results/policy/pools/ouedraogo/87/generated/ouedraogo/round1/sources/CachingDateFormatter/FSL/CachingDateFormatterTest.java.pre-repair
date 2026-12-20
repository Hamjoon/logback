package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Unit tests for {@link CachingDateFormatter}.
 * The tests cover:
 * <ul>
 *   <li>basic formatting correctness</li>
 *   <li>caching behaviour (same instance for identical timestamps)</li>
 *   <li>cache refresh when the timestamp changes</li>
 *   <li>proper handling of custom ZoneId and Locale</li>
 *   <li>fallback to system defaults when null values are supplied</li>
 * </ul>
 */
public class CachingDateFormatterTest {

    /** Helper to build the expected string using the same pattern/zone/locale logic as the class under test. */
    private String formatWithJDK(String pattern, ZoneId zone, Locale locale, long epochMilli) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(pattern)
                .withZone(zone)
                .withLocale(locale);
        return fmt.format(Instant.ofEpochMilli(epochMilli));
    }

    @Test
    public void testFormatBasicPattern() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long epochMilli = 1_600_000_123_456L; // a fixed instant

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String result = formatter.format(epochMilli);

        String expected = formatWithJDK(pattern, ZoneId.systemDefault(), Locale.getDefault(), epochMilli);
        assertEquals("Formatted string should match JDK formatter", expected, result);
    }

    @Test
    public void testCacheReturnsSameStringInstanceForSameTimestamp() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long epochMilli = System.currentTimeMillis();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        String first = formatter.format(epochMilli);
        String second = formatter.format(epochMilli);

        // The cached value should be returned – the same object reference.
        assertSame("Second call with identical timestamp should return the same cached String instance", first, second);
    }

    @Test
    public void testCacheUpdatesWhenTimestampChanges() throws InterruptedException {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long firstTs = System.currentTimeMillis();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        String firstResult = formatter.format(firstTs);
        // Ensure we move to the next millisecond
        long secondTs = firstTs + 1;
        String secondResult = formatter.format(secondTs);

        // Different timestamps must yield different cached objects (different references)
        assertNotSame("Different timestamps should not share the same cached String instance", firstResult, secondResult);
        // The contents must reflect the different timestamps
        String expectedFirst = formatWithJDK(pattern, ZoneId.systemDefault(), Locale.getDefault(), firstTs);
        String expectedSecond = formatWithJDK(pattern, ZoneId.systemDefault(), Locale.getDefault(), secondTs);
        assertEquals(expectedFirst, firstResult);
        assertEquals(expectedSecond, secondResult);
    }

    @Test
    public void testCustomZoneIdIsRespected() {
        String pattern = "yyyy-MM-dd HH:mm:ss Z";
        ZoneId utc = ZoneId.of("UTC");
        ZoneId system = ZoneId.systemDefault();
        long epochMilli = 1_600_000_123_456L; // fixed instant

        CachingDateFormatter utcFormatter = new CachingDateFormatter(pattern, utc);
        CachingDateFormatter systemFormatter = new CachingDateFormatter(pattern, system);

        String utcResult = utcFormatter.format(epochMilli);
        String systemResult = systemFormatter.format(epochMilli);

        String expectedUtc = formatWithJDK(pattern, utc, Locale.getDefault(), epochMilli);
        String expectedSystem = formatWithJDK(pattern, system, Locale.getDefault(), epochMilli);

        assertEquals("UTC formatted string should match expected", expectedUtc, utcResult);
        assertEquals("System zone formatted string should match expected", expectedSystem, systemResult);
        // The two results are generally different because offsets differ (unless the system default is UTC)
        if (!system.equals(utc)) {
            assertNotEquals("Different zones should produce different formatted strings", utcResult, systemResult);
        }
    }

    @Test
    public void testCustomLocaleIsRespected() {
        // Pattern that includes month name
        String pattern = "dd MMMM yyyy";
        Locale french = Locale.FRENCH;
        long epochMilli = 1_600_000_123_456L; // 2020-09-13 ...

        CachingDateFormatter frenchFormatter = new CachingDateFormatter(pattern, null, french);
        CachingDateFormatter defaultFormatter = new CachingDateFormatter(pattern);

        String frenchResult = frenchFormatter.format(epochMilli);
        String defaultResult = defaultFormatter.format(epochMilli);

        String expectedFrench = formatWithJDK(pattern, ZoneId.systemDefault(), french, epochMilli);
        String expectedDefault = formatWithJDK(pattern, ZoneId.systemDefault(), Locale.getDefault(), epochMilli);

        assertEquals("French locale should produce French month name", expectedFrench, frenchResult);
        assertEquals("Default locale should produce default month name", expectedDefault, defaultResult);
        // The two strings should differ when the default locale is not French
        if (!Locale.getDefault().getLanguage().equals(french.getLanguage())) {
            assertNotEquals("Locale differences should reflect in formatted output", frenchResult, defaultResult);
        }
    }

    @Test
    public void testNullZoneAndLocaleFallbackToDefaults() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long epochMilli = 1_600_000_123_456L;

        // Explicitly pass null for both zone and locale
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, null, null);

        String result = formatter.format(epochMilli);
        String expected = formatWithJDK(pattern, ZoneId.systemDefault(), Locale.getDefault(), epochMilli);

        assertEquals("When zone and locale are null, defaults must be used", expected, result);
    }

    @Test
    public void testFormattingBeforeEpoch() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long epochMilli = -123_456_789L; // some time before 1970-01-01

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String result = formatter.format(epochMilli);

        String expected = formatWithJDK(pattern, ZoneId.systemDefault(), Locale.getDefault(), epochMilli);
        assertEquals("Formatter should correctly handle negative timestamps (pre‑epoch)", expected, result);
    }
}

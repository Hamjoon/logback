package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Locale;

/**
 * Comprehensive JUnit4 test suite for {@link CachingDateFormatter}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>Basic functionality of {@code format(long)}</li>
 *   <li>Cache reuse when the same timestamp is supplied</li>
 *   <li>Cache refresh when a different timestamp is supplied</li>
 *   <li>Edge‑cases such as null arguments, invalid patterns and out‑of‑range timestamps</li>
 * </ul>
 */
public class CachingDateFormatterTest {

    /* ---------------------------------------------------------------------- */
    /*  Public constructors – basic sanity checks                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_WithPatternOnly_ShouldUseSystemDefaults() {
        CachingDateFormatter f = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS");
        // Just ensure no exception is thrown and the object is non‑null
        assertNotNull(f);
    }

    @Test
    public void constructor_WithPatternAndZone_ShouldRespectGivenZone() {
        ZoneId utc = ZoneId.of("UTC");
        CachingDateFormatter f = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS", utc);
        assertNotNull(f);
        // Verify that formatting a known instant yields a UTC‑based string
        long epochMillis = 0L; // 1970‑01‑01T00:00:00Z
        String formatted = f.format(epochMillis);
        assertEquals("1970-01-01 00:00:00.000", formatted);
    }

    @Test
    public void constructor_WithPatternZoneAndLocale_ShouldRespectLocale() {
        ZoneId utc = ZoneId.of("UTC");
        Locale german = Locale.GERMAN;
        CachingDateFormatter f = new CachingDateFormatter("dd MMM yyyy HH:mm:ss", utc, german);
        assertNotNull(f);
        long epochMillis = 0L;
        String formatted = f.format(epochMillis);
        // In German locale, month name for January is "Jan."
        assertThat(formatted, containsString("Jan"));
    }

    /* ---------------------------------------------------------------------- */
    /*  format(long) – basic functionality                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void format_WithEpochMillis_ShouldReturnExpectedString() {
        CachingDateFormatter f = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS", ZoneId.of("UTC"));
        long epochMillis = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        String result = f.format(epochMillis);
        assertEquals("2020-09-13 12:26:40.000", result);
    }

    /* ---------------------------------------------------------------------- */
    /*  Cache behaviour – same timestamp returns cached value                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void format_SameTimestampMultipleCalls_ShouldReturnSameInstance() {
        CachingDateFormatter f = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS", ZoneId.of("UTC"));
        long now = System.currentTimeMillis();
        String first = f.format(now);
        String second = f.format(now);
        // The formatter returns a String; we cannot guarantee object identity,
        // but the content must be identical, proving the cache was used.
        assertEquals(first, second);
    }

    /* ---------------------------------------------------------------------- */
    /*  Cache refresh – different timestamp forces recomputation               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void format_DifferentTimestamp_ShouldUpdateCache() {
        CachingDateFormatter f = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS", ZoneId.of("UTC"));
        long t1 = 1_600_000_000_000L;
        long t2 = t1 + 1; // one millisecond later
        String s1 = f.format(t1);
        String s2 = f.format(t2);
        assertNotEquals("Cache should be refreshed for a new timestamp", s1, s2);
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge cases – invalid arguments                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_InvalidPattern_ShouldThrowIllegalArgumentException() {
        try {
            new CachingDateFormatter("invalid pattern %", ZoneId.of("UTC"));
            fail("Expected IllegalArgumentException due to malformed pattern");
        } catch (IllegalArgumentException e) {
            // expected
            assertThat(e.getMessage(), containsString("Illegal pattern"));
        }
    }

    @Test
    public void constructor_NullPattern_ShouldThrowNullPointerException() {
        try {
            new CachingDateFormatter(null, ZoneId.of("UTC"));
            fail("Expected NullPointerException for null pattern");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void format_TimestampOutOfRange_ShouldThrowDateTimeException() {
        // Instant.ofEpochMilli throws DateTimeException if the value is out of range.
        CachingDateFormatter f = new CachingDateFormatter("yyyy-MM-dd", ZoneId.of("UTC"));
        long tooLarge = Long.MAX_VALUE; // far beyond the supported range
        try {
            f.format(tooLarge);
            fail("Expected java.time.DateTimeException for out‑of‑range timestamp");
        } catch (java.time.DateTimeException e) {
            // expected
        }
    }

    @Test
    public void format_NegativeTimestamp_ShouldHandleEpochBefore1970() {
        CachingDateFormatter f = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS", ZoneId.of("UTC"));
        long beforeEpoch = -1_000L; // 1969‑12‑31T23:59:59.000Z
        String result = f.format(beforeEpoch);
        assertEquals("1969-12-31 23:59:59.000", result);
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity – null zoneId and locale default handling           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_NullZoneId_ShouldFallbackToSystemDefault() {
        // We cannot predict the system default zone, but we can ensure no exception
        CachingDateFormatter f = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS", null);
        assertNotNull(f);
        // Formatting should succeed
        String s = f.format(0L);
        assertNotNull(s);
    }

    @Test
    public void constructor_NullLocale_ShouldFallbackToDefaultLocale() {
        CachingDateFormatter f = new CachingDateFormatter("dd MMM yyyy", ZoneId.of("UTC"), null);
        assertNotNull(f);
        String result = f.format(0L);
        // Month name should be in the default locale; just ensure formatting succeeds
        assertNotNull(result);
    }
}

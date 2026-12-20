package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.time.ZoneId;
import java.util.Locale;

/**
 * Test suite for {@link CachingDateFormatter}.
 *
 * Steps performed:
 * 1. List of public methods (including constructors):
 *    - CachingDateFormatter(String pattern)
 *    - CachingDateFormatter(String pattern, ZoneId zoneId)
 *    - CachingDateFormatter(String pattern, ZoneId zoneId, Locale locale)
 *    - String format(long now)
 *
 * 2. Basic functionality tests for each public method.
 * 3. Identification of edge‑case and exception scenarios.
 * 4. Additional tests covering those edge cases.
 */
public class CachingDateFormatterTest {

    /* -------------------------------------------------------------
     * Basic tests for constructors
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorWithPatternOnly() {
        // Simple pattern, default zone and locale
        CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS");
        assertNotNull(fmt);
        // format a known instant and verify it does not throw
        String result = fmt.format(0L);
        assertNotNull(result);
    }

    @Test
    public void testConstructorWithPatternAndZone() {
        ZoneId utc = ZoneId.of("UTC");
        CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss", utc);
        assertNotNull(fmt);
        // epoch (0) in UTC should be 1970-01-01 00:00:00
        assertEquals("1970-01-01 00:00:00", fmt.format(0L));
    }

    @Test
    public void testConstructorWithPatternZoneAndLocale() {
        ZoneId paris = ZoneId.of("Europe/Paris");
        Locale french = Locale.FRENCH;
        CachingDateFormatter fmt = new CachingDateFormatter("dd MMM uuuu HH:mm", paris, french);
        assertNotNull(fmt);
        // 1 Jan 2020 12:34 UTC => 13:34 in Paris (CET +1)
        long ts = java.time.Instant.parse("2020-01-01T12:34:00Z").toEpochMilli();
        String formatted = fmt.format(ts);
        // Expected string in French locale: "01 janv. 2020 13:34"
        assertEquals("01 janv. 2020 13:34", formatted);
    }

    /* -------------------------------------------------------------
     * Basic test for format()
     * ------------------------------------------------------------- */

    @Test
    public void testFormatReturnsStringForGivenTimestamp() {
        CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd");
        String s = fmt.format(1_600_000_000_000L); // some arbitrary epoch millis
        assertNotNull(s);
        // Verify the string matches the pattern (simple sanity check)
        assertThat(s, matchesPattern("\\d{4}-\\d{2}-\\d{2}"));
    }

    /* -------------------------------------------------------------
     * Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorNullPatternThrowsNPE() {
        // DateTimeFormatter.ofPattern(null) triggers NPE
        new CachingDateFormatter(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidPatternThrowsIAE() {
        // Invalid pattern characters cause IllegalArgumentException
        new CachingDateFormatter("invalid_pattern_@@@");
    }

    @Test
    public void testFormatWithNegativeTimestamp() {
        // Negative epoch millis represent dates before 1970‑01‑01
        CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd");
        String beforeEpoch = fmt.format(-86_400_000L); // -1 day
        assertEquals("1969-12-31", beforeEpoch);
    }

    @Test
    public void testCachingBehaviourSameTimestamp() {
        CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS");
        long now = System.currentTimeMillis();

        String first = fmt.format(now);
        String second = fmt.format(now);

        // The cached string should be the *same* object reference
        assertSame("Result should be cached and same reference for identical timestamps",
                first, second);
    }

    @Test
    public void testCachingBehaviourDifferentTimestamp() {
        CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS");
        long t1 = 1_600_000_000_000L; // some instant
        long t2 = t1 + 1; // next millisecond

        String s1 = fmt.format(t1);
        String s2 = fmt.format(t2);

        // Different timestamps must produce *different* cached objects
        assertNotSame("Different timestamps should not share the same cached string reference",
                s1, s2);
        // And the textual values must differ
        assertNotEquals(s1, s2);
    }

    @Test
    public void testFormatUsesProvidedZoneId() {
        ZoneId tokyo = ZoneId.of("Asia/Tokyo"); // UTC+9
        CachingDateFormatter fmt = new CachingDateFormatter("yyyy-MM-dd HH:mm", tokyo);
        // Epoch 0 is 1970‑01‑01 09:00 in Tokyo
        assertEquals("1970-01-01 09:00", fmt.format(0L));
    }

    @Test
    public void testFormatUsesProvidedLocale() {
        Locale german = Locale.GERMAN;
        CachingDateFormatter fmt = new CachingDateFormatter("dd MMM uuuu", ZoneId.of("UTC"), german);
        long ts = java.time.Instant.parse("2021-07-15T00:00:00Z").toEpochMilli();
        // In German locale, month July is "Jul."
        assertEquals("15 Jul. 2021", fmt.format(ts));
    }

    /* -------------------------------------------------------------
     * Additional sanity checks for atomic cache update (indirect)
     * ------------------------------------------------------------- */

    @Test
    public void testCacheUpdatesWhenTimestampChanges() {
        CachingDateFormatter fmt = new CachingDateFormatter("HH:mm:ss.SSS");
        long t1 = 1_600_000_000_123L;
        long t2 = t1 + 500; // still same millisecond? actually +500 ms changes millisecond part
        String s1 = fmt.format(t1);
        String s2 = fmt.format(t2);
        // Since the timestamps differ, the cache must have been refreshed.
        assertNotSame(s1, s2);
    }
}

package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * JUnit 4 test suite for {@link CachingDateFormatter}.
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>Basic formatting functionality</li>
 *   <li>ZoneId and Locale handling</li>
 *   <li>Caching behaviour (same timestamp vs different timestamps)</li>
 *   <li>Edge‑case handling (null arguments, illegal pattern, negative timestamps)</li>
 * </ul>
 */
public class CachingDateFormatterTest {

    /* --------------------------------------------------------------
     * List of public methods (including constructors) of CachingDateFormatter
     * --------------------------------------------------------------
     *   public CachingDateFormatter(String pattern)
     *   public CachingDateFormatter(String pattern, ZoneId aZoneId)
     *   public CachingDateFormatter(String pattern, ZoneId aZoneId, Locale aLocale)
     *   public final String format(long now)
     * -------------------------------------------------------------- */

    /** Helper that creates a DateTimeFormatter identical to the one used inside CachingDateFormatter. */
    private DateTimeFormatter buildReferenceFormatter(String pattern, ZoneId zone, Locale locale) {
        Locale effectiveLocale = locale != null ? locale : Locale.getDefault();
        ZoneId effectiveZone = zone != null ? zone : ZoneId.systemDefault();
        return DateTimeFormatter.ofPattern(pattern).withZone(effectiveZone).withLocale(effectiveLocale);
    }

    /** ----------------------------------------------------------------
     *  Basic functionality tests
     *  ---------------------------------------------------------------- */

    @Test
    public void testFormatWithDefaultZoneAndLocale() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long now = System.currentTimeMillis();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String result = formatter.format(now);

        DateTimeFormatter reference = buildReferenceFormatter(pattern, null, null);
        String expected = reference.format(Instant.ofEpochMilli(now));

        assertEquals("Formatted string should match reference formatter", expected, result);
    }

    @Test
    public void testFormatWithCustomZone() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        ZoneId utc = ZoneId.of("UTC");
        long now = System.currentTimeMillis();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern, utc);
        String result = formatter.format(now);

        DateTimeFormatter reference = buildReferenceFormatter(pattern, utc, null);
        String expected = reference.format(Instant.ofEpochMilli(now));

        assertEquals("Formatted string with custom zone should match reference", expected, result);
    }

    @Test
    public void testFormatWithCustomLocale() {
        String pattern = "dd MMMM yyyy HH:mm:ss";
        Locale french = Locale.FRENCH;
        long now = System.currentTimeMillis();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern, null, french);
        String result = formatter.format(now);

        DateTimeFormatter reference = buildReferenceFormatter(pattern, null, french);
        String expected = reference.format(Instant.ofEpochMilli(now));

        assertEquals("Formatted string with custom locale should match reference", expected, result);
    }

    @Test
    public void testFormatWithAllCustomParameters() {
        String pattern = "EEE, dd MMM yyyy HH:mm:ss Z";
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        Locale japanese = Locale.JAPAN;
        long now = System.currentTimeMillis();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern, tokyo, japanese);
        String result = formatter.format(now);

        DateTimeFormatter reference = buildReferenceFormatter(pattern, tokyo, japanese);
        String expected = reference.format(Instant.ofEpochMilli(now));

        assertEquals("Formatted string with custom zone and locale should match reference", expected, result);
    }

    /** ----------------------------------------------------------------
     *  Caching behaviour tests
     *  ---------------------------------------------------------------- */

    @Test
    public void testCachingSameTimestampReturnsSameStringInstance() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long now = System.currentTimeMillis();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        String first = formatter.format(now);
        String second = formatter.format(now);

        // The formatter caches the string; both calls should return the exact same object.
        assertSame("Two calls with identical timestamp should return the same cached string instance", first, second);
    }

    @Test
    public void testCachingDifferentTimestampsUpdateCache() throws InterruptedException {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long t1 = System.currentTimeMillis();
        // Ensure a different millisecond value
        Thread.sleep(1);
        long t2 = System.currentTimeMillis();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);

        String first = formatter.format(t1);
        String second = formatter.format(t2);

        assertNotEquals("Different timestamps should produce different formatted strings", first, second);
        // Also verify that after the second call the cached value corresponds to t2
        String third = formatter.format(t2);
        assertSame("Repeated call with t2 should return the same instance as the second call", second, third);
    }

    /** ----------------------------------------------------------------
     *  Edge‑case and exception handling tests
     *  ---------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithInvalidPatternThrowsException() {
        // Pattern with unbalanced quotes triggers IllegalArgumentException from DateTimeFormatter.ofPattern
        new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS 'unclosed");
    }

    @Test
    public void testFormatWithNegativeTimestamp() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        long negativeNow = -123456789L; // before epoch

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String result = formatter.format(negativeNow);

        DateTimeFormatter reference = buildReferenceFormatter(pattern, null, null);
        String expected = reference.format(Instant.ofEpochMilli(negativeNow));

        assertEquals("Formatter should correctly handle negative timestamps (pre‑epoch)", expected, result);
    }

    @Test
    public void testConstructorWithNullZoneUsesSystemDefault() {
        String pattern = "yyyy-MM-dd";
        ZoneId systemDefault = ZoneId.systemDefault();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern, null);
        long now = System.currentTimeMillis();

        String result = formatter.format(now);
        DateTimeFormatter reference = buildReferenceFormatter(pattern, systemDefault, null);
        String expected = reference.format(Instant.ofEpochMilli(now));

        assertEquals("Null zone argument should fallback to system default zone", expected, result);
    }

    @Test
    public void testConstructorWithNullLocaleUsesDefaultLocale() {
        String pattern = "dd MMMM yyyy";
        Locale defaultLocale = Locale.getDefault();

        CachingDateFormatter formatter = new CachingDateFormatter(pattern, null, null);
        long now = System.currentTimeMillis();

        String result = formatter.format(now);
        DateTimeFormatter reference = buildReferenceFormatter(pattern, null, defaultLocale);
        String expected = reference.format(Instant.ofEpochMilli(now));

        assertEquals("Null locale argument should fallback to default locale", expected, result);
    }
}

package ch.qos.logback.core.util;

import org.junit.Test;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static org.junit.Assert.*;

public class CachingDateFormatterTest {

    /** 
     * List of public methods (including constructors) in {@link CachingDateFormatter}:
     * <ul>
     *   <li>public CachingDateFormatter(String pattern)</li>
     *   <li>public CachingDateFormatter(String pattern, ZoneId aZoneId)</li>
     *   <li>public CachingDateFormatter(String pattern, ZoneId aZoneId, Locale aLocale)</li>
     *   <li>public final String format(long now)</li>
     * </ul>
     */

    /**
     * Basic functionality test: format a known epoch millisecond using the default
     * system zone and default locale.
     */
    @Test
    public void testFormatBasicPattern() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        long epochMillis = 0L; // 1970-01-01T00:00:00Z

        // Expected value computed with the same DateTimeFormatter configuration
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(ZoneId.systemDefault())
                .withLocale(Locale.getDefault());

        String expected = dtf.format(java.time.Instant.ofEpochMilli(epochMillis));
        String actual = formatter.format(epochMillis);

        assertEquals("Formatted string should match expected value", expected, actual);
    }

    /**
     * Verify that calling {@code format} twice with the same timestamp returns the
     * cached string instance (reference equality) and the same content.
     */
    @Test
    public void testCachingSameTimestamp() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        long now = System.currentTimeMillis();

        String first = formatter.format(now);
        String second = formatter.format(now);

        // Content must be equal
        assertEquals(first, second);
        // Reference must be the same because the result is cached for the millisecond
        assertTrue("Cached string instances should be identical (==)", first == second);
    }

    /**
     * Verify that a different millisecond value forces a recomputation and that
     * the returned string differs from the previous cached value (unless the
     * formatted representation is coincidentally identical).
     */
    @Test
    public void testCachingDifferentTimestamp() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        long t1 = 1_600_000_000_000L; // some arbitrary instant
        long t2 = t1 + 1; // next millisecond

        String first = formatter.format(t1);
        String second = formatter.format(t2);

        // The formatted strings should not be equal because the millisecond part differs
        assertNotEquals("Different timestamps should yield different formatted strings", first, second);
    }

    /**
     * Constructor handling of null {@code ZoneId} and null {@code Locale}.
     * The formatter should fall back to system defaults.
     */
    @Test
    public void testConstructorWithNullZoneAndLocale() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        // Pass null for both zone and locale
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, null, null);
        long now = 1_234_567_890_123L;

        // Build the expected formatter manually using system defaults
        DateTimeFormatter expectedDtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(ZoneId.systemDefault())
                .withLocale(Locale.getDefault());

        String expected = expectedDtf.format(java.time.Instant.ofEpochMilli(now));
        String actual = formatter.format(now);

        assertEquals("Formatter with null zone/locale should use system defaults", expected, actual);
    }

    /**
     * Verify that a locale‑specific pattern is honoured. Here we format a month name
     * in French and compare it with a manually built formatter.
     */
    @Test
    public void testLocaleSpecificFormatting() {
        String pattern = "dd MMM yyyy";
        Locale french = Locale.FRENCH;
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, ZoneId.of("Europe/Paris"), french);
        long now = 1_600_000_000_000L; // 2020-09-13T12:26:40Z

        DateTimeFormatter expectedDtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(ZoneId.of("Europe/Paris"))
                .withLocale(french);

        String expected = expectedDtf.format(java.time.Instant.ofEpochMilli(now));
        String actual = formatter.format(now);

        assertEquals("Locale‑specific formatting should match expected French month name", expected, actual);
    }

    /**
     * Passing an invalid pattern string should cause {@link DateTimeFormatter}
     * to throw an {@link IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testInvalidPatternThrowsException() {
        // The pattern contains an illegal character 'Q'
        new CachingDateFormatter("yyyy-MM-dd QQQ");
    }

    /**
     * Passing a {@code null} pattern should result in a {@link NullPointerException}
     * from {@link DateTimeFormatter#ofPattern(String)}.
     */
    @Test(expected = NullPointerException.class)
    public void testNullPatternThrowsException() {
        new CachingDateFormatter(null);
    }

    /**
     * Ensure that a custom {@link ZoneId} is respected.
     */
    @Test
    public void testCustomZoneId() {
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS Z";
        ZoneId utc = ZoneId.of("UTC");
        CachingDateFormatter formatter = new CachingDateFormatter(pattern, utc);
        long now = 1_600_000_000_123L; // specific instant

        DateTimeFormatter expectedDtf = DateTimeFormatter.ofPattern(pattern)
                .withZone(utc)
                .withLocale(Locale.getDefault());

        String expected = expectedDtf.format(java.time.Instant.ofEpochMilli(now));
        String actual = formatter.format(now);

        assertEquals("Formatter should respect the supplied ZoneId", expected, actual);
    }

    /**
     * Verify that the internal cache is correctly initialized (timestamp = -1,
     * cachedStr = null) and that the first call populates it.
     */
    @Test
    public void testInitialCacheState() throws Exception {
        String pattern = "yyyy-MM-dd";
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        // Use reflection to inspect the private atomicReference field
        java.lang.reflect.Field refField = CachingDateFormatter.class.getDeclaredField("atomicReference");
        refField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.concurrent.atomic.AtomicReference<CachingDateFormatter.CacheTuple> atomicRef =
                (java.util.concurrent.atomic.AtomicReference<CachingDateFormatter.CacheTuple>) refField.get(formatter);

        CachingDateFormatter.CacheTuple initialTuple = atomicRef.get();
        assertEquals("Initial cached timestamp should be -1", -1L, initialTuple.lastTimestamp);
        assertNull("Initial cached string should be null", initialTuple.cachedStr);

        long now = 42L;
        String formatted = formatter.format(now);
        CachingDateFormatter.CacheTuple afterTuple = atomicRef.get();

        assertEquals("Cache timestamp should be updated after first format call", now, afterTuple.lastTimestamp);
        assertEquals("Cache string should be set after first format call", formatted, afterTuple.cachedStr);
    }
}

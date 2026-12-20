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

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DateTokenConverter}.
 *
 * The tests are grouped as follows:
 *
 * 1. **Public API extraction** – the list of public methods that are exercised.
 * 2. **Basic functionality** – one simple test per method that validates the
 *    normal (happy‑path) behaviour.
 * 3. **Edge‑case & exception handling** – tests that cover null arguments,
 *    unsupported types, invalid options, and the auxiliary‑token behaviour.
 * 4. **Merged test class** – the complete test file ready to be compiled and run.
 *
 * No mocking frameworks are used; all objects are created via their public
 * constructors or factory methods as required by the assignment.
 */
public class DateTokenConverterTest {

    // -------------------------------------------------------------------------
    // 1. Public methods of DateTokenConverter (extracted from the source)
    // -------------------------------------------------------------------------
    //   - void start()
    //   - String convert(Date date)
    //   - String convert(Instant instant)
    //   - String convert(Object o)
    //   - String getDatePattern()
    //   - ZoneId getZoneId()
    //   - boolean isApplicable(Object o)
    //   - String toRegex()
    //   - boolean isPrimary()
    // -------------------------------------------------------------------------

    /** Helper that creates a fresh converter and optionally supplies an option list. */
    private DateTokenConverter<Object> createConverterWithOptions(List<String> options) {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        if (options != null) {
            converter.setOptionList(options);
        }
        return converter;
    }

    /** Helper that formats an instant according to a pattern and zone – used for expected values. */
    private String formatInstant(String pattern, ZoneId zone, Instant instant) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern).withZone(zone);
        return formatter.format(instant);
    }

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests (one per public method)
    // -------------------------------------------------------------------------

    /** start() – default pattern (no options) */
    @Test
    public void testStartUsesDefaultPatternWhenNoOptions() {
        DateTokenConverter<Object> c = createConverterWithOptions(null);
        c.start();

        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, c.getDatePattern());
        // default zoneId is null (means system default); we only verify that no exception was thrown
        assertTrue(c.isPrimary());
    }

    /** convert(Date) – basic conversion with explicit pattern and UTC zone */
    @Test
    public void testConvertDateWithCustomPatternAndUtcZone() {
        List<String> opts = Arrays.asList("yyyy-MM-dd", "UTC");
        DateTokenConverter<Object> c = createConverterWithOptions(opts);
        c.start();

        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        String result = c.convert(epoch);
        String expected = formatInstant("yyyy-MM-dd", ZoneId.of("UTC"), Instant.ofEpochMilli(0L));
        assertEquals(expected, result);
    }

    /** convert(Instant) – basic conversion */
    @Test
    public void testConvertInstantWithCustomPatternAndUtcZone() {
        List<String> opts = Arrays.asList("yyyy/MM/dd HH:mm:ss", "UTC");
        DateTokenConverter<Object> c = createConverterWithOptions(opts);
        c.start();

        Instant instant = Instant.ofEpochSecond(1_600_000_000L); // 2020‑09‑13T12:26:40Z
        String result = c.convert(instant);
        String expected = formatInstant("yyyy/MM/dd HH:mm:ss", ZoneId.of("UTC"), instant);
        assertEquals(expected, result);
    }

    /** convert(Object) – delegating to Date */
    @Test
    public void testConvertObjectDateDelegatesCorrectly() {
        DateTokenConverter<Object> c = createConverterWithOptions(Collections.singletonList("yyyy-MM-dd"));
        c.start();

        Date now = new Date();
        assertEquals(c.convert(now), c.convert((Object) now));
    }

    /** convert(Object) – delegating to Instant */
    @Test
    public void testConvertObjectInstantDelegatesCorrectly() {
        DateTokenConverter<Object> c = createConverterWithOptions(Collections.singletonList("yyyy-MM-dd"));
        c.start();

        Instant now = Instant.now();
        assertEquals(c.convert(now), c.convert((Object) now));
    }

    /** getDatePattern() – returns the pattern resolved by start() */
    @Test
    public void testGetDatePatternReturnsConfiguredPattern() {
        List<String> opts = Collections.singletonList("dd/MM/yyyy");
        DateTokenConverter<Object> c = createConverterWithOptions(opts);
        c.start();

        assertEquals("dd/MM/yyyy", c.getDatePattern());
    }

    /** getZoneId() – returns the zone supplied in options (or null if none) */
    @Test
    public void testGetZoneIdReturnsConfiguredZone() {
        List<String> opts = Arrays.asList("yyyy-MM-dd", "America/New_York");
        DateTokenConverter<Object> c = createConverterWithOptions(opts);
        c.start();

        assertEquals(ZoneId.of("America/New_York"), c.getZoneId());
    }

    /** isApplicable(Object) – true for Date and Instant, false otherwise */
    @Test
    public void testIsApplicableBehaviour() {
        DateTokenConverter<Object> c = createConverterWithOptions(null);
        c.start();

        assertTrue(c.isApplicable(new Date()));
        assertTrue(c.isApplicable(Instant.now()));
        assertFalse(c.isApplicable("not a date"));
        assertFalse(c.isApplicable(null));
    }

    /** toRegex() – returns a regex that matches the configured date pattern */
    @Test
    public void testToRegexProducesExpectedRegexForSimplePattern() {
        List<String> opts = Collections.singletonList("yyyy-MM-dd");
        DateTokenConverter<Object> c = createConverterWithOptions(opts);
        c.start();

        String regex = c.toRegex();
        // Expected regex for "yyyy-MM-dd" is "\d{4}-\d{2}-\d{2}"
        assertEquals("\\d{4}-\\d{2}-\\d{2}", regex);
    }

    /** isPrimary() – default is true */
    @Test
    public void testIsPrimaryDefaultTrue() {
        DateTokenConverter<Object> c = createConverterWithOptions(null);
        c.start();

        assertTrue(c.isPrimary());
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case & exception handling tests
    // -------------------------------------------------------------------------

    /** convert(Object) – null argument must throw IllegalArgumentException */
    @Test(expected = IllegalArgumentException.class)
    public void testConvertObjectNullThrowsException() {
        DateTokenConverter<Object> c = createConverterWithOptions(null);
        c.start();
        c.convert((Object) null);
    }

    /** convert(Object) – unsupported type must throw IllegalArgumentException with proper message */
    @Test
    public void testConvertObjectUnsupportedTypeThrowsException() {
        DateTokenConverter<Object> c = createConverterWithOptions(null);
        c.start();

        try {
            c.convert("I am not a date");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot convert"));
            assertThat(e.getMessage(), containsString("String"));
        }
    }

    /** start() – auxiliary token makes the converter non‑primary */
    @Test
    public void testStartDetectsAuxiliaryToken() {
        List<String> opts = Arrays.asList("yyyy-MM-dd", "AUX");
        DateTokenConverter<Object> c = createConverterWithOptions(opts);
        c.start();

        assertFalse(c.isPrimary());
    }

    /** start() – invalid zone identifier should propagate DateTimeException */
    @Test(expected = java.time.DateTimeException.class)
    public void testStartInvalidZoneThrowsException() {
        List<String> opts = Arrays.asList("yyyy-MM-dd", "Invalid/Zone");
        DateTokenConverter<Object> c = createConverterWithOptions(opts);
        c.start(); // should throw
    }

    /** start() – multiple options (pattern, zone, auxiliary) are processed correctly */
    @Test
    public void testStartProcessesMultipleOptionsInOrder() {
        List<String> opts = Arrays.asList("yyyy/MM/dd", "UTC", "AUX");
        DateTokenConverter<Object> c = createConverterWithOptions(opts);
        c.start();

        assertEquals("yyyy/MM/dd", c.getDatePattern());
        assertEquals(ZoneId.of("UTC"), c.getZoneId());
        assertFalse(c.isPrimary());
    }

    /** convert(Date) – epoch millisecond 0 with system default zone produces expected string */
    @Test
    public void testConvertDateEpochZeroWithSystemDefaultZone() {
        DateTokenConverter<Object> c = createConverterWithOptions(Collections.singletonList("yyyy-MM-dd"));
        c.start();

        Date epoch = new Date(0L);
        // Use the system default zone for expected value
        String expected = formatInstant("yyyy-MM-dd", ZoneId.systemDefault(), Instant.ofEpochMilli(0L));
        assertEquals(expected, c.convert(epoch));
    }

    /** convert(Instant) – epoch instant with UTC zone */
    @Test
    public void testConvertInstantEpochZeroWithUtcZone() {
        List<String> opts = Arrays.asList("yyyy-MM-dd", "UTC");
        DateTokenConverter<Object> c = createConverterWithOptions(opts);
        c.start();

        Instant epoch = Instant.ofEpochMilli(0L);
        String expected = formatInstant("yyyy-MM-dd", ZoneId.of("UTC"), epoch);
        assertEquals(expected, c.convert(epoch));
    }

    // -------------------------------------------------------------------------
    // End of test suite
    // -------------------------------------------------------------------------
}

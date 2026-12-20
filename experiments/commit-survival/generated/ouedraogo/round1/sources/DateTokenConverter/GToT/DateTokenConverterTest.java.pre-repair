package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DateTokenConverter}.
 *
 * The tests are organised as follows:
 *
 * 1.  Extraction of the public API (documented in the comment block at the top of the file).
 * 2.  Basic “happy‑path” tests for each public method.
 * 3.  Edge‑case / exception tests (null arguments, unsupported types, auxiliary token handling,
 *     time‑zone handling, regex generation, etc.).
 * 4.  A full‑coverage test class that can be compiled and run without any external mocking
 *     frameworks.
 */
public class DateTokenConverterTest {

    /* -------------------------------------------------------------
     *  Public API of DateTokenConverter (extracted for reference)
     * -------------------------------------------------------------
     *
     *  public void start()
     *  public String convert(Date date)
     *  public String convert(Instant instant)
     *  public String convert(Object o)
     *  public String getDatePattern()
     *  public ZoneId getZoneId()
     *  public boolean isApplicable(Object o)
     *  public String toRegex()
     *  public boolean isPrimary()
     *
     * ------------------------------------------------------------- */

    /**
     * Helper that creates a {@link DateTokenConverter} with the supplied option list
     * and invokes {@code start()}.
     *
     * @param options the option list passed to the converter (may be {@code null})
     * @return a started converter ready for use
     */
    private DateTokenConverter<Object> createStartedConverter(List<String> options) {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        if (options != null) {
            converter.setOptionList(options);
        }
        converter.start();
        return converter;
    }

    /* -------------------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testStart_WithDefaultOptions_UsesDailyPatternAndPrimary() {
        DateTokenConverter<Object> conv = createStartedConverter(null);
        assertEquals(CoreConstants.DAILY_DATE_PATTERN, conv.getDatePattern());
        assertTrue(conv.isPrimary());
        assertNull(conv.getZoneId()); // no zone supplied ⇒ null
    }

    @Test
    public void testStart_WithCustomPatternAndZone() {
        List<String> opts = Arrays.asList("yyyy-MM-dd HH:mm:ss", "UTC");
        DateTokenConverter<Object> conv = createStartedConverter(opts);
        assertEquals("yyyy-MM-dd HH:mm:ss", conv.getDatePattern());
        assertEquals(ZoneId.of("UTC"), conv.getZoneId());
        assertTrue(conv.isPrimary());
    }

    @Test
    public void testStart_WithAuxiliaryToken_MarksConverterAsAuxiliary() {
        List<String> opts = Arrays.asList("yyyy-MM-dd", "AUX");
        DateTokenConverter<Object> conv = createStartedConverter(opts);
        assertFalse(conv.isPrimary());
        // zone should stay null because we did not provide a zone id
        assertNull(conv.getZoneId());
    }

    @Test
    public void testStart_WithAuxiliaryAndZone_OrderIrrelevant() {
        // auxiliary token first, then zone
        List<String> opts = Arrays.asList("yyyy-MM-dd", "AUX", "Europe/Paris");
        DateTokenConverter<Object> conv = createStartedConverter(opts);
        assertFalse(conv.isPrimary());
        assertEquals(ZoneId.of("Europe/Paris"), conv.getZoneId());

        // zone first, then auxiliary
        List<String> opts2 = Arrays.asList("yyyy-MM-dd", "Europe/Paris", "AUX");
        DateTokenConverter<Object> conv2 = createStartedConverter(opts2);
        assertFalse(conv2.isPrimary());
        assertEquals(ZoneId.of("Europe/Paris"), conv2.getZoneId());
    }

    @Test
    public void testConvertDate_ProducesExpectedString() {
        List<String> opts = Arrays.asList("yyyy-MM-dd HH:mm:ss", "UTC");
        DateTokenConverter<Object> conv = createStartedConverter(opts);

        Date now = new Date();
        // Expected value using the same pattern and zone via java.time
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                .withZone(ZoneId.of("UTC"));
        String expected = fmt.format(Instant.ofEpochMilli(now.getTime()));

        assertEquals(expected, conv.convert(now));
    }

    @Test
    public void testConvertInstant_ProducesExpectedString() {
        List<String> opts = Arrays.asList("yyyy/MM/dd HH:mm", "America/New_York");
        DateTokenConverter<Object> conv = createStartedConverter(opts);

        Instant instant = Instant.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm")
                .withZone(ZoneId.of("America/New_York"));
        String expected = fmt.format(instant);

        assertEquals(expected, conv.convert(instant));
    }

    @Test
    public void testConvertObject_WithDate() {
        List<String> opts = Arrays.asList("dd-MM-yyyy", "UTC");
        DateTokenConverter<Object> conv = createStartedConverter(opts);
        Date d = new Date(0L); // epoch
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy")
                .withZone(ZoneId.of("UTC"));
        String expected = fmt.format(Instant.ofEpochMilli(0L));
        assertEquals(expected, conv.convert((Object) d));
    }

    @Test
    public void testConvertObject_WithInstant() {
        List<String> opts = Arrays.asList("dd/MM/yyyy HH:mm:ss", "UTC");
        DateTokenConverter<Object> conv = createStartedConverter(opts);
        Instant i = Instant.ofEpochSecond(1_000_000L);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                .withZone(ZoneId.of("UTC"));
        String expected = fmt.format(i);
        assertEquals(expected, conv.convert((Object) i));
    }

    @Test
    public void testIsApplicable_ReturnsTrueForSupportedTypes() {
        DateTokenConverter<Object> conv = createStartedConverter(null);
        assertTrue(conv.isApplicable(new Date()));
        assertTrue(conv.isApplicable(Instant.now()));
        assertFalse(conv.isApplicable("not a date"));
        assertFalse(conv.isApplicable(12345));
    }

    @Test
    public void testToRegex_GeneratesPatternMatchingDateString() {
        List<String> opts = Arrays.asList("yyyy-MM-dd");
        DateTokenConverter<Object> conv = createStartedConverter(opts);
        String regex = conv.toRegex();
        assertNotNull(regex);

        // Simple validation: the regex should match a well‑formed date string.
        Pattern p = Pattern.compile(regex);
        assertTrue("Regex should match 2023-01-31", p.matcher("2023-01-31").matches());
        assertFalse("Regex should reject malformed string", p.matcher("2023/01/31").matches());
    }

    /* -------------------------------------------------------------
     *  Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObject_NullArgument_ThrowsException() {
        DateTokenConverter<Object> conv = createStartedConverter(null);
        conv.convert((Object) null);
    }

    @Test
    public void testConvertObject_UnsupportedType_ThrowsExceptionWithMessage() {
        DateTokenConverter<Object> conv = createStartedConverter(null);
        try {
            conv.convert(new StringBuilder("unsupported"));
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
        }
    }

    @Test
    public void testStart_WithInvalidZoneId_ThrowsRuntimeException() {
        List<String> opts = Arrays.asList("yyyy-MM-dd", "Invalid/Zone");
        DateTokenConverter<Object> conv = new DateTokenConverter<>();
        conv.setOptionList(opts);
        try {
            conv.start();
            fail("Expected DateTimeException or IllegalArgumentException from ZoneId.of");
        } catch (Exception e) {
            // ZoneId.of throws DateTimeException (a RuntimeException)
            assertTrue(e instanceof RuntimeException);
        }
    }

    @Test
    public void testStart_WithOnlyAuxiliaryToken_LeavesPatternDefaultAndPrimaryFalse() {
        List<String> opts = Arrays.asList(CoreConstants.DAILY_DATE_PATTERN, "AUX");
        DateTokenConverter<Object> conv = createStartedConverter(opts);
        assertEquals(CoreConstants.DAILY_DATE_PATTERN, conv.getDatePattern());
        assertFalse(conv.isPrimary());
        assertNull(conv.getZoneId());
    }

    @Test
    public void testConvertDate_AfterAuxiliaryStart_StillWorks() {
        // Even when the converter is auxiliary, conversion must still work.
        List<String> opts = Arrays.asList("yyyyMMdd", "AUX", "UTC");
        DateTokenConverter<Object> conv = createStartedConverter(opts);
        Date d = new Date(123456789L);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd")
                .withZone(ZoneId.of("UTC"));
        String expected = fmt.format(Instant.ofEpochMilli(123456789L));
        assertEquals(expected, conv.convert(d));
    }

    @Test
    public void testGetZoneId_ReturnsNullWhenNoZoneSpecified() {
        List<String> opts = Arrays.asList("yyyy-MM-dd");
        DateTokenConverter<Object> conv = createStartedConverter(opts);
        assertNull(conv.getZoneId());
    }

    @Test
    public void testGetDatePattern_ReturnsPatternEvenIfNullOptionList() {
        DateTokenConverter<Object> conv = createStartedConverter(null);
        assertEquals(CoreConstants.DAILY_DATE_PATTERN, conv.getDatePattern());
    }

    /* -------------------------------------------------------------
     *  Consistency test using the internal CachingDateFormatter directly
     * ------------------------------------------------------------- */
    @Test
    public void testInternalCachingDateFormatterConsistency() {
        String pattern = "dd MMM yyyy HH:mm:ss";
        ZoneId zone = ZoneId.of("Europe/Paris");
        List<String> opts = Arrays.asList(pattern, zone.getId());
        DateTokenConverter<Object> conv = createStartedConverter(opts);

        // Build an independent CachingDateFormatter with the same configuration.
        CachingDateFormatter independent = new CachingDateFormatter(pattern, zone);

        Date now = new Date();
        String expected = independent.format(now.getTime());
        String actual = conv.convert(now);
        assertEquals(expected, actual);
    }
}

package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Arrays;

/**
 * Comprehensive JUnit‑4 test suite for {@link DateTokenConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>initialisation via {@code start()}</li>
 *   <li>conversion of {@link Date}, {@link Instant} and generic {@code Object}</li>
 *   <li>error handling for {@code null} and unsupported types</li>
 *   <li>accessors {@code getDatePattern()}, {@code getZoneId()}, {@code isPrimary()}</li>
 *   <li>applicability checks via {@code isApplicable(Object)}</li>
 *   <li>regular‑expression generation via {@code toRegex()}</li>
 * </ul>
 *
 * No mocking of Logback classes is performed – real objects are built
 * using the public APIs that are part of the supplied source.
 */
public class DateTokenConverterTest {

    private DateTokenConverter<Object> converter;

    @Before
    public void setUp() {
        converter = new DateTokenConverter<>();
    }

    /** Helper that creates a {@link Date} representing the given epoch millis. */
    private static Date dateOf(long epochMilli) {
        return new Date(epochMilli);
    }

    /** Helper that creates an {@link Instant} representing the given epoch millis. */
    private static Instant instantOf(long epochMilli) {
        return Instant.ofEpochMilli(epochMilli);
    }

    /* -------------------------------------------------------------
     *  start() behaviour
     * ------------------------------------------------------------- */

    @Test
    public void start_usesDefaultPatternWhenNoOptionGiven() {
        // No options at all
        converter.setOptionList(null);
        converter.start();

        assertEquals(CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());
        assertNull(converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void start_usesFirstOptionAsPattern() {
        List<String> opts = Arrays.asList("yyyy/MM/dd");
        converter.setOptionList(opts);
        converter.start();

        assertEquals("yyyy/MM/dd", converter.getDatePattern());
        assertNull(converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void start_recognisesAuxiliaryTokenAndMarksNotPrimary() {
        List<String> opts = Arrays.asList("yyyy-MM-dd", "AUX");
        converter.setOptionList(opts);
        converter.start();

        assertEquals("yyyy-MM-dd", converter.getDatePattern());
        assertFalse(converter.isPrimary());
    }

    @Test
    public void start_parsesTimezoneAndStoresZoneId() {
        List<String> opts = Arrays.asList("yyyy-MM-dd", "America/New_York");
        converter.setOptionList(opts);
        converter.start();

        assertEquals("yyyy-MM-dd", converter.getDatePattern());
        assertEquals(ZoneId.of("America/New_York"), converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void start_handlesBothAuxAndZoneIdOptions() {
        List<String> opts = Arrays.asList("yyyy-MM-dd", "AUX", "UTC");
        converter.setOptionList(opts);
        converter.start();

        assertEquals("yyyy-MM-dd", converter.getDatePattern());
        assertEquals(ZoneId.of("UTC"), converter.getZoneId());
        assertFalse(converter.isPrimary());
    }

    /* -------------------------------------------------------------
     *  convert(Date) and convert(Instant)
     * ------------------------------------------------------------- */

    @Test
    public void convertDate_formatsAccordingToPatternAndZone() {
        // pattern that contains day component only – easier to assert
        List<String> opts = Arrays.asList("yyyy-MM-dd", "UTC");
        converter.setOptionList(opts);
        converter.start();

        // epoch 0 in UTC => 1970‑01‑01
        Date epoch = dateOf(0L);
        assertEquals("1970-01-01", converter.convert(epoch));

        // same instant in New York (UTC‑5) should be previous day
        List<String> nyOpts = Arrays.asList("yyyy-MM-dd", "America/New_York");
        converter.setOptionList(nyOpts);
        converter.start();

        assertEquals("1969-12-31", converter.convert(epoch));
    }

    @Test
    public void convertInstant_formatsAccordingToPatternAndZone() {
        List<String> opts = Arrays.asList("yyyy-MM-dd HH:mm:ss", "UTC");
        converter.setOptionList(opts);
        converter.start();

        // 2021‑03‑14 15:09:26 UTC
        long millis = 1615734566000L;
        Instant instant = instantOf(millis);
        assertEquals("2021-03-14 15:09:26", converter.convert(instant));
    }

    /* -------------------------------------------------------------
     *  convert(Object) – delegating and error handling
     * ------------------------------------------------------------- */

    @Test
    public void convertObject_delegatesToDateWhenGivenDate() {
        List<String> opts = Arrays.asList("yyyy-MM-dd");
        converter.setOptionList(opts);
        converter.start();

        Date d = dateOf(0L);
        assertEquals("1970-01-01", converter.convert((Object) d));
    }

    @Test
    public void convertObject_delegatesToInstantWhenGivenInstant() {
        List<String> opts = Arrays.asList("yyyy-MM-dd HH:mm:ss", "UTC");
        converter.setOptionList(opts);
        converter.start();

        Instant i = instantOf(0L);
        assertEquals("1970-01-01 00:00:00", converter.convert((Object) i));
    }

    @Test
    public void convertObject_throwsWhenArgumentIsNull() {
        try {
            converter.convert((Object) null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Null argument"));
        }
    }

    @Test
    public void convertObject_throwsWhenUnsupportedType() {
        try {
            converter.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot convert"));
        }
    }

    /* -------------------------------------------------------------
     *  isApplicable(Object)
     * ------------------------------------------------------------- */

    @Test
    public void isApplicable_returnsTrueForDateAndInstant() {
        assertTrue(converter.isApplicable(new Date()));
        assertTrue(converter.isApplicable(Instant.now()));
    }

    @Test
    public void isApplicable_returnsFalseForOtherTypes() {
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(123));
        assertFalse(converter.isApplicable(null));
    }

    /* -------------------------------------------------------------
     *  toRegex()
     * ------------------------------------------------------------- */

    @Test
    public void toRegex_producesARegexMatchingFormattedDate() {
        // Use a pattern that translates to a clear regex
        List<String> opts = Arrays.asList("yyyy-MM-dd");
        converter.setOptionList(opts);
        converter.start();

        String regex = converter.toRegex();

        // The regex should match a string like 2022-12-31
        String sample = "2022-12-31";
        assertThat(sample, matchesPattern(regex));

        // It should NOT match an invalid date string
        assertThat("2022/12/31", not(matchesPattern(regex)));
    }

    /* -------------------------------------------------------------
     *  Accessors (getDatePattern, getZoneId, isPrimary)
     * ------------------------------------------------------------- */

    @Test
    public void gettersReflectStateAfterStart() {
        List<String> opts = Arrays.asList("dd/MM/yyyy", "AUX", "Europe/Paris");
        converter.setOptionList(opts);
        converter.start();

        assertEquals("dd/MM/yyyy", converter.getDatePattern());
        assertEquals(ZoneId.of("Europe/Paris"), converter.getZoneId());
        assertFalse(converter.isPrimary());
    }

    @Test
    public void gettersReturnDefaultsWhenNoOptionsProvided() {
        converter.setOptionList(null);
        converter.start();

        assertEquals(CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());
        assertNull(converter.getZoneId());
        assertTrue(converter.isPrimary());
    }
}

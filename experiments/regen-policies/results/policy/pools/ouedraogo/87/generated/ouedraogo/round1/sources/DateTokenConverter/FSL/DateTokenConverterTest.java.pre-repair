package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverterTest {

    /**
     * Helper that creates a DateTokenConverter, sets the supplied option list
     * and calls {@code start()}.
     */
    private DateTokenConverter<Object> createAndStart(List<String> options) {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(options);
        converter.start();
        return converter;
    }

    @Test
    public void start_WithNoOptions_UsesDefaultPatternAndIsPrimary() {
        // No options → default pattern, no zone, primary = true
        DateTokenConverter<Object> converter = createAndStart(null);

        assertEquals(CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());
        assertNull(converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void start_WithPatternOnly_SetsPatternAndKeepsPrimary() {
        List<String> options = new ArrayList<>();
        options.add("yyyy/MM/dd HH:mm:ss"); // first option = pattern
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals("yyyy/MM/dd HH:mm:ss", converter.getDatePattern());
        // No zone supplied
        assertNull(converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void start_WithPatternAndZone_SetsBothCorrectly() {
        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd");
        options.add("UTC");               // second option = zone id
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals("yyyy-MM-dd", converter.getDatePattern());
        assertEquals(ZoneId.of("UTC"), converter.getZoneId());
        assertTrue(converter.isPrimary());
    }

    @Test
    public void start_WithAuxiliaryToken_MarksConverterAsNonPrimary() {
        List<String> options = new ArrayList<>();
        options.add("yyyyMMdd");           // pattern
        options.add(DateTokenConverter.AUXILIARY_TOKEN); // auxiliary flag
        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals("yyyyMMdd", converter.getDatePattern());
        assertFalse(converter.isPrimary());
    }

    @Test
    public void convert_DateProducesExpectedString() {
        // Use a known pattern and a known zone to have a deterministic result
        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd HH:mm:ss");
        options.add("UTC");
        DateTokenConverter<Object> converter = createAndStart(options);

        // Fixed instant: 2023-03-15T12:34:56Z
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        Date date = Date.from(instant);

        // Expected value computed with the same formatter that the class uses
        CachingDateFormatter expectedFormatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss", ZoneId.of("UTC"));
        String expected = expectedFormatter.format(instant.toEpochMilli());

        assertEquals(expected, converter.convert(date));
    }

    @Test
    public void convert_InstantProducesExpectedString() {
        List<String> options = new ArrayList<>();
        options.add("dd/MM/yyyy HH:mm");
        options.add("America/New_York");
        DateTokenConverter<Object> converter = createAndStart(options);

        // Instant that corresponds to 2021-12-31 23:59 UTC
        Instant instant = Instant.parse("2021-12-31T23:59:00Z");

        // Expected formatting in New York (UTC‑5 at that date, no DST)
        CachingDateFormatter expectedFormatter = new CachingDateFormatter("dd/MM/yyyy HH:mm", ZoneId.of("America/New_York"));
        String expected = expectedFormatter.format(instant.toEpochMilli());

        assertEquals(expected, converter.convert(instant));
    }

    @Test
    public void convert_ObjectDelegatesToSpecificMethods() {
        List<String> options = new ArrayList<>();
        options.add("yyyyMMdd");
        DateTokenConverter<Object> converter = createAndStart(options);

        Instant instant = Instant.parse("2020-01-02T03:04:05Z");
        Date date = Date.from(instant);

        assertEquals(converter.convert(date), converter.convert((Object) date));
        assertEquals(converter.convert(instant), converter.convert((Object) instant));
    }

    @Test(expected = IllegalArgumentException.class)
    public void convert_ObjectWithNullThrowsException() {
        List<String> options = new ArrayList<>();
        options.add("yyyyMMdd");
        DateTokenConverter<Object> converter = createAndStart(options);
        converter.convert((Object) null);
    }

    @Test
    public void convert_ObjectWithUnsupportedTypeThrowsException() {
        List<String> options = new ArrayList<>();
        options.add("yyyyMMdd");
        DateTokenConverter<Object> converter = createAndStart(options);
        try {
            converter.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert"));
        }
    }

    @Test
    public void isApplicable_ReturnsTrueForDateAndInstant() {
        List<String> options = new ArrayList<>();
        options.add("yyyyMMdd");
        DateTokenConverter<Object> converter = createAndStart(options);

        assertTrue(converter.isApplicable(new Date()));
        assertTrue(converter.isApplicable(Instant.now()));
        assertFalse(converter.isApplicable("string"));
        assertFalse(converter.isApplicable(123));
    }

    @Test
    public void toRegex_ReturnsRegexCorrespondingToPattern() {
        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd");
        DateTokenConverter<Object> converter = createAndStart(options);

        String regex = converter.toRegex();
        // The regex for a four‑digit year, dash, two‑digit month, dash, two‑digit day
        // should contain three groups of digits separated by dashes.
        assertNotNull(regex);
        assertTrue(regex.matches(".*\\d{4}.*-.*\\d{2}.*-.*\\d{2}.*"));
    }

    @Test
    public void start_WithInvalidZoneId_ThrowsException() {
        List<String> options = new ArrayList<>();
        options.add("yyyyMMdd");
        options.add("THIS_ZONE_DOES_NOT_EXIST");
        try {
            createAndStart(options);
            fail("Expected exception when using an invalid ZoneId");
        } catch (Exception e) {
            // ZoneId.of throws DateTimeException (runtime)
            assertTrue(e.getMessage().contains("Invalid ID"));
        }
    }
}

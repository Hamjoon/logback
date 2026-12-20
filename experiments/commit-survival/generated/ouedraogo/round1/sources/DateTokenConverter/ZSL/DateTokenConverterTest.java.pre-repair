package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class DateTokenConverterTest {

    /**
     * Helper to create a converter with the given option list and start it.
     */
    private DateTokenConverter<Object> createAndStart(List<String> options) {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        if (options != null) {
            converter.setOptionList(options);
        }
        converter.start();
        return converter;
    }

    @Test
    public void testStartWithDefaultPattern() {
        // No options → defaults should be used
        DateTokenConverter<Object> converter = createAndStart(null);

        assertEquals("Default pattern must be used when no option is supplied",
                CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());
        assertNull("ZoneId should be null when not supplied", converter.getZoneId());
        assertTrue("Converter without AUX token must be primary", converter.isPrimary());
    }

    @Test
    public void testStartWithCustomPatternAndZone() {
        List<String> options = new ArrayList<>();
        options.add("yyyy/MM/dd HH:mm:ss"); // custom pattern
        options.add("UTC");                 // zone id

        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals("Custom pattern must be stored", "yyyy/MM/dd HH:mm:ss", converter.getDatePattern());
        assertEquals("ZoneId must be parsed correctly", ZoneId.of("UTC"), converter.getZoneId());
        assertTrue("Primary flag must stay true when AUX is not present", converter.isPrimary());

        // Verify conversion using the custom pattern and UTC zone
        Instant instant = Instant.parse("2021-01-02T15:04:05Z");
        String result = converter.convert(instant);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")
                .withZone(ZoneId.of("UTC"));
        String expected = formatter.format(instant);
        assertEquals("Formatted output must match the custom pattern in UTC", expected, result);
    }

    @Test
    public void testStartWithAuxiliaryToken() {
        List<String> options = new ArrayList<>();
        options.add("yyyyMMdd"); // pattern
        options.add("AUX");      // auxiliary token

        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals("Pattern must be stored", "yyyyMMdd", converter.getDatePattern());
        assertFalse("Converter must be marked as non‑primary when AUX token is present", converter.isPrimary());
        assertNull("ZoneId should remain null when not supplied", converter.getZoneId());
    }

    @Test
    public void testConvertDate() {
        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd"); // simple pattern, no zone

        DateTokenConverter<Object> converter = createAndStart(options);

        // Choose a fixed point in time to avoid timezone ambiguities
        long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Date date = new Date(epochMillis);

        String result = converter.convert(date);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                .withZone(ZoneId.systemDefault());
        String expected = formatter.format(Instant.ofEpochMilli(epochMillis));

        assertEquals("Date conversion must respect the pattern and system default zone", expected, result);
    }

    @Test
    public void testConvertInstant() {
        List<String> options = new ArrayList<>();
        options.add("dd/MM/yyyy HH:mm"); // custom pattern
        options.add("America/New_York"); // explicit zone

        DateTokenConverter<Object> converter = createAndStart(options);

        Instant instant = Instant.parse("2022-03-15T12:30:45Z");
        String result = converter.convert(instant);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                .withZone(ZoneId.of("America/New_York"));
        String expected = formatter.format(instant);

        assertEquals("Instant conversion must use supplied pattern and zone", expected, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObjectNullThrows() {
        DateTokenConverter<Object> converter = createAndStart(null);
        converter.convert((Object) null);
    }

    @Test
    public void testConvertObjectUnsupportedThrows() {
        DateTokenConverter<Object> converter = createAndStart(null);
        try {
            converter.convert("not a date");
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message must contain the class name of the argument",
                    e.getMessage().contains("java.lang.String"));
        }
    }

    @Test
    public void testIsApplicable() {
        DateTokenConverter<Object> converter = createAndStart(null);
        assertTrue("Date instances must be applicable", converter.isApplicable(new Date()));
        assertTrue("Instant instances must be applicable", converter.isApplicable(Instant.now()));
        assertFalse("Other types must not be applicable", converter.isApplicable(12345));
        assertFalse("Null must not be applicable", converter.isApplicable(null));
    }

    @Test
    public void testToRegexMatchesFormattedString() {
        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd HH:mm:ss"); // pattern with separators

        DateTokenConverter<Object> converter = createAndStart(options);
        String regex = converter.toRegex();

        assertNotNull("Regex must not be null", regex);
        assertFalse("Regex must not be empty", regex.isEmpty());

        // Verify that a correctly formatted date string matches the generated regex
        Instant instant = Instant.parse("2023-07-21T10:20:30Z");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                .withZone(ZoneId.systemDefault());
        String formatted = formatter.format(instant);

        assertTrue("Formatted date string should match the generated regex",
                Pattern.compile(regex).matcher(formatted).matches());
    }

    @Test
    public void testGettersAfterStart() {
        List<String> options = new ArrayList<>();
        options.add("dd-MM-yyyy");
        options.add("Europe/Paris");

        DateTokenConverter<Object> converter = createAndStart(options);

        assertEquals("Getter must return the pattern supplied in options",
                "dd-MM-yyyy", converter.getDatePattern());
        assertEquals("Getter must return the ZoneId supplied in options",
                ZoneId.of("Europe/Paris"), converter.getZoneId());
    }
}

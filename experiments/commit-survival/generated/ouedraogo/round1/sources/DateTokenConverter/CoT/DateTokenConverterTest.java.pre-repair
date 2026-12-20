package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverterTest {

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStartWithDefaultPattern() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        // no options supplied
        converter.start();

        assertEquals("Default pattern must be used when no option is given",
                CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());
        assertNull("ZoneId should be null when not supplied", converter.getZoneId());
        assertTrue("Converter should be primary by default", converter.isPrimary());
    }

    @Test
    public void testStartWithCustomPatternAndZone() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        List<String> options = new ArrayList<>();
        options.add("yyyy/MM/dd HH:mm:ss");   // custom pattern (first option)
        options.add("UTC");                   // valid ZoneId
        converter.setOptionList(options);

        converter.start();

        assertEquals("Custom pattern must be stored", "yyyy/MM/dd HH:mm:ss", converter.getDatePattern());
        assertEquals("ZoneId must be set to UTC", ZoneId.of("UTC"), converter.getZoneId());
        assertTrue("Converter remains primary when no AUX token is present", converter.isPrimary());
    }

    @Test
    public void testStartWithAuxiliaryToken() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        List<String> options = new ArrayList<>();
        options.add(null);          // first option null → default pattern
        options.add("AUX");         // auxiliary token
        converter.setOptionList(options);

        converter.start();

        assertFalse("Auxiliary token should mark converter as non‑primary", converter.isPrimary());
    }

    @Test
    public void testConvertDate() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.start();                         // uses default pattern
        Date now = new Date();

        String actual = converter.convert(now);

        CachingDateFormatter expectedFormatter = new CachingDateFormatter(CoreConstants.DAILY_DATE_PATTERN);
        String expected = expectedFormatter.format(now.getTime());

        assertEquals("Formatted Date must match CachingDateFormatter output", expected, actual);
    }

    @Test
    public void testConvertInstant() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.start();
        Instant instant = Instant.now();

        String actual = converter.convert(instant);

        CachingDateFormatter expectedFormatter = new CachingDateFormatter(CoreConstants.DAILY_DATE_PATTERN);
        String expected = expectedFormatter.format(instant.toEpochMilli());

        assertEquals("Formatted Instant must match CachingDateFormatter output", expected, actual);
    }

    @Test
    public void testConvertObjectDate() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.start();
        Date date = new Date();

        assertEquals("convert(Object) should delegate to convert(Date)",
                converter.convert(date), converter.convert((Object) date));
    }

    @Test
    public void testConvertObjectInstant() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.start();
        Instant instant = Instant.now();

        assertEquals("convert(Object) should delegate to convert(Instant)",
                converter.convert(instant), converter.convert((Object) instant));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObjectNullThrows() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.start();
        converter.convert((Object) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertObjectUnsupportedThrows() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.start();
        converter.convert("I am not a date");
    }

    @Test
    public void testIsApplicable() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();

        assertTrue("Date should be applicable", converter.isApplicable(new Date()));
        assertTrue("Instant should be applicable", converter.isApplicable(Instant.now()));
        assertFalse("String should NOT be applicable", converter.isApplicable("not a date"));
    }

    @Test
    public void testToRegexMatchesUtil() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd");
        converter.setOptionList(options);
        converter.start();

        String expected = new DatePatternToRegexUtil("yyyy-MM-dd").toRegex();
        assertEquals("toRegex() must delegate to DatePatternToRegexUtil", expected, converter.toRegex());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case / exception tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test(expected = DateTimeException.class)
    public void testStartWithInvalidZoneIdThrows() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd");          // pattern
        options.add("Invalid/Zone");        // bogus zone id
        converter.setOptionList(options);

        // This call must throw DateTimeException because ZoneId.of(...) fails
        converter.start();
    }

    @Test
    public void testStartWithNullFirstOptionUsesDefault() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        List<String> options = new ArrayList<>();
        options.add(null);                  // explicit null first option
        converter.setOptionList(options);

        converter.start();

        assertEquals("When first option is null, default pattern must be used",
                CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());
    }

    @Test
    public void testStartWithEmptyOptionListUsesDefault() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.setOptionList(new ArrayList<>()); // empty list
        converter.start();

        assertEquals("Empty option list should lead to default pattern",
                CoreConstants.DAILY_DATE_PATTERN, converter.getDatePattern());
    }

    @Test
    public void testAuxiliaryTokenAndZoneBothProcessed() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        List<String> options = new ArrayList<>();
        options.add("yyyyMMdd");   // pattern
        options.add("AUX");        // auxiliary token
        options.add("Europe/Paris"); // valid zone
        converter.setOptionList(options);

        converter.start();

        assertFalse("AUX token must set primary to false", converter.isPrimary());
        assertEquals("ZoneId must still be parsed correctly", ZoneId.of("Europe/Paris"), converter.getZoneId());
    }

    @Test
    public void testConvertFutureInstant() {
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        converter.start();

        // Instant representing 1 January 3000 UTC
        Instant farFuture = Instant.parse("3000-01-01T00:00:00Z");
        String result = converter.convert(farFuture);

        // Use the same formatter to compute the expected string – this also proves that no exception is thrown
        CachingDateFormatter formatter = new CachingDateFormatter(CoreConstants.DAILY_DATE_PATTERN);
        String expected = formatter.format(farFuture.toEpochMilli());

        assertEquals("Converter must correctly format far‑future instants", expected, result);
    }
}

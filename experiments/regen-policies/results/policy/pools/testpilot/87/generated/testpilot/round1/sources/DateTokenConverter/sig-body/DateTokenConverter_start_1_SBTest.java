package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import static org.junit.Assert.*;

public class DateTokenConverter_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // Scenario 1: custom pattern, auxiliary token and zone id
        // -------------------------------------------------
        DateTokenConverter converter = new DateTokenConverter();

        List<String> options = new ArrayList<>();
        options.add("yyyy-MM-dd_HH-mm-ss"); // custom date pattern (first option)
        options.add("AUXILIARY");           // auxiliary token (case‑insensitive)
        options.add("UTC");                // zone id
        converter.setOptionList(options);

        converter.start();

        // datePattern should be the custom one
        Field datePatternField = DateTokenConverter.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        String datePattern = (String) datePatternField.get(converter);
        assertEquals("yyyy-MM-dd_HH-mm-ss", datePattern);

        // primary flag should be false because of the AUXILIARY token
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);
        boolean primary = (boolean) primaryField.get(converter);
        assertFalse("primary should be false when AUXILIARY token is present", primary);

        // zoneId should be set to UTC
        Field zoneIdField = DateTokenConverter.class.getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        ZoneId zoneId = (ZoneId) zoneIdField.get(converter);
        assertEquals(ZoneId.of("UTC"), zoneId);

        // cdf must be non‑null and able to format a date
        Field cdfField = DateTokenConverter.class.getDeclaredField("cdf");
        cdfField.setAccessible(true);
        CachingDateFormatter cdf = (CachingDateFormatter) cdfField.get(converter);
        assertNotNull("CachingDateFormatter should be instantiated", cdf);
        // simple sanity check – formatting should not throw and return a non‑null string
        String formatted = cdf.format(new Date());
        assertNotNull("Formatted date string should not be null", formatted);
        assertThat(formatted, org.hamcrest.Matchers.matchesPattern("\\d{4}-\\d{2}-\\d{2}_\\d{2}-\\d{2}-\\d{2}"));

        // -------------------------------------------------
        // Scenario 2: no options – defaults are used
        // -------------------------------------------------
        DateTokenConverter defaultConverter = new DateTokenConverter();
        defaultConverter.start();

        // default date pattern should be the class's DEFAULT_DATE_PATTERN
        Field defaultPatternField = DateTokenConverter.class.getDeclaredField("DEFAULT_DATE_PATTERN");
        defaultPatternField.setAccessible(true);
        String defaultPattern = (String) defaultPatternField.get(null);
        String actualPattern = (String) datePatternField.get(defaultConverter);
        assertEquals(defaultPattern, actualPattern);

        // primary should stay true (default)
        boolean defaultPrimary = (boolean) primaryField.get(defaultConverter);
        assertTrue("primary should be true when no AUXILIARY token is supplied", defaultPrimary);

        // zoneId should be null (no zone supplied)
        ZoneId defaultZoneId = (ZoneId) zoneIdField.get(defaultConverter);
        assertNull("zoneId should be null when no zone option is supplied", defaultZoneId);

        // cdf must be created with the default pattern
        CachingDateFormatter defaultCdf = (CachingDateFormatter) cdfField.get(defaultConverter);
        assertNotNull("CachingDateFormatter should be instantiated for default case", defaultCdf);
        String defaultFormatted = defaultCdf.format(new Date());
        assertNotNull("Formatted date string (default) should not be null", defaultFormatted);
        // we don't assert a concrete pattern here because the default may contain time‑zone info,
        // but we ensure it matches the default pattern's regex representation.
        String regex = DatePatternToRegexUtil.convertDatePatternToRegex(defaultPattern);
        assertThat(defaultFormatted, org.hamcrest.Matchers.matchesPattern(regex));
    }
}

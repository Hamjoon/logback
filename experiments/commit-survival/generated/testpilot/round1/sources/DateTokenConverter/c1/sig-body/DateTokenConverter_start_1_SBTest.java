package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_start_1_SBTest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // Scenario 1: no options – defaults are applied
        // -------------------------------------------------
        DateTokenConverter defaultConverter = new DateTokenConverter() {
            @Override
            protected String getFirstOption() {
                return null;               // no date pattern supplied
            }

            @Override
            protected List<String> getOptionList() {
                return null;               // no auxiliary or zone options
            }
        };

        defaultConverter.start();

        // default pattern should be used
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, defaultConverter.datePattern);
        // primary flag stays true (no AUX token)
        assertTrue(defaultConverter.primary);
        // no zone id supplied
        assertNull(defaultConverter.zoneId);
        // a CachingDateFormatter must have been created
        assertNotNull(defaultConverter.cdf);
        // sanity‑check that the formatter holds the same pattern
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, ((CachingDateFormatter) defaultConverter.cdf).getPattern());

        // -------------------------------------------------
        // Scenario 2: explicit pattern, AUX token and zone id
        // -------------------------------------------------
        DateTokenConverter customConverter = new DateTokenConverter() {
            @Override
            protected String getFirstOption() {
                return "yyyy/MM/dd";
            }

            @Override
            protected List<String> getOptionList() {
                // index 0 is the pattern (already returned by getFirstOption)
                // index 1 = AUX token, index 2 = zone id
                return Arrays.asList("yyyy/MM/dd", DateTokenConverter.AUXILIARY_TOKEN, "UTC");
            }
        };

        customConverter.start();

        // supplied pattern should be stored
        assertEquals("yyyy/MM/dd", customConverter.datePattern);
        // AUX token switches primary to false
        assertFalse(customConverter.primary);
        // zone id should be parsed correctly
        assertEquals(ZoneId.of("UTC"), customConverter.zoneId);
        // formatter must be created with the supplied pattern
        assertNotNull(customConverter.cdf);
        assertEquals("yyyy/MM/dd", ((CachingDateFormatter) customConverter.cdf).getPattern());
    }
}

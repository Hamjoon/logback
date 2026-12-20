package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_start_1_SBTest {

    /**
     * Helper that uses reflection to read the private state of {@link DateTokenConverter}.
     */
    private static class ConverterAccessor {
        private final DateTokenConverter converter;

        ConverterAccessor(DateTokenConverter converter) {
            this.converter = converter;
        }

        String getDatePattern() throws Exception {
            Field f = DateTokenConverter.class.getDeclaredField("datePattern");
            f.setAccessible(true);
            return (String) f.get(converter);
        }

        boolean isPrimary() throws Exception {
            Field f = DateTokenConverter.class.getDeclaredField("primary");
            f.setAccessible(true);
            return (boolean) f.get(converter);
        }

        ZoneId getZoneId() throws Exception {
            Field f = DateTokenConverter.class.getDeclaredField("zoneId");
            f.setAccessible(true);
            return (ZoneId) f.get(converter);
        }

        Object getCdf() throws Exception {
            Field f = DateTokenConverter.class.getDeclaredField("cdf");
            f.setAccessible(true);
            return f.get(converter);
        }

        String getCdfPattern() throws Exception {
            Object cdf = getCdf();
            if (cdf == null) {
                return null;
            }
            Field f = CachingDateFormatter.class.getDeclaredField("pattern");
            f.setAccessible(true);
            return (String) f.get(cdf);
        }
    }

    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // Scenario 1: no options – defaults are applied
        // -------------------------------------------------
        DateTokenConverter defaultConverter = new DateTokenConverter() {
            @Override
            public String getFirstOption() {
                return null;               // no date pattern supplied
            }

            @Override
            public List<String> getOptionList() {
                return null;               // no auxiliary or zone options
            }
        };

        defaultConverter.start();

        ConverterAccessor defaultAcc = new ConverterAccessor(defaultConverter);

        // default pattern should be used
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, defaultAcc.getDatePattern());
        // primary flag stays true (no AUX token)
        assertTrue(defaultAcc.isPrimary());
        // no zone id supplied
        assertNull(defaultAcc.getZoneId());
        // a CachingDateFormatter must have been created
        assertNotNull(defaultAcc.getCdf());
        // sanity‑check that the formatter holds the same pattern
        assertEquals(DateTokenConverter.DEFAULT_DATE_PATTERN, defaultAcc.getCdfPattern());

        // -------------------------------------------------
        // Scenario 2: explicit pattern, AUX token and zone id
        // -------------------------------------------------
        DateTokenConverter customConverter = new DateTokenConverter() {
            @Override
            public String getFirstOption() {
                return "yyyy/MM/dd";
            }

            @Override
            public List<String> getOptionList() {
                // index 0 is the pattern (already returned by getFirstOption)
                // index 1 = AUX token, index 2 = zone id
                return Arrays.asList("yyyy/MM/dd", DateTokenConverter.AUXILIARY_TOKEN, "UTC");
            }
        };

        customConverter.start();

        ConverterAccessor customAcc = new ConverterAccessor(customConverter);

        // supplied pattern should be stored
        assertEquals("yyyy/MM/dd", customAcc.getDatePattern());
        // AUX token switches primary to false
        assertFalse(customAcc.isPrimary());
        // zone id should be parsed correctly
        assertEquals(ZoneId.of("UTC"), customAcc.getZoneId());
        // formatter must be created with the supplied pattern
        assertNotNull(customAcc.getCdf());
        assertEquals("yyyy/MM/dd", customAcc.getCdfPattern());
    }
}

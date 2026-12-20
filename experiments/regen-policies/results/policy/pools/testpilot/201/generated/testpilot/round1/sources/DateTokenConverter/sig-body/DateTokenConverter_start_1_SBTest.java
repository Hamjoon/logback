package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // arrange – custom pattern, auxiliary token and a zone id
        String customPattern = "yyyy/MM/dd";
        List<String> options = Arrays.asList(customPattern, "AUXILIARY", "UTC");

        TestableDateTokenConverter converter = new TestableDateTokenConverter(customPattern, options);

        // act
        converter.start();

        // assert – datePattern field
        java.lang.reflect.Field datePatternField = DateTokenConverter.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        assertEquals(customPattern, datePatternField.get(converter));

        // assert – primary flag must be false because AUXILIARY token was present
        java.lang.reflect.Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);
        assertFalse((Boolean) primaryField.get(converter));

        // assert – zoneId must be set to UTC
        java.lang.reflect.Field zoneIdField = DateTokenConverter.class.getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        assertEquals(ZoneId.of("UTC"), zoneIdField.get(converter));

        // assert – cdf must be created with the custom pattern
        java.lang.reflect.Field cdfField = DateTokenConverter.class.getDeclaredField("cdf");
        cdfField.setAccessible(true);
        CachingDateFormatter cdf = (CachingDateFormatter) cdfField.get(converter);
        assertNotNull(cdf);

        // CachingDateFormatter stores the pattern in a private field called "pattern"
        java.lang.reflect.Field patternField = CachingDateFormatter.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertEquals(customPattern, patternField.get(cdf));
    }

    /**
     * Helper subclass that supplies deterministic option values to the
     * {@link DateTokenConverter} implementation.
     */
    private static class TestableDateTokenConverter extends DateTokenConverter {
        private final String firstOption;
        private final List<String> optionList;

        TestableDateTokenConverter(String firstOption, List<String> optionList) {
            this.firstOption = firstOption;
            this.optionList = optionList;
        }

        @Override
        protected String getFirstOption() {
            return firstOption;
        }

        @Override
        protected List<String> getOptionList() {
            return optionList;
        }
    }
}

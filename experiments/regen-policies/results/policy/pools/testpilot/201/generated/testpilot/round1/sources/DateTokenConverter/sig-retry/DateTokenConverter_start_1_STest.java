package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create the converter and supply a date pattern via the option list
        DateTokenConverter converter = new DateTokenConverter();
        List<String> options = Collections.singletonList("yyyy-MM-dd");
        converter.setOptionList(options);

        // Act: start the converter
        converter.start();

        // Assert: the converter reports being started
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Assert: a CachingDateFormatter has been created with the supplied pattern
        Object cdfObj = getField(converter, "cachingDateFormatter");
        assertNotNull("cachingDateFormatter should not be null", cdfObj);
        assertTrue("cachingDateFormatter should be an instance of CachingDateFormatter",
                cdfObj instanceof CachingDateFormatter);
        CachingDateFormatter cdf = (CachingDateFormatter) cdfObj;
        String actualPattern = (String) getField(cdf, "pattern");
        assertEquals("yyyy-MM-dd", actualPattern);

        // Assert: the regex field matches the conversion of the pattern
        String actualRegex = (String) getField(converter, "regex");
        // The utility method name differs between Logback versions; use the available one.
        String expectedRegex = DatePatternToRegexUtil.toRegex("yyyy-MM-dd");
        assertEquals(expectedRegex, actualRegex);
    }

    /**
     * Helper that uses reflection to read a private field.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}

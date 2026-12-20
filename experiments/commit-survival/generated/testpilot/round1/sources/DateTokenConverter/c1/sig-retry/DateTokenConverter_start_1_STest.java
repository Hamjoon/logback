package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange – create a converter with a known date pattern
        DateTokenConverter converter = new DateTokenConverter();
        String pattern = "yyyy-MM-dd";
        List<String> options = Collections.singletonList(pattern);
        // Option handling is defined in the superclass (DynamicConverter)
        converter.setOptionList(options);

        // Act – start the converter
        converter.start();

        // Assert – the converter should be marked as started
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Assert – a CachingDateFormatter must have been created
        Field cdfField = DateTokenConverter.class.getDeclaredField("cachingDateFormatter");
        cdfField.setAccessible(true);
        Object cdfObj = cdfField.get(converter);
        assertNotNull("cachingDateFormatter must not be null after start()", cdfObj);
        assertTrue("cachingDateFormatter must be an instance of CachingDateFormatter",
                cdfObj instanceof CachingDateFormatter);

        // Verify that the formatter holds the correct pattern (via reflection)
        Field patternField = CachingDateFormatter.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String actualPattern = (String) patternField.get(cdfObj);
        assertEquals("CachingDateFormatter should be configured with the supplied pattern",
                pattern, actualPattern);

        // Assert – the regex representation of the pattern must be stored
        Field regexField = DateTokenConverter.class.getDeclaredField("regex");
        regexField.setAccessible(true);
        String actualRegex = (String) regexField.get(converter);
        // The utility method name in Logback is convertPatternToRegex
        String expectedRegex = DatePatternToRegexUtil.convertPatternToRegex(pattern);
        assertEquals("Regex field must reflect the converted date pattern",
                expectedRegex, actualRegex);
    }
}

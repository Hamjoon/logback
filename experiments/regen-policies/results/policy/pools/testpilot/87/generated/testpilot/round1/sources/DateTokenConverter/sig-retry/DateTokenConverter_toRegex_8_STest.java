package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DateTokenConverter_toRegex_8_STest {

    @Test
    public void testToRegex() throws Exception {
        // Arrange: create the converter and inject a known date pattern
        DateTokenConverter converter = new DateTokenConverter();
        String pattern = "yyyy-MM-dd";

        // The pattern field in DateTokenConverter is private; set it via reflection
        Field patternField = DateTokenConverter.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(converter, pattern);

        // Act: obtain the regex the first time
        String firstRegex = converter.toRegex();

        // Expected regex is produced by the utility class used by DateTokenConverter internally.
        // The utility method is package‑private, so we obtain it via reflection.
        Method convertMethod = DatePatternToRegexUtil.class
                .getDeclaredMethod("convertDatePatternToRegex", String.class);
        convertMethod.setAccessible(true);
        String expectedRegex = (String) convertMethod.invoke(null, pattern);

        // Assert: the produced regex matches the expected one
        assertEquals(
                "The regex generated from the pattern should match the utility output",
                expectedRegex,
                firstRegex
        );

        // Act again: call toRegex a second time to ensure the cached value is returned
        String secondRegex = converter.toRegex();

        // Assert: the same instance should be returned (caching behavior)
        assertSame(
                "Subsequent calls should return the cached regex instance",
                firstRegex,
                secondRegex
        );
    }
}

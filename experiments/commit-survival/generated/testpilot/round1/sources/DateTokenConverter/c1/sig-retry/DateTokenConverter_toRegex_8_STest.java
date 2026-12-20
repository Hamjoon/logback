package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;

public class DateTokenConverter_toRegex_8_STest {

    /**
     * Helper that invokes {@code DatePatternToRegexUtil.convertDatePatternToRegex(String)}
     * via reflection. The method is package‑private in some Logback versions,
     * so a direct call is not possible from this test class which lives in a
     * different package.
     */
    private static String regexFromPattern(String pattern) {
        try {
            Method m = DatePatternToRegexUtil.class
                    .getDeclaredMethod("convertDatePatternToRegex", String.class);
            m.setAccessible(true);
            return (String) m.invoke(null, pattern);
        } catch (Exception e) {
            throw new RuntimeException("Unable to invoke convertDatePatternToRegex", e);
        }
    }

    @Test
    public void testToRegex() {
        // ----- Test with an explicit date pattern -----
        DateTokenConverter customConverter = new DateTokenConverter();
        // the option list is used by DateTokenConverter to set its internal pattern
        customConverter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        String customRegex = customConverter.toRegex();
        String expectedCustomRegex = regexFromPattern("yyyy-MM-dd");
        assertEquals("Regex for custom pattern should match the util conversion",
                expectedCustomRegex, customRegex);

        // ----- Test with the default pattern (no options supplied) -----
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // No option list -> converter should fall back to the default pattern ("yyyy-MM-dd")
        String defaultRegex = defaultConverter.toRegex();
        String expectedDefaultRegex = regexFromPattern("yyyy-MM-dd");
        assertEquals("Regex for default pattern should match the util conversion",
                expectedDefaultRegex, defaultRegex);
    }
}

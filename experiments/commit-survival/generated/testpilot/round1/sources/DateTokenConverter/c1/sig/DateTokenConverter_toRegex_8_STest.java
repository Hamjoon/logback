package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;

public class DateTokenConverter_toRegex_8_STest {

    @Test
    public void testToRegex() {
        // ----- Test with an explicit date pattern -----
        DateTokenConverter customConverter = new DateTokenConverter();
        // the option list is used by DateTokenConverter to set its internal pattern
        customConverter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        String customRegex = customConverter.toRegex();
        String expectedCustomRegex = DatePatternToRegexUtil.convertDatePatternToRegex("yyyy-MM-dd");
        assertEquals("Regex for custom pattern should match the util conversion", expectedCustomRegex, customRegex);

        // ----- Test with the default pattern (no options supplied) -----
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // No option list -> converter should fall back to the default pattern defined in CoreConstants
        String defaultRegex = defaultConverter.toRegex();
        // The default pattern is CoreConstants.DEFAULT_DATE_PATTERN ("yyyy-MM-dd")
        String expectedDefaultRegex = DatePatternToRegexUtil.convertDatePatternToRegex(
                ch.qos.logback.core.CoreConstants.DEFAULT_DATE_PATTERN);
        assertEquals("Regex for default pattern should match the util conversion", expectedDefaultRegex, defaultRegex);
    }
}

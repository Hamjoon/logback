package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class DateTokenConverter_getDatePattern_5_STest {

    @Test
    public void testGetDatePattern() {
        // ---- custom pattern supplied via option list ----
        DateTokenConverter customConverter = new DateTokenConverter();
        String customPattern = "yyyy-MM-dd HH:mm:ss.SSS";
        customConverter.setOptionList(Collections.singletonList(customPattern));
        customConverter.start(); // triggers parsing of the option
        assertEquals("The converter should return the custom pattern that was set",
                customPattern, customConverter.getDatePattern());

        // ---- no pattern supplied, should fall back to the default ISO8601 pattern ----
        DateTokenConverter defaultConverter = new DateTokenConverter();
        defaultConverter.start(); // no options -> default handling
        assertEquals("When no pattern is supplied the default ISO8601 pattern must be used",
                CoreConstants.ISO8601_PATTERN, defaultConverter.getDatePattern());
    }
}

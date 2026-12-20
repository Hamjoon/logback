package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class DateTokenConverter_getDatePattern_5_SDTest {

    @Test
    public void testGetDatePattern() {
        // ---- Test with an explicit pattern supplied via options ----
        DateTokenConverter explicit = new DateTokenConverter();
        explicit.setOptionList(Collections.singletonList("yyyy/MM/dd-HH"));
        explicit.start(); // initialise internal state based on the option list
        assertEquals("Explicit pattern should be returned unchanged",
                     "yyyy/MM/dd-HH", explicit.getDatePattern());

        // ---- Test the default pattern when no option is supplied ----
        DateTokenConverter defaultConv = new DateTokenConverter();
        // No option list is set – start() should fall back to the default pattern
        defaultConv.start();
        assertEquals("When no pattern is supplied the default pattern must be used",
                     CoreConstants.DEFAULT_DATE_PATTERN, defaultConv.getDatePattern());
    }
}

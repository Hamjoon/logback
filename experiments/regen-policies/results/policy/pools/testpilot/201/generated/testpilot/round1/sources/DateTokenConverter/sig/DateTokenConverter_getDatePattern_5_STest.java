package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class DateTokenConverter_getDatePattern_5_STest {

    @Test
    public void testGetDatePattern() {
        // Scenario 1: no pattern supplied – should fall back to the default ISO8601 pattern
        DateTokenConverter defaultConverter = new DateTokenConverter();
        defaultConverter.start(); // triggers initialization with default pattern
        assertEquals(CoreConstants.ISO8601_PATTERN, defaultConverter.getDatePattern());

        // Scenario 2: a custom pattern is supplied via the option list
        DateTokenConverter customConverter = new DateTokenConverter();
        customConverter.setOptionList(Collections.singletonList("yyyy-MM-dd_HH-mm-ss"));
        customConverter.start(); // triggers initialization with the supplied pattern
        assertEquals("yyyy-MM-dd_HH-mm-ss", customConverter.getDatePattern());
    }
}

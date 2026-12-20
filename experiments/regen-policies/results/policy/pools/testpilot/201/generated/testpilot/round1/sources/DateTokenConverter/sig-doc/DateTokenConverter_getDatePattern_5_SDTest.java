package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class DateTokenConverter_getDatePattern_5_SDTest {

    @Test
    public void testGetDatePattern() {
        // ----- custom pattern supplied via options -----
        DateTokenConverter customConverter = new DateTokenConverter();
        // the option list is a single element containing the desired date pattern
        customConverter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        // start the converter so that it processes the option list
        customConverter.start();

        // the getter should return exactly the pattern we supplied
        assertEquals("yyyy-MM-dd", customConverter.getDatePattern());

        // ----- no pattern supplied (default) -----
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // no options are set – we just start the converter
        defaultConverter.start();

        // when no option is given the converter falls back to the ISO8601 pattern
        assertEquals(CoreConstants.ISO8601_PATTERN, defaultConverter.getDatePattern());
    }
}

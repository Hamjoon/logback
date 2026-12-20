package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_getDatePattern_5_SBDTest {

    @Test
    public void testGetDatePattern() {
        // ----- default pattern (no options) -----
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // initialise the converter (sets the internal datePattern)
        defaultConverter.start();
        // the default pattern should be CoreConstants.DATE_PATTERN
        assertEquals(CoreConstants.DATE_PATTERN, defaultConverter.getDatePattern());

        // ----- custom pattern (provided via option list) -----
        String customPattern = "yyyy/MM/dd-HH";
        List<String> options = Collections.singletonList(customPattern);

        DateTokenConverter customConverter = new DateTokenConverter();
        // supply the option list that the converter will read during start()
        customConverter.setOptionList(options);
        customConverter.start();

        // the converter must now return the custom pattern we supplied
        assertEquals(customPattern, customConverter.getDatePattern());
    }
}

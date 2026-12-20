package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;

public class DateTokenConverter_getDatePattern_5_STest {

    @Test
    public void testGetDatePattern() {
        // 1. Verify the default pattern when no option is supplied
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // start() triggers the internal initialisation that reads the option list
        defaultConverter.start();
        String defaultPattern = defaultConverter.getDatePattern();
        // According to Logback's implementation the default is CoreConstants.ISO8601_PATTERN
        assertEquals("Default date pattern should be ISO8601", CoreConstants.ISO8601_PATTERN, defaultPattern);

        // 2. Verify a custom pattern supplied via the option list
        DateTokenConverter customConverter = new DateTokenConverter();
        // Supply a custom pattern as the first (and only) option
        customConverter.setOptionList(Collections.singletonList("yyyy/MM/dd"));
        customConverter.start();
        String customPattern = customConverter.getDatePattern();
        assertEquals("Custom date pattern should be the one supplied in options", "yyyy/MM/dd", customPattern);
    }
}

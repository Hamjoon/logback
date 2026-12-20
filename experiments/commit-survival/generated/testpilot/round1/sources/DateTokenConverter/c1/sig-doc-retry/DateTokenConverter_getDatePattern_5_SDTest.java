package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class DateTokenConverter_getDatePattern_5_SDTest {

    @Test
    public void testGetDatePattern() {
        // ---- custom pattern -------------------------------------------------
        DateTokenConverter customConverter = new DateTokenConverter();
        List<String> customOption = Collections.singletonList("yyyy/MM/dd");
        // DynamicConverter (the superclass) provides setOptionList(...)
        customConverter.setOptionList(customOption);
        // initialise the converter – this creates the internal CachingDateFormatter
        customConverter.start();

        String customPattern = customConverter.getDatePattern();
        assertEquals("Custom pattern should be returned unchanged",
                     "yyyy/MM/dd", customPattern);

        // ---- default pattern (no option supplied) ---------------------------
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // no options are set
        defaultConverter.start();

        String defaultPattern = defaultConverter.getDatePattern();
        // In the current Logback version the default pattern constant is
        // CoreConstants.DEFAULT_DATE_PATTERN.
        assertEquals("When no pattern is supplied the default CoreConstants.DEFAULT_DATE_PATTERN must be used",
                     CoreConstants.DEFAULT_DATE_PATTERN, defaultPattern);
    }
}

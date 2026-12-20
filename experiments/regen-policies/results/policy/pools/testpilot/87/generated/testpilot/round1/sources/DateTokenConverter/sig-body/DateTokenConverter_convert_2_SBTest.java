package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.util.Collections;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class DateTokenConverter_convert_2_SBTest {

    @Test
    public void testConvert() {
        // ---- Test with an explicit pattern ----
        DateTokenConverter customConverter = new DateTokenConverter();
        // set a simple ISO date pattern (year‑month‑day)
        customConverter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        customConverter.start();

        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        String customResult = customConverter.convert(epoch);
        assertEquals("1970-01-01", customResult);

        // ---- Test with the default pattern (no options supplied) ----
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // no options -> should fall back to CoreConstants.ISO8601_PATTERN
        defaultConverter.start();

        String defaultResult = defaultConverter.convert(epoch);
        // CoreConstants.ISO8601_PATTERN = "yyyy-MM-dd HH:mm:ss,SSS"
        assertEquals("1970-01-01 00:00:00,000", defaultResult);
    }
}

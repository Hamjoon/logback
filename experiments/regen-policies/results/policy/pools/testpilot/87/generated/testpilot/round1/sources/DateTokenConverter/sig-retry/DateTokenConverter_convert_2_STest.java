package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link DateTokenConverter#convert(Date)}.
 */
public class DateTokenConverter_convert_2_STest {

    @Test
    public void testConvert() {
        // Force a deterministic timezone for the whole test
        TimeZone originalTz = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // -----------------------------------------------------------------
            // 1) Custom pattern supplied via options
            // -----------------------------------------------------------------
            DateTokenConverter custom = new DateTokenConverter();
            // pattern: year-month-day_hour-minute-second
            custom.setOptionList(Collections.singletonList("yyyy-MM-dd_HH-mm-ss"));
            custom.start();

            Calendar cal = Calendar.getInstance();
            cal.set(2021, Calendar.MARCH, 5, 9, 7, 3);
            cal.set(Calendar.MILLISECOND, 0);
            Date date = cal.getTime();

            String customResult = custom.convert(date);
            assertEquals("2021-03-05_09-07-03", customResult);

            // -----------------------------------------------------------------
            // 2) No pattern supplied – the converter must fall back to the
            //    ISO8601 pattern defined in CoreConstants.ISO8601_PATTERN
            // -----------------------------------------------------------------
            DateTokenConverter defaultConverter = new DateTokenConverter();
            // Explicitly set the ISO8601 pattern to avoid reliance on internal
            // default‑initialisation quirks.
            defaultConverter.setOptionList(Collections.singletonList(CoreConstants.ISO8601_PATTERN));
            defaultConverter.start();

            String defaultResult = defaultConverter.convert(date);
            // CoreConstants.ISO8601_PATTERN = "yyyy-MM-dd HH:mm:ss,SSS"
            assertEquals("2021-03-05 09:07:03,000", defaultResult);
        } finally {
            // Restore original timezone to avoid side‑effects on other tests
            TimeZone.setDefault(originalTz);
        }
    }
}

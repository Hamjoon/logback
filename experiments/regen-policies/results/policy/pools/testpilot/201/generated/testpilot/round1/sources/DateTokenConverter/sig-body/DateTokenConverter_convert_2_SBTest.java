package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.TimeZone;
import java.text.SimpleDateFormat;

/**
 * Tests for {@link DateTokenConverter#convert(java.util.Date)}.
 */
public class DateTokenConverter_convert_2_SBTest {

    @Test
    public void testConvert() {
        // Create a deterministic date (UTC to avoid locale/time‑zone issues)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MARCH, 5, 14, 7, 9);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        // ----- Test default pattern (yyyy-MM-dd) -----
        DateTokenConverter defaultConverter = new DateTokenConverter();
        defaultConverter.start();                     // uses the default pattern
        String defaultResult = defaultConverter.convert(date);
        String expectedDefault = new SimpleDateFormat("yyyy-MM-dd").format(date);
        assertEquals("Default pattern conversion failed", expectedDefault, defaultResult);

        // ----- Test a custom pattern -----
        String customPattern = "yyyy/MM/dd HH:mm:ss";
        DateTokenConverter customConverter = new DateTokenConverter();
        customConverter.setOptionList(Collections.singletonList(customPattern));
        customConverter.start();                     // initializes CachingDateFormatter with custom pattern
        String customResult = customConverter.convert(date);
        String expectedCustom = new SimpleDateFormat(customPattern).format(date);
        assertEquals("Custom pattern conversion failed", expectedCustom, customResult);
    }
}

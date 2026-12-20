package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DateTokenConverter_convert_2_STest {

    @Test
    public void testConvert() throws Exception {
        // Arrange – create a converter and force a known pattern
        DateTokenConverter converter = new DateTokenConverter();
        String pattern = "yyyy/MM/dd HH:mm:ss";

        // Try to set the pattern via a public setter if it exists
        try {
            converter.getClass()
                     .getMethod("setPattern", String.class)
                     .invoke(converter, pattern);
        } catch (NoSuchMethodException ignored) {
            // Fallback: set the private field directly
            java.lang.reflect.Field patternField = DateTokenConverter.class.getDeclaredField("pattern");
            patternField.setAccessible(true);
            patternField.set(converter, pattern);
        }

        // Initialise the internal CachingDateFormatter
        converter.start();

        // Create a deterministic Date (UTC) – 2020‑01‑02 03:04:05
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date date = sdf.parse("2020-01-02 03:04:05");

        // Act – convert the date
        String formatted = converter.convert(date);

        // Assert – the output must match the pattern we forced
        assertEquals("2020/01/02 03:04:05", formatted);
    }
}

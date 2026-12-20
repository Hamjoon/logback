package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class DateTokenConverter_convert_2_SBTest {

    @Test
    public void testConvert() {
        // Ensure deterministic output regardless of the machine's default time‑zone
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // pattern used by the converter
            String pattern = "yyyy-MM-dd_HH-mm-ss";

            // configure the converter with the pattern
            DateTokenConverter converter = new DateTokenConverter();
            converter.setOptionList(Collections.singletonList(pattern));
            converter.start();

            // a known instant (epoch)
            Date date = new Date(0L);

            // expected result using the same pattern and UTC time‑zone
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            String expected = sdf.format(date);

            // actual result from the converter
            String actual = converter.convert(date);

            assertEquals("DateTokenConverter should format the date according to the supplied pattern",
                    expected, actual);
        } finally {
            // restore original time‑zone
            TimeZone.setDefault(originalTZ);
        }
    }
}

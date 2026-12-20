package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.util.Collections;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DateTokenConverter_convert_2_STest {

    @Test
    public void testConvert() {
        // Preserve the original default timezone and force UTC for deterministic output
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Create the converter and configure it with a known pattern
            DateTokenConverter converter = new DateTokenConverter();
            converter.setOptionList(Collections.singletonList("yyyy-MM-dd HH:mm:ss.SSS"));
            // Initialise internal state (cachingDateFormatter, etc.)
            converter.start();

            // Epoch start (1970‑01‑01 00:00:00.000 UTC)
            Date epoch = new Date(0L);
            String result = converter.convert(epoch);

            // Expected string according to the pattern and UTC timezone
            assertEquals("1970-01-01 00:00:00.000", result);
        } finally {
            // Restore the original timezone to avoid side‑effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }
}

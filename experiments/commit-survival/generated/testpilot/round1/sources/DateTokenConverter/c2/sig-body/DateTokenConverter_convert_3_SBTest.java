package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class DateTokenConverter_convert_3_SBTest {

    @Test
    public void testConvert() throws Exception {
        // Fix the JVM default time‑zone so the formatter behaves deterministically
        TimeZone originalTz = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Create the converter and configure a custom pattern
            DateTokenConverter converter = new DateTokenConverter();
            converter.setOptionList(Collections.singletonList("yyyy-MM-dd HH:mm:ss"));
            // Initialise internal CachingDateFormatter (the start() method does this)
            converter.start();

            // An instant we know the textual representation of in UTC
            Instant instant = Instant.ofEpochMilli(1609459200123L); // 2021‑01‑01T00:00:00.123Z

            // Expected value using the same pattern and UTC zone
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    .withZone(ZoneOffset.UTC);
            String expected = fmt.format(instant);

            // Exercise the method under test
            String actual = converter.convert(instant);

            // Verify the result
            assertEquals(expected, actual);
        } finally {
            // Restore original time‑zone to avoid side effects on other tests
            TimeZone.setDefault(originalTz);
        }
    }
}

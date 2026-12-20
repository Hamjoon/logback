package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Date;
import java.util.TimeZone;
import java.text.SimpleDateFormat;

/**
 * Tests for {@link DateTokenConverter#convert(Object)}.
 */
public class DateTokenConverter_convert_4_STest {

    @Test
    public void testConvert() {
        // Preserve the original default timezone and force UTC for deterministic output
        TimeZone originalTZ = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Prepare a converter with a known pattern
            DateTokenConverter converter = new DateTokenConverter();
            converter.setOptionList(Collections.singletonList("yyyy-MM-dd_HH-mm-ss"));
            converter.start();

            // 1) Normal conversion of a Date instance
            Date epoch = new Date(0L); // 1970‑01‑01 00:00:00 UTC
            String formatted = converter.convert(epoch);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            String expected = sdf.format(epoch);
            assertEquals("Formatted date should match the pattern", expected, formatted);

            // 2) Conversion of a null value should yield an empty string (Logback constant)
            // Cast null to Date to avoid the overload ambiguity between convert(Date) and convert(Instant)
            assertEquals("Null input must produce an empty string",
                    CoreConstants.EMPTY_STRING, converter.convert((Date) null));
        } finally {
            // Restore the original timezone to avoid side‑effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }
}

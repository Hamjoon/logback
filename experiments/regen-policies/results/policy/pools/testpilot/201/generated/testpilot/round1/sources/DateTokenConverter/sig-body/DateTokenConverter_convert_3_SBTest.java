package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DateTokenConverter_convert_3_SBTest {

    @Test
    public void testConvert() throws Exception {
        // Arrange: create the converter and inject a CachingDateFormatter that uses UTC
        DateTokenConverter converter = new DateTokenConverter();

        // Build a CachingDateFormatter with a known pattern and UTC timezone
        CachingDateFormatter utcFormatter = new CachingDateFormatter("yyyy-MM-dd", TimeZone.getTimeZone("UTC"));

        // Use reflection to set the private 'cdf' field inside DateTokenConverter
        Field cdfField = DateTokenConverter.class.getDeclaredField("cdf");
        cdfField.setAccessible(true);
        cdfField.set(converter, utcFormatter);

        // Act: format the epoch instant (1970‑01‑01T00:00:00Z)
        Instant epoch = Instant.ofEpochMilli(0L);
        String result = converter.convert(epoch);

        // Assert: the formatted string matches the expected UTC date
        assertEquals("1970-01-01", result);
    }
}

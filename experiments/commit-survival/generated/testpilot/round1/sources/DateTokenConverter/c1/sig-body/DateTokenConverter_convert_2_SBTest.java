package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.util.Collections;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class DateTokenConverter_convert_2_SBTest {

    @Test
    public void testConvert() {
        // Arrange: create a DateTokenConverter with a known pattern
        DateTokenConverter converter = new DateTokenConverter();
        // The pattern "yyyy-MM-dd" will format the epoch (0L) as "1970-01-01"
        converter.setOptionList(Collections.singletonList("yyyy-MM-dd"));
        converter.start();

        // Act: convert a known date (epoch)
        Date epoch = new Date(0L);
        String formatted = converter.convert(epoch);

        // Assert: the output matches the expected string
        assertEquals("1970-01-01", formatted);
    }
}

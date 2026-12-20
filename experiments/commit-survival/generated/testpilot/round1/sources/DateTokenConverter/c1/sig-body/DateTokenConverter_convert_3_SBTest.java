package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class DateTokenConverter_convert_3_SBTest {

    @Test
    public void testConvert() {
        // Arrange – create a converter that formats using a known pattern in UTC
        DateTokenConverter converter = new DateTokenConverter();
        // option list: pattern, time zone (UTC). Locale is optional and omitted.
        converter.setOptionList(Arrays.asList("yyyy-MM-dd HH:mm:ss", "UTC"));
        converter.start();

        // Use a fixed instant so the expected string is deterministic
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");

        // Act – convert the instant
        String actual = converter.convert(instant);

        // Build the expected string using the same pattern and UTC zone
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                                                       .withZone(ZoneOffset.UTC);
        String expected = formatter.format(instant);

        // Assert – the converter should produce the exact same string
        assertEquals(expected, actual);
    }
}

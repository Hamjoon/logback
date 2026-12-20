package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import java.util.Arrays;
import java.util.Date;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DateTokenConverter#convert(Object)}.
 */
public class DateTokenConverter_convert_4_STest {

    @Test
    public void testConvert() {
        // Arrange: create a converter that formats dates as "yyyy-MM-dd"
        DateTokenConverter converter = new DateTokenConverter();
        converter.setOptionList(Arrays.asList("yyyy-MM-dd"));
        converter.start();

        // A known instant: 2021‑01‑01 00:00:00 UTC
        long epochMillis = 1609459200000L;
        Date date = new Date(epochMillis);
        String expected = "2021-01-01";

        // Act & Assert: converting a java.util.Date
        assertThat(converter.convert(date), is(expected));

        // Act & Assert: converting a Long timestamp (Number)
        assertThat(converter.convert(Long.valueOf(epochMillis)), is(expected));

        // Act & Assert: converting null should yield the empty string constant
        // Cast null to Date to disambiguate between convert(Date) and convert(Instant)
        assertThat(converter.convert((Date) null), is(CoreConstants.EMPTY_STRING));
    }
}

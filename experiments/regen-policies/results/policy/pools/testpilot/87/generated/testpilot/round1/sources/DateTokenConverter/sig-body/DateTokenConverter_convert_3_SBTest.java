package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import java.time.Instant;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DateTokenConverter_convert_3_SBTest {

    @Test
    public void testConvert() throws Exception {
        // Arrange: create a DateTokenConverter and inject a mocked CachingDateFormatter
        DateTokenConverter converter = new DateTokenConverter();

        CachingDateFormatter mockCdf = mock(CachingDateFormatter.class);
        // Define the behaviour of the mock: return a fixed string for any long value
        when(mockCdf.format(anyLong())).thenReturn("formatted-date");

        // Use reflection to set the private 'cdf' field
        Field cdfField = DateTokenConverter.class.getDeclaredField("cdf");
        cdfField.setAccessible(true);
        cdfField.set(converter, mockCdf);

        // Choose a deterministic instant
        Instant instant = Instant.parse("2023-01-15T12:34:56.789Z");
        long expectedEpochMilli = instant.toEpochMilli();

        // Act: call the method under test
        String result = converter.convert(instant);

        // Assert: the result should be the value returned by the mock
        assertEquals("formatted-date", result);
        // Verify that the mock's format method was called exactly once with the correct epoch milli
        verify(mockCdf, times(1)).format(expectedEpochMilli);
    }
}

package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * Tests for {@link CachingDateFormatter#format(long)}.
 * The test verifies that the formatter result is cached for identical timestamps
 * and that a new timestamp triggers a fresh formatting call.
 */
public class CachingDateFormatter_format_1_SBTest {

    @Test
    public void testFormat() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a mock DateTimeFormatter and inject it into the
        // CachingDateFormatter instance.
        // --------------------------------------------------------------------
        DateTimeFormatter mockFormatter = Mockito.mock(DateTimeFormatter.class);
        // First call should return "first", second distinct timestamp "second".
        Mockito.when(mockFormatter.format(Mockito.any(Instant.class)))
               .thenReturn("first")
               .thenReturn("second");

        // Use any valid pattern – the real formatter will be replaced by the mock.
        CachingDateFormatter cdf = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss.SSS");

        // Replace the private 'dtf' field with our mock.
        Field dtfField = CachingDateFormatter.class.getDeclaredField("dtf");
        dtfField.setAccessible(true);
        dtfField.set(cdf, mockFormatter);

        // --------------------------------------------------------------------
        // Act & Assert – first timestamp (cache miss)
        // --------------------------------------------------------------------
        long ts1 = 1_600_000_000_000L; // arbitrary epoch millis
        String result1 = cdf.format(ts1);
        assertEquals("first", result1);
        // The mock formatter must have been invoked exactly once.
        Mockito.verify(mockFormatter, Mockito.times(1))
               .format(Mockito.any(Instant.class));

        // --------------------------------------------------------------------
        // Act & Assert – same timestamp (cache hit)
        // --------------------------------------------------------------------
        String result2 = cdf.format(ts1);
        assertEquals("first", result2);
        // No additional invocation – still only one call total.
        Mockito.verify(mockFormatter, Mockito.times(1))
               .format(Mockito.any(Instant.class));

        // --------------------------------------------------------------------
        // Act & Assert – different timestamp (cache miss again)
        // --------------------------------------------------------------------
        long ts2 = ts1 + 1_000L; // 1 second later
        String result3 = cdf.format(ts2);
        assertEquals("second", result3);
        // Now the formatter should have been called a second time.
        Mockito.verify(mockFormatter, Mockito.times(2))
               .format(Mockito.any(Instant.class));
    }
}

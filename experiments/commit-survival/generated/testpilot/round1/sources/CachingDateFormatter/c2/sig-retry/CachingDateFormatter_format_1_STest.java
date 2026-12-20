package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link CachingDateFormatter#format(long)}.
 * The test verifies that the formatter returns a cached string when the
 * supplied timestamps fall within the same second and that a new string is
 * produced when the second changes.
 */
public class CachingDateFormatter_format_1_STest {

    @Test
    public void testFormat() throws Exception {
        // Use UTC as the default time‑zone for deterministic output.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone originalDefault = TimeZone.getDefault();
        try {
            TimeZone.setDefault(utc);

            // Deterministic pattern.
            String pattern = "yyyy-MM-dd HH:mm:ss";
            CachingDateFormatter formatter = new CachingDateFormatter(pattern);

            // Base instant: 2021‑01‑01 00:00:00.123 UTC
            long base = 1609459200123L; // 2021-01-01 00:00:00.123

            // First call – creates the cached string.
            String first = formatter.format(base);
            // Second call – same second, should return the *same* cached instance.
            String second = formatter.format(base + 500); // +0.5 s, still same second

            // Verify that the cached instance is reused (reference equality).
            assertSame(
                "Formatter should reuse the cached string for timestamps within the same second",
                first,
                second
            );

            // Third call – next second, a new string must be produced.
            String third = formatter.format(base + 1000); // +1 s, next second

            // The new string must not be the same object as the cached one.
            assertNotSame(
                "Formatter must create a new string when the second changes",
                first,
                third
            );

            // Verify the actual formatted values using a standard SimpleDateFormat.
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            sdf.setTimeZone(utc);

            String expectedFirst = sdf.format(new Date(base));
            String expectedThird = sdf.format(new Date(base + 1000));

            assertEquals(
                "First formatted value should match SimpleDateFormat output",
                expectedFirst,
                first
            );
            assertEquals(
                "Third formatted value should match SimpleDateFormat output",
                expectedThird,
                third
            );
            // Ensure the second value (cached) matches the first as well.
            assertEquals(
                "Second formatted value should be identical to the first",
                expectedFirst,
                second
            );
        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalDefault);
        }
    }
}

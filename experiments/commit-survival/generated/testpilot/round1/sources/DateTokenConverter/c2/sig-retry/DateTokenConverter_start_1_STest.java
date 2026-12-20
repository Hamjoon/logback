package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code start()} method of {@link DateTokenConverter}.
 *
 * The test sets a valid date pattern via the public {@code setPattern} method
 * (instead of reflection, because the field name may differ across Logback
 * versions) and then invokes {@code start()}. After the call we verify that:
 *
 * <ul>
 *   <li>The converter reports that it has started ( {@code isStarted()} ).</li>
 *   <li>A {@link CachingDateFormatter} instance has been created.</li>
 *   <li>The {@code cacheable} flag reflects the expected value for the pattern
 *       (a pattern without time‑of‑day fields is cacheable).</li>
 * </ul>
 *
 * The test uses reflection only for the fields that are not exposed through the
 * public API.
 */
public class DateTokenConverter_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create the converter and inject a simple, cache‑friendly pattern.
        DateTokenConverter converter = new DateTokenConverter();

        // Use the public setter (available in Logback) to set the pattern.
        // This avoids reliance on the exact field name, which may change.
        converter.setPattern("yyyy-MM-dd"); // cache‑friendly pattern (no time component)

        // Act: start the converter.
        converter.start();

        // Assert: the converter should be marked as started.
        assertTrue("Converter should be started after a valid pattern", converter.isStarted());

        // Assert: a CachingDateFormatter must have been created.
        Field cdfField = DateTokenConverter.class.getDeclaredField("cachingDateFormatter");
        cdfField.setAccessible(true);
        Object cachingDateFormatter = cdfField.get(converter);
        assertNotNull("CachingDateFormatter should be instantiated", cachingDateFormatter);

        // Assert: the cacheable flag should be true for the given pattern.
        Field cacheableField = DateTokenConverter.class.getDeclaredField("cacheable");
        cacheableField.setAccessible(true);
        boolean cacheable = (boolean) cacheableField.get(converter);
        assertTrue("Pattern \"yyyy-MM-dd\" should be cacheable", cacheable);
    }
}

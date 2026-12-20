package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DateTokenConverter_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // ---------- valid pattern ----------
        DateTokenConverter validConverter = new DateTokenConverter();

        // inject a valid pattern via reflection (the field is private)
        Field patternField = DateTokenConverter.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(validConverter, "yyyy-MM-dd");

        // invoke start()
        validConverter.start();

        // the converter should be started
        assertTrue("Converter should be started with a valid pattern", validConverter.isStarted());

        // cachingDateFormatter must have been created
        Field cdfField = DateTokenConverter.class.getDeclaredField("cachingDateFormatter");
        cdfField.setAccessible(true);
        CachingDateFormatter cdf = (CachingDateFormatter) cdfField.get(validConverter);
        assertNotNull("CachingDateFormatter must be non‑null after start()", cdf);

        // the cacheable flag must reflect the formatter's cacheability
        // (CachingDateFormatter does not expose isCacheable() publicly, so we read its private field)
        Field cdfCacheableField = CachingDateFormatter.class.getDeclaredField("cacheable");
        cdfCacheableField.setAccessible(true);
        boolean cdfCacheable = cdfCacheableField.getBoolean(cdf);

        Field cacheableField = DateTokenConverter.class.getDeclaredField("cacheable");
        cacheableField.setAccessible(true);
        boolean cacheable = cacheableField.getBoolean(validConverter);
        assertEquals("Cacheable flag must match formatter's cacheability",
                cdfCacheable, cacheable);

        // ---------- null / missing pattern ----------
        DateTokenConverter invalidConverter = new DateTokenConverter();

        // ensure the pattern field is null (it is by default, but set explicitly for clarity)
        patternField.set(invalidConverter, null);

        // invoke start()
        invalidConverter.start();

        // the converter must NOT be started because the pattern is missing
        assertFalse("Converter must not start when pattern is null", invalidConverter.isStarted());

        // cachingDateFormatter must remain null
        CachingDateFormatter cdfInvalid = (CachingDateFormatter) cdfField.get(invalidConverter);
        assertNull("CachingDateFormatter must be null when start fails", cdfInvalid);
    }
}

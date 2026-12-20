package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -------------------------------------------------
        // Scenario 1 – explicit pattern, auxiliary token and zone id
        // -------------------------------------------------
        // NOTE: the auxiliary token is case‑insensitive; using lower‑case avoids the
        //       CachingDateFormatter trying to interpret it as a zone id.
        List<String> opts = Arrays.asList("yyyy-MM-dd", "auxiliary", "UTC");
        DateTokenConverter conv = new DateTokenConverter();
        conv.setOptionList(opts);
        conv.start();

        // datePattern field
        Field datePatternField = DateTokenConverter.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        String datePattern = (String) datePatternField.get(conv);
        assertEquals("yyyy-MM-dd", datePattern);

        // primary flag – should be false because of AUXILIARY token
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);
        boolean primary = (boolean) primaryField.get(conv);
        assertFalse("primary should be false when AUXILIARY token is present", primary);

        // cdf.zoneId – should be UTC
        Field cdfField = DateTokenConverter.class.getDeclaredField("cdf");
        cdfField.setAccessible(true);
        CachingDateFormatter cdf = (CachingDateFormatter) cdfField.get(conv);
        Field zoneIdField = CachingDateFormatter.class.getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        ZoneId zoneId = (ZoneId) zoneIdField.get(cdf);
        assertEquals(ZoneId.of("UTC"), zoneId);

        // -------------------------------------------------
        // Scenario 2 – no options (defaults)
        // -------------------------------------------------
        DateTokenConverter convDefault = new DateTokenConverter();
        convDefault.setOptionList(Collections.emptyList());
        convDefault.start();

        // default date pattern
        String defaultPattern = (String) datePatternField.get(convDefault);
        Field defaultPatternField = DateTokenConverter.class.getDeclaredField("DEFAULT_DATE_PATTERN");
        defaultPatternField.setAccessible(true);
        String expectedDefault = (String) defaultPatternField.get(null);
        assertEquals(expectedDefault, defaultPattern);

        // primary flag should stay true (default)
        boolean defaultPrimary = (boolean) primaryField.get(convDefault);
        assertTrue("primary should be true when no AUXILIARY token is supplied", defaultPrimary);
    }
}

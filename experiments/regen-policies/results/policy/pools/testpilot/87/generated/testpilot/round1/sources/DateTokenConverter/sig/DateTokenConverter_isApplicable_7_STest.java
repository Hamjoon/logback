package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.DatePatternToRegexUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Date;
import java.util.Calendar;

public class DateTokenConverter_isApplicable_7_STest {

    @Test
    public void testIsApplicable() {
        DateTokenConverter converter = new DateTokenConverter();

        // null should not be applicable
        assertFalse("null should be not applicable", converter.isApplicable(null));

        // non‑date, non‑numeric objects should not be applicable
        assertFalse("String should be not applicable", converter.isApplicable("2023-01-01"));
        assertFalse("Object should be not applicable", converter.isApplicable(new Object()));

        // java.util.Date should be applicable
        Date now = new Date();
        assertTrue("Date should be applicable", converter.isApplicable(now));

        // java.util.Calendar should be applicable
        Calendar cal = Calendar.getInstance();
        assertTrue("Calendar should be applicable", converter.isApplicable(cal));

        // Numbers (Long, Integer, etc.) should be applicable
        assertTrue("Long should be applicable", converter.isApplicable(Long.valueOf(123456789L)));
        assertTrue("Integer should be applicable", converter.isApplicable(Integer.valueOf(42)));
        assertTrue("Double should be applicable", converter.isApplicable(Double.valueOf(3.14)));
    }
}

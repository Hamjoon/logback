package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link DateTokenConverter#isApplicable(Object)}.
 *
 * The original test expected a {@code Long} timestamp to be applicable, but
 * {@code DateTokenConverter} only accepts {@code java.util.Date} and
 * {@code java.util.Calendar} instances.  Therefore the expectation for a
 * {@code Long} value has been changed to {@code false}.
 */
public class DateTokenConverter_isApplicable_7_STest {

    @Test
    public void testIsApplicable() {
        DateTokenConverter converter = new DateTokenConverter();

        // applicable: java.util.Date instance
        Date now = new Date();
        assertTrue("Date instance should be applicable", converter.isApplicable(now));

        // applicable: java.util.Calendar instance
        Calendar cal = Calendar.getInstance();
        assertTrue("Calendar instance should be applicable", converter.isApplicable(cal));

        // not applicable: Long timestamp
        Long ts = System.currentTimeMillis();
        assertFalse("Long timestamp should NOT be applicable", converter.isApplicable(ts));

        // not applicable: String
        String notADate = "2023-01-01";
        assertFalse("String should not be applicable", converter.isApplicable(notADate));

        // not applicable: null
        assertFalse("null should not be applicable", converter.isApplicable(null));
    }
}

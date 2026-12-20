package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link DateTokenConverter#isApplicable(Object)}.
 */
public class DateTokenConverter_isApplicable_7_STest {

    @Test
    public void testIsApplicable() {
        DateTokenConverter converter = new DateTokenConverter();

        // Objects that should be accepted
        assertTrue("Date instance should be applicable", converter.isApplicable(new Date()));
        assertTrue("Calendar instance should be applicable", converter.isApplicable(Calendar.getInstance()));
        assertTrue("Long timestamp should be applicable", converter.isApplicable(Long.valueOf(System.currentTimeMillis())));

        // Objects that should be rejected
        assertFalse("String should not be applicable", converter.isApplicable("not a date"));
        assertFalse("null should not be applicable", converter.isApplicable(null));
    }
}

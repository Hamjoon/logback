package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests for {@link DateTokenConverter#isApplicable(Object)}.
 */
public class DateTokenConverter_isApplicable_7_STest {

    @Test
    public void testIsApplicable() {
        DateTokenConverter converter = new DateTokenConverter();

        // applicable: java.util.Date instance
        Date now = new Date();
        assertTrue("Date instance should be applicable", converter.isApplicable(now));

        // applicable: Long timestamp
        Long ts = System.currentTimeMillis();
        assertTrue("Long timestamp should be applicable", converter.isApplicable(ts));

        // not applicable: String
        String notADate = "2023-01-01";
        assertFalse("String should not be applicable", converter.isApplicable(notADate));

        // not applicable: null
        assertFalse("null should not be applicable", converter.isApplicable(null));
    }
}

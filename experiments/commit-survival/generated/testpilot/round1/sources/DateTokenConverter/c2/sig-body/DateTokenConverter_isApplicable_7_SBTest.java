package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.time.Instant;

public class DateTokenConverter_isApplicable_7_SBTest {

    @Test
    public void testIsApplicable() {
        DateTokenConverter converter = new DateTokenConverter();

        // Applicable for java.util.Date
        Date date = new Date();
        assertTrue("Date should be applicable", converter.isApplicable(date));

        // Applicable for java.time.Instant
        Instant instant = Instant.now();
        assertTrue("Instant should be applicable", converter.isApplicable(instant));

        // Not applicable for unrelated types
        String notADate = "2023-01-01";
        assertFalse("String should not be applicable", converter.isApplicable(notADate));

        // Not applicable for null
        assertFalse("null should not be applicable", converter.isApplicable(null));
    }
}

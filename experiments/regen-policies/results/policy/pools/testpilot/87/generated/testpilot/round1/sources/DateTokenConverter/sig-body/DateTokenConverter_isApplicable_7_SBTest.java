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

        // Positive cases
        assertTrue("Date instance should be applicable", converter.isApplicable(new Date()));
        assertTrue("Instant instance should be applicable", converter.isApplicable(Instant.now()));

        // Negative cases
        assertFalse("String instance should not be applicable", converter.isApplicable("2023-01-01"));
        assertFalse("Integer instance should not be applicable", converter.isApplicable(Integer.valueOf(42)));
        assertFalse("null should not be applicable", converter.isApplicable(null));
    }
}

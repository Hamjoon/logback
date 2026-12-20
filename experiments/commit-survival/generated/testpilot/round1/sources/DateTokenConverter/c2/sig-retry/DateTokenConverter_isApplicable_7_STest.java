package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class DateTokenConverter_isApplicable_7_STest {

    @Test
    public void testIsApplicable() {
        DateTokenConverter converter = new DateTokenConverter();

        // applicable: java.util.Date instance
        Date now = new Date();
        assertTrue("Date instance should be applicable", converter.isApplicable(now));

        // NOT applicable: Long instance (epoch milliseconds)
        // DateTokenConverter only accepts java.util.Date, not Long values.
        Long epoch = System.currentTimeMillis();
        assertFalse("Long instance should NOT be applicable", converter.isApplicable(epoch));

        // not applicable: String instance
        String notADate = "2023-01-01";
        assertFalse("String instance should NOT be applicable", converter.isApplicable(notADate));

        // not applicable: Integer instance
        Integer notADateInt = 42;
        assertFalse("Integer instance should NOT be applicable", converter.isApplicable(notADateInt));

        // not applicable: null reference
        assertFalse("null should NOT be applicable", converter.isApplicable(null));
    }
}

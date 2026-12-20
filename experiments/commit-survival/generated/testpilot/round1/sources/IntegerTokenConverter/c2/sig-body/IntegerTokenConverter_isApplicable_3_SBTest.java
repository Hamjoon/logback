package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_isApplicable_3_SBTest {

    @Test
    public void testIsApplicable() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // Positive case: an Integer instance should be applicable
        assertTrue("Integer instance should be applicable", converter.isApplicable(Integer.valueOf(42)));

        // Negative cases: other types should not be applicable
        assertFalse("Long instance should not be applicable", converter.isApplicable(Long.valueOf(42L)));
        assertFalse("String instance should not be applicable", converter.isApplicable("42"));
        assertFalse("Double instance should not be applicable", converter.isApplicable(Double.valueOf(42.0)));
        assertFalse("null should not be applicable", converter.isApplicable(null));
    }
}

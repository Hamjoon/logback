package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_isApplicable_3_SBTest {

    @Test
    public void testIsApplicable() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // Positive case: Integer instance (including autoboxed int)
        assertTrue("Integer instance should be applicable", converter.isApplicable(Integer.valueOf(42)));
        assertTrue("Autoboxed int should be applicable", converter.isApplicable(7));

        // Negative cases: other types
        assertFalse("Long instance should not be applicable", converter.isApplicable(Long.valueOf(42L)));
        assertFalse("String instance should not be applicable", converter.isApplicable("123"));
        assertFalse("Null should not be applicable", converter.isApplicable(null));
    }
}

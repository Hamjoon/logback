package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_isApplicable_3_STest {

    @Test
    public void testIsApplicable() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // applicable for Integer instances
        assertTrue("Integer should be applicable", converter.isApplicable(Integer.valueOf(42)));

        // not applicable for other types
        assertFalse("String should not be applicable", converter.isApplicable("42"));
        assertFalse("Long should not be applicable", converter.isApplicable(Long.valueOf(42L)));
        assertFalse("null should not be applicable", converter.isApplicable(null));
    }
}

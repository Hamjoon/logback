package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_isApplicable_3_STest {

    @Test
    public void testIsApplicable() {
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // Positive cases
        assertTrue("Integer should be applicable", converter.isApplicable(42));
        assertTrue("Long should be applicable", converter.isApplicable(Long.valueOf(123L)));
        assertTrue("String representing an integer should be applicable", converter.isApplicable("456"));

        // Negative cases
        assertFalse("Non‑numeric string should not be applicable", converter.isApplicable("notANumber"));
        assertFalse("Null should not be applicable", converter.isApplicable(null));
        assertFalse("Arbitrary object should not be applicable", converter.isApplicable(new Object()));
    }
}

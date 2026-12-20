package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_hashCode_11_SBTest {

    @Test
    public void testHashCode() {
        // Two objects with identical state must have identical hash codes
        FormatInfo fi1 = new FormatInfo();
        fi1.setMin(5);
        fi1.setMax(10);
        fi1.setLeftPad(true);
        fi1.setLeftTruncate(false);

        FormatInfo fi2 = new FormatInfo();
        fi2.setMin(5);
        fi2.setMax(10);
        fi2.setLeftPad(true);
        fi2.setLeftTruncate(false);

        assertEquals("Hash codes should be equal for identical state", fi1.hashCode(), fi2.hashCode());

        // Changing any field must affect the hash code
        fi2.setLeftTruncate(true);
        assertNotEquals("Hash codes should differ after state change", fi1.hashCode(), fi2.hashCode());

        // Default constructed objects should also have consistent hash codes
        FormatInfo default1 = new FormatInfo();
        FormatInfo default2 = new FormatInfo();
        assertEquals("Default instances should have equal hash codes", default1.hashCode(), default2.hashCode());
    }
}

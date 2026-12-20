package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_hashCode_11_SBTest {

    @Test
    public void testHashCode() {
        // Create first instance and configure its fields
        FormatInfo fi1 = new FormatInfo();
        fi1.setMin(5);
        fi1.setMax(10);
        fi1.setLeftPad(true);
        fi1.setLeftTruncate(false);

        // Manually compute the expected hash code according to the implementation
        int expected = 5;                     // result = min
        expected = 31 * expected + 10;        // result = 31*result + max
        expected = 31 * expected + (true ? 1 : 0);   // leftPad contributes 1
        expected = 31 * expected + (false ? 1 : 0);  // leftTruncate contributes 0

        // Verify that the computed hash code matches the expected value
        assertEquals("Hash code should match manual calculation", expected, fi1.hashCode());

        // Create a second instance with the same configuration
        FormatInfo fi2 = new FormatInfo();
        fi2.setMin(5);
        fi2.setMax(10);
        fi2.setLeftPad(true);
        fi2.setLeftTruncate(false);

        // Objects with identical state must have identical hash codes
        assertEquals("Identical objects must have identical hash codes", fi1.hashCode(), fi2.hashCode());

        // Change one field and ensure the hash code changes
        fi2.setLeftTruncate(true);
        assertNotEquals("Changing a field should change the hash code", fi1.hashCode(), fi2.hashCode());
    }
}

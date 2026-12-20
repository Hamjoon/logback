package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_hashCode_11_SBTest {

    @Test
    public void testHashCode() {
        // Create a FormatInfo instance and set all fields
        FormatInfo fi1 = new FormatInfo();
        fi1.setMin(5);
        fi1.setMax(10);
        fi1.setLeftPad(true);
        fi1.setLeftTruncate(false);

        // Manually compute the expected hash code using the same algorithm as in FormatInfo
        int expected = 5;                     // min
        expected = 31 * expected + 10;        // max
        expected = 31 * expected + (true ? 1 : 0);   // leftPad
        expected = 31 * expected + (false ? 1 : 0); // leftTruncate

        // Verify that the computed hash code matches the implementation
        assertEquals("Hash code should match manual calculation", expected, fi1.hashCode());

        // Create another instance with the same field values and verify hash codes are equal
        FormatInfo fi2 = new FormatInfo();
        fi2.setMin(5);
        fi2.setMax(10);
        fi2.setLeftPad(true);
        fi2.setLeftTruncate(false);
        assertEquals("Hash codes of equal objects must be equal", fi1.hashCode(), fi2.hashCode());

        // Change one field and ensure the hash code changes
        FormatInfo fi3 = new FormatInfo();
        fi3.setMin(6); // different min
        fi3.setMax(10);
        fi3.setLeftPad(true);
        fi3.setLeftTruncate(false);
        assertNotEquals("Hash code should differ when a field changes", fi1.hashCode(), fi3.hashCode());
    }
}

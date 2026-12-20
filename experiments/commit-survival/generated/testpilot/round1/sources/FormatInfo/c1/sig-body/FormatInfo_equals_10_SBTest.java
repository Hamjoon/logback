package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_equals_10_SBTest {

    @Test
    public void testEquals() {
        // Create two identical FormatInfo instances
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

        // Reflexive
        assertTrue(fi1.equals(fi1));

        // Symmetric and equality of identical objects
        assertTrue(fi1.equals(fi2));
        assertTrue(fi2.equals(fi1));

        // Comparison with null and unrelated type
        assertFalse(fi1.equals(null));
        assertFalse(fi1.equals("some string"));

        // Different min
        FormatInfo diffMin = new FormatInfo();
        diffMin.setMin(6);
        diffMin.setMax(10);
        diffMin.setLeftPad(true);
        diffMin.setLeftTruncate(false);
        assertFalse(fi1.equals(diffMin));

        // Different max
        FormatInfo diffMax = new FormatInfo();
        diffMax.setMin(5);
        diffMax.setMax(11);
        diffMax.setLeftPad(true);
        diffMax.setLeftTruncate(false);
        assertFalse(fi1.equals(diffMax));

        // Different leftPad
        FormatInfo diffLeftPad = new FormatInfo();
        diffLeftPad.setMin(5);
        diffLeftPad.setMax(10);
        diffLeftPad.setLeftPad(false);
        diffLeftPad.setLeftTruncate(false);
        assertFalse(fi1.equals(diffLeftPad));

        // Different leftTruncate
        FormatInfo diffLeftTruncate = new FormatInfo();
        diffLeftTruncate.setMin(5);
        diffLeftTruncate.setMax(10);
        diffLeftTruncate.setLeftPad(true);
        diffLeftTruncate.setLeftTruncate(true);
        assertFalse(fi1.equals(diffLeftTruncate));
    }
}

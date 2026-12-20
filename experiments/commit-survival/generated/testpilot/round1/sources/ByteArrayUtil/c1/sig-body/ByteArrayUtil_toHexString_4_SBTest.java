package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_toHexString_4_SBTest {

    @Test
    public void testToHexString() {
        // Typical values, including negative bytes (which should be treated as unsigned)
        byte[] mixed = new byte[] {0, 1, 15, 16, -1, -128};
        // 0x00 0x01 0x0f 0x10 0xff 0x80 -> "00010f10ff80"
        assertEquals("00010f10ff80", ByteArrayUtil.toHexString(mixed));

        // Empty array should yield an empty string
        assertEquals("", ByteArrayUtil.toHexString(new byte[0]));

        // Verify that a single‑digit hex value is padded with a leading zero
        byte[] padded = new byte[] {0x0a, 0x0b, 0x0c};
        assertEquals("0a0b0c", ByteArrayUtil.toHexString(padded));

        // Null input is expected to throw NullPointerException (as the method dereferences the array)
        try {
            ByteArrayUtil.toHexString(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}

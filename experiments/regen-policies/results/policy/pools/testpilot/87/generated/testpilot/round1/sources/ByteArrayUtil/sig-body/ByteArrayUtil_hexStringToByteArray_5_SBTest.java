package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_hexStringToByteArray_5_SBTest {

    @Test
    public void testHexStringToByteArray() {
        // Simple even‑length hex string
        String hex1 = "00FF7A";
        byte[] expected1 = new byte[] { (byte)0x00, (byte)0xFF, (byte)0x7A };
        assertArrayEquals("Conversion of \"00FF7A\" failed", expected1,
                ByteArrayUtil.hexStringToByteArray(hex1));

        // Upper‑case letters and mixed case
        String hex2 = "a1B2c3D4";
        byte[] expected2 = new byte[] { (byte)0xA1, (byte)0xB2, (byte)0xC3, (byte)0xD4 };
        assertArrayEquals("Conversion of mixed‑case hex string failed", expected2,
                ByteArrayUtil.hexStringToByteArray(hex2));

        // String with leading zeros – ensure they are not lost
        String hex3 = "000001";
        byte[] expected3 = new byte[] { (byte)0x00, (byte)0x00, (byte)0x01 };
        assertArrayEquals("Conversion of leading‑zero hex string failed", expected3,
                ByteArrayUtil.hexStringToByteArray(hex3));

        // Odd length string – the method silently drops the last character
        // (len/2 truncates). Verify that behaviour.
        String hex4 = "ABC"; // length 3 -> only first two chars are processed
        byte[] expected4 = new byte[] { (byte)0xAB };
        assertArrayEquals("Conversion of odd‑length hex string did not ignore trailing char",
                expected4, ByteArrayUtil.hexStringToByteArray(hex4));
    }
}

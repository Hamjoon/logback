package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_hexStringToByteArray_5_SBTest {

    @Test
    public void testHexStringToByteArray() {
        // Simple even‑length lower‑case hex string
        String hex1 = "00FF7a";
        byte[] expected1 = new byte[] {0x00, (byte) 0xFF, 0x7A};
        assertArrayEquals("Conversion of lower‑case hex failed", expected1,
                ByteArrayUtil.hexStringToByteArray(hex1));

        // Mixed‑case hex string
        String hex2 = "deadBEEF";
        byte[] expected2 = new byte[] {(byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF};
        assertArrayEquals("Conversion of mixed‑case hex failed", expected2,
                ByteArrayUtil.hexStringToByteArray(hex2));

        // Empty string should yield an empty array
        assertArrayEquals("Empty string should produce empty array",
                new byte[0], ByteArrayUtil.hexStringToByteArray(""));

        // Invalid characters must cause NumberFormatException
        try {
            ByteArrayUtil.hexStringToByteArray("GG");
            fail("Expected NumberFormatException for non‑hex characters");
        } catch (NumberFormatException e) {
            // Expected path
        }
    }
}

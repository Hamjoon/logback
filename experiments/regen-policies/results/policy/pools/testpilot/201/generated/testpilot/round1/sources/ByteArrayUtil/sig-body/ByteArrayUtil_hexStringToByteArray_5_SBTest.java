package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_hexStringToByteArray_5_SBTest {

    @Test
    public void testHexStringToByteArray() {
        // Standard mixed‑case input
        String hex = "00FF7A";
        byte[] expected = new byte[] { 0x00, (byte) 0xFF, 0x7A };
        assertArrayEquals("Conversion of \"00FF7A\" failed", expected,
                ByteArrayUtil.hexStringToByteArray(hex));

        // Lower‑case input
        String hexLower = "deadbeef";
        byte[] expectedLower = new byte[] {
                (byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF };
        assertArrayEquals("Conversion of lower‑case string failed", expectedLower,
                ByteArrayUtil.hexStringToByteArray(hexLower));

        // Empty string should yield an empty array
        assertArrayEquals("Empty string should produce empty byte array",
                new byte[0], ByteArrayUtil.hexStringToByteArray(""));
    }
}

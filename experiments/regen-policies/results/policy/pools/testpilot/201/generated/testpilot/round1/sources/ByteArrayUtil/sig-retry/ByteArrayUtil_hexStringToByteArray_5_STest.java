package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_hexStringToByteArray_5_STest {

    @Test
    public void testHexStringToByteArray() {
        // Normal mixed‑case hex string
        String mixedCase = "0A1b2C";
        byte[] expectedMixed = new byte[] { (byte) 0x0A, (byte) 0x1B, (byte) 0x2C };
        assertArrayEquals("Mixed‑case conversion failed", expectedMixed,
                ByteArrayUtil.hexStringToByteArray(mixedCase));

        // Empty string should yield an empty array
        String empty = "";
        assertArrayEquals("Empty string should return empty array", new byte[0],
                ByteArrayUtil.hexStringToByteArray(empty));

        // Invalid characters should cause IllegalArgumentException
        String invalidChars = "G1";
        try {
            ByteArrayUtil.hexStringToByteArray(invalidChars);
            fail("Expected IllegalArgumentException for non‑hex characters");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Odd length string is handled by prepending a leading zero
        // "ABC" -> "0ABC" -> bytes {0x0A, 0xBC}
        String oddLength = "ABC";
        byte[] expectedOdd = new byte[] { (byte) 0x0A, (byte) 0xBC };
        assertArrayEquals("Odd‑length hex string should be padded with a leading zero",
                expectedOdd, ByteArrayUtil.hexStringToByteArray(oddLength));
    }
}

package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_hexStringToByteArray_5_SBTest {

    @Test
    public void testHexStringToByteArray() {
        // Normal conversion – mixed case
        String hex = "00FF7A";
        byte[] expected = new byte[] {0x00, (byte) 0xFF, 0x7A};
        assertArrayEquals("Conversion of \"00FF7A\" failed", expected,
                ByteArrayUtil.hexStringToByteArray(hex));

        // Lower‑case input
        String lower = "deadbeef";
        byte[] expectedLower = new byte[] {(byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF};
        assertArrayEquals("Conversion of lower‑case hex failed", expectedLower,
                ByteArrayUtil.hexStringToByteArray(lower));

        // Empty string should yield an empty array
        assertArrayEquals("Empty string should produce empty array",
                new byte[0], ByteArrayUtil.hexStringToByteArray(""));

        // Odd length – should throw IllegalArgumentException (as implemented by Logback)
        try {
            ByteArrayUtil.hexStringToByteArray("ABC");
            fail("Expected IllegalArgumentException for odd‑length input");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Non‑hex characters – Logback's implementation does not throw,
        // it converts invalid digits to -1 which results in 0xEF.
        byte[] expectedInvalid = new byte[] {(byte) 0xEF};
        assertArrayEquals("Conversion of non‑hex characters produced unexpected result",
                expectedInvalid, ByteArrayUtil.hexStringToByteArray("GG"));
    }
}

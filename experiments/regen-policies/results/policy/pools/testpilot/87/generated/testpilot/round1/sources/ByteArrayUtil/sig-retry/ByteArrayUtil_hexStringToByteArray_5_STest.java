package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_hexStringToByteArray_5_STest {

    @Test
    public void testHexStringToByteArray() {
        // Normal conversion – mixed case, leading zeros
        byte[] expected = new byte[] { (byte) 0x0A, (byte) 0x1B, (byte) 0xFF };
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray("0a1Bff"));

        // Empty string should yield an empty array
        assertArrayEquals(new byte[0], ByteArrayUtil.hexStringToByteArray(""));

        // Odd‑length string – the implementation pads with a leading zero
        // "ABC" becomes "0ABC" → bytes {0x0A, 0xBC}
        byte[] oddExpected = new byte[] { (byte) 0x0A, (byte) 0xBC };
        assertArrayEquals(oddExpected, ByteArrayUtil.hexStringToByteArray("ABC"));

        // Non‑hex characters – should throw IllegalArgumentException
        try {
            ByteArrayUtil.hexStringToByteArray("GG");
            fail("Expected IllegalArgumentException for non‑hex characters");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}

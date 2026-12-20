package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_hexStringToByteArray_5_STest {

    @Test
    public void testHexStringToByteArray() {
        // normal conversion – upper‑case
        byte[] expected = new byte[] { (byte) 0x0A, (byte) 0x1B, (byte) 0xFF };
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray("0A1BFF"));

        // lower‑case input
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray("0a1bff"));

        // mixed‑case input
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray("0A1bFf"));

        // empty string should yield an empty array
        assertArrayEquals(new byte[0], ByteArrayUtil.hexStringToByteArray(""));

        // odd length – should throw IllegalArgumentException
        try {
            ByteArrayUtil.hexStringToByteArray("ABC");
            fail("Expected IllegalArgumentException for odd‑length hex string");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // non‑hex characters – should throw IllegalArgumentException
        try {
            ByteArrayUtil.hexStringToByteArray("GG");
            fail("Expected IllegalArgumentException for non‑hex characters");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}

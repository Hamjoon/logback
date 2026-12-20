package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_hexStringToByteArray_5_STest {

    @Test
    public void testHexStringToByteArray() {
        // normal conversion, upper‑case hex
        assertArrayEquals(new byte[]{0x00, (byte) 0xFF},
                ByteArrayUtil.hexStringToByteArray("00FF"));

        // lower‑case hex
        assertArrayEquals(new byte[]{(byte) 0xA1, (byte) 0xB2},
                ByteArrayUtil.hexStringToByteArray("a1b2"));

        // mixed case hex
        assertArrayEquals(new byte[]{0x0F, 0x10},
                ByteArrayUtil.hexStringToByteArray("0F10"));

        // empty string should yield an empty array
        assertArrayEquals(new byte[0],
                ByteArrayUtil.hexStringToByteArray(""));

        // odd length – should throw IllegalArgumentException
        try {
            ByteArrayUtil.hexStringToByteArray("ABC");
            fail("Expected IllegalArgumentException for odd‑length input");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // non‑hex characters – should throw IllegalArgumentException
        try {
            ByteArrayUtil.hexStringToByteArray("GG");
            fail("Expected IllegalArgumentException for non‑hex characters");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}

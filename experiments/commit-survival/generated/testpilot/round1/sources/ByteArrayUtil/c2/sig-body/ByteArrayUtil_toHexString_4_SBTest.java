package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_toHexString_4_SBTest {

    @Test
    public void testToHexString() {
        // empty array should yield empty string
        assertEquals("", ByteArrayUtil.toHexString(new byte[]{}));

        // single byte edge cases
        assertEquals("00", ByteArrayUtil.toHexString(new byte[]{0x00}));
        assertEquals("0f", ByteArrayUtil.toHexString(new byte[]{0x0F}));
        assertEquals("a5", ByteArrayUtil.toHexString(new byte[]{(byte) 0xA5}));

        // multiple bytes – verify concatenation and lower‑case output
        byte[] multi = new byte[]{
                (byte) 0x12, (byte) 0x34,
                (byte) 0xAB, (byte) 0xCD,
                (byte) 0xEF
        };
        assertEquals("1234abcdef", ByteArrayUtil.toHexString(multi));

        // negative signed bytes should be treated as unsigned values
        byte[] negatives = new byte[]{(byte) -1, (byte) -128}; // 0xFF, 0x80
        assertEquals("ff80", ByteArrayUtil.toHexString(negatives));
    }
}

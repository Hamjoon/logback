package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_toHexString_4_SBTest {

    @Test
    public void testToHexString() {
        // Empty array should produce an empty string
        assertEquals("", ByteArrayUtil.toHexString(new byte[]{}));

        // Single zero byte should be padded to two characters
        assertEquals("00", ByteArrayUtil.toHexString(new byte[]{0x00}));

        // Single low‑value byte (0x0F) should be padded with a leading zero
        assertEquals("0f", ByteArrayUtil.toHexString(new byte[]{0x0F}));

        // Multiple bytes with typical values
        assertEquals("abcdef", ByteArrayUtil.toHexString(new byte[]{
                (byte) 0xAB, (byte) 0xCD, (byte) 0xEF
        }));

        // Negative byte values are treated as unsigned (0xFF -> "ff")
        assertEquals("ff", ByteArrayUtil.toHexString(new byte[]{(byte) 0xFF}));

        // Mixed values, checking concatenation and padding
        assertEquals("01ff10", ByteArrayUtil.toHexString(new byte[]{
                0x01, (byte) 0xFF, 0x10
        }));
    }
}

package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_toHexString_4_SBTest {

    @Test
    public void testToHexString() {
        // Empty array should yield an empty string
        assertEquals("", ByteArrayUtil.toHexString(new byte[]{}));

        // Single byte values
        assertEquals("00", ByteArrayUtil.toHexString(new byte[]{0}));
        assertEquals("ff", ByteArrayUtil.toHexString(new byte[]{(byte) 0xFF}));

        // Multiple bytes, including values that need a leading zero
        byte[] mixed = new byte[]{0x0A, 0x1B, (byte) 0xC3};
        assertEquals("0a1bc3", ByteArrayUtil.toHexString(mixed));

        // Negative byte values (treated as unsigned)
        byte[] negatives = new byte[]{(byte) -1, (byte) -128};
        assertEquals("ff80", ByteArrayUtil.toHexString(negatives));

        // Verify lower‑case output for values that could be upper‑case
        byte[] lowerCaseCheck = new byte[]{0x0F, 0x10};
        assertEquals("0f10", ByteArrayUtil.toHexString(lowerCaseCheck));
    }
}

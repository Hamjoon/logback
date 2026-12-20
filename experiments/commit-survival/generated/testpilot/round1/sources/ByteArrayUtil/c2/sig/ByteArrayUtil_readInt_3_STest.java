package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_readInt_3_STest {

    @Test
    public void testReadInt() {
        // Byte array containing three distinct 4‑byte sequences:
        // 0x00000001  -> 1
        // 0xFFFFFFFF  -> -1 (signed int)
        // 0x7FFFFFFF  -> Integer.MAX_VALUE
        byte[] bytes = new byte[] {
            0x00, 0x00, 0x00, 0x01,
            (byte)0xFF, (byte)0xFF, (byte)0xFF, (byte)0xFF,
            0x7F, (byte)0xFF, (byte)0xFF, (byte)0xFF
        };

        // Verify correct conversion at different offsets
        assertEquals(1, ByteArrayUtil.readInt(bytes, 0));
        assertEquals(-1, ByteArrayUtil.readInt(bytes, 4));
        assertEquals(Integer.MAX_VALUE, ByteArrayUtil.readInt(bytes, 8));

        // Verify that an out‑of‑bounds offset triggers the expected exception
        try {
            ByteArrayUtil.readInt(bytes, 9); // needs 4 bytes from index 9, but array length is 12
            fail("Expected ArrayIndexOutOfBoundsException");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected exception – test passes
        }
    }
}

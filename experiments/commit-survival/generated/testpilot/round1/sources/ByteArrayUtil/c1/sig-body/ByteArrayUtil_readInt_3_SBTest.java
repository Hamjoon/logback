package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_readInt_3_SBTest {

    @Test
    public void testReadInt() {
        // Simple positive value
        byte[] data1 = new byte[] {0, 0, 0, 1};
        assertEquals(1, ByteArrayUtil.readInt(data1, 0));

        // Mixed bytes forming 0x12345678
        byte[] data2 = new byte[] {0x12, 0x34, 0x56, 0x78};
        assertEquals(0x12345678, ByteArrayUtil.readInt(data2, 0));

        // All bits set -> -1 (two's‑complement)
        byte[] data3 = new byte[] {(byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF};
        assertEquals(-1, ByteArrayUtil.readInt(data3, 0));

        // Verify correct handling of a non‑zero offset
        byte[] data4 = new byte[] {0, 0, 0x01, 0x02, 0x03, 0x04, 0x05};
        assertEquals(0x01020304, ByteArrayUtil.readInt(data4, 2));

        // Ensure an out‑of‑bounds access throws the expected exception
        byte[] data5 = new byte[] {0x01, 0x02, 0x03};
        try {
            ByteArrayUtil.readInt(data5, 0);
            fail("Expected ArrayIndexOutOfBoundsException due to insufficient bytes");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected exception
        }
    }
}

package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_readInt_3_STest {

    @Test
    public void testReadInt() {
        // Test a simple positive integer (big‑endian representation)
        byte[] data1 = new byte[] { 0x01, 0x02, 0x03, 0x04 };
        int expected1 = 0x01020304; // 16909060
        assertEquals("readInt should decode big‑endian bytes correctly", expected1,
                ByteArrayUtil.readInt(data1, 0));

        // Test a negative integer (all bits set)
        byte[] data2 = new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF };
        int expected2 = -1;
        assertEquals("readInt should handle two's‑complement negative values", expected2,
                ByteArrayUtil.readInt(data2, 0));

        // Test with an offset – the method must read from the given position
        byte[] data3 = new byte[] { 0x00, 0x00, 0x00, 0x00, 0x0A, 0x0B, 0x0C, 0x0D };
        int expected3 = 0x0A0B0C0D; // 168496141
        assertEquals("readInt should respect the offset argument", expected3,
                ByteArrayUtil.readInt(data3, 4));

        // Test that an out‑of‑bounds offset throws the expected exception
        try {
            ByteArrayUtil.readInt(data1, 1); // only 3 bytes remain, should fail
            fail("Expected ArrayIndexOutOfBoundsException for insufficient bytes");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected path
        }
    }
}

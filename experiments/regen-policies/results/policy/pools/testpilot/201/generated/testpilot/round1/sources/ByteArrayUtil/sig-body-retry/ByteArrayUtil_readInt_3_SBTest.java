package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_readInt_3_SBTest {

    @Test
    public void testReadInt() {
        // Simple positive value: 0x01020304 => 16909060
        byte[] data = new byte[] {
                0x01, 0x02, 0x03, 0x04,
                0x0A, 0x0B, 0x0C, 0x0D
        };
        int result = ByteArrayUtil.readInt(data, 0);
        assertEquals("Reading from offset 0 should produce 0x01020304", 0x01020304, result);

        // Same bytes but read from offset 4: 0x0A0B0C0D => 168496141
        result = ByteArrayUtil.readInt(data, 4);
        assertEquals("Reading from offset 4 should produce 0x0A0B0C0D", 0x0A0B0C0D, result);

        // Negative number: 0xFFFFFFFF => -1
        byte[] neg = new byte[] { (byte)0xFF, (byte)0xFF, (byte)0xFF, (byte)0xFF };
        result = ByteArrayUtil.readInt(neg, 0);
        assertEquals("All 0xFF bytes should be interpreted as -1", -1, result);

        // Mixed sign bytes: 0x80 00 00 00 => Integer.MIN_VALUE
        byte[] min = new byte[] { (byte)0x80, 0x00, 0x00, 0x00 };
        result = ByteArrayUtil.readInt(min, 0);
        assertEquals("0x80000000 should be Integer.MIN_VALUE", Integer.MIN_VALUE, result);

        // Verify that the method does not depend on values beyond the 4‑byte window
        byte[] extra = new byte[] {
                0x11, 0x22, 0x33, 0x44,
                0x55, 0x66, 0x77, (byte)0x88,
                (byte)0x99, (byte)0xAA, (byte)0xBB, (byte)0xCC
        };
        // Read the int starting at index 2: bytes 0x33 0x44 0x55 0x66
        int expected = (0x33 << 24) | (0x44 << 16) | (0x55 << 8) | 0x66;
        result = ByteArrayUtil.readInt(extra, 2);
        assertEquals("Reading from offset 2 should combine bytes 0x33,0x44,0x55,0x66", expected, result);
    }
}

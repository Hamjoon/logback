package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_readInt_3_SBTest {

    @Test
    public void testReadInt() {
        // Simple positive value: 0x01020304 == 16909060
        byte[] positive = new byte[] {0x01, 0x02, 0x03, 0x04};
        int posResult = ByteArrayUtil.readInt(positive, 0);
        assertEquals(0x01020304, posResult);

        // All bytes 0xFF should produce -1 (signed int)
        byte[] allOnes = new byte[] {(byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF};
        int negResult = ByteArrayUtil.readInt(allOnes, 0);
        assertEquals(-1, negResult);

        // Verify that the offset parameter works correctly
        byte[] withOffset = new byte[] {0x00, 0x00, 0x01, 0x02, 0x03, 0x04};
        int offsetResult = ByteArrayUtil.readInt(withOffset, 2);
        assertEquals(0x01020304, offsetResult);

        // Highest‑order bit set (0x80000000) should be interpreted as a negative int
        byte[] highBit = new byte[] {(byte) 0x80, 0x00, 0x00, 0x00};
        int highBitResult = ByteArrayUtil.readInt(highBit, 0);
        assertEquals(0x80000000, highBitResult);
    }
}

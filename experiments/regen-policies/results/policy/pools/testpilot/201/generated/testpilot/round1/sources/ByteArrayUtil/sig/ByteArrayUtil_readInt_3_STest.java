package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_readInt_3_STest {

    @Test
    public void testReadInt() {
        // Prepare a byte array containing several 4‑byte sequences.
        // 0x00 0x00 0x01 0x02  -> 258
        // 0x7F 0xFF 0xFF 0xFF  -> Integer.MAX_VALUE (2147483647)
        // 0xFF 0xFF 0xFF 0xFF  -> -1
        byte[] data = new byte[] {
                0x00, 0x00, 0x01, 0x02,
                0x7F, (byte)0xFF, (byte)0xFF, (byte)0xFF,
                (byte)0xFF, (byte)0xFF, (byte)0xFF, (byte)0xFF
        };

        // offset 0 -> 0x00000102 == 258
        int valueAt0 = ByteArrayUtil.readInt(data, 0);
        assertEquals("Incorrect int read at offset 0", 258, valueAt0);

        // offset 4 -> 0x7FFFFFFF == Integer.MAX_VALUE
        int valueAt4 = ByteArrayUtil.readInt(data, 4);
        assertEquals("Incorrect int read at offset 4", Integer.MAX_VALUE, valueAt4);

        // offset 8 -> 0xFFFFFFFF == -1 (two's complement)
        int valueAt8 = ByteArrayUtil.readInt(data, 8);
        assertEquals("Incorrect int read at offset 8", -1, valueAt8);

        // Verify that the method respects the offset correctly by reading the same
        // 4‑byte sequence from a different position in a larger array.
        byte[] larger = new byte[20];
        System.arraycopy(data, 0, larger, 5, data.length);
        int shiftedValue = ByteArrayUtil.readInt(larger, 5);
        assertEquals("Method should correctly handle non‑zero offsets in larger arrays", 258, shiftedValue);
    }
}

package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_writeInt_1_STest {

    @Test
    public void testWriteInt() {
        // Prepare a buffer larger than needed and fill it with a known pattern
        byte[] buffer = new byte[8];
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) 0xAA; // sentinel value
        }

        // Write a positive int in big‑endian order
        ByteArrayUtil.writeInt(buffer, 0, 0x01020304);
        // Write a negative int (all bits set) to a different offset
        ByteArrayUtil.writeInt(buffer, 4, -1);

        // Expected result after the two writes
        byte[] expected = new byte[] {
                0x01, 0x02, 0x03, 0x04,
                (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF
        };

        assertArrayEquals("ByteArrayUtil.writeInt should encode ints in big‑endian order", expected, buffer);
    }
}

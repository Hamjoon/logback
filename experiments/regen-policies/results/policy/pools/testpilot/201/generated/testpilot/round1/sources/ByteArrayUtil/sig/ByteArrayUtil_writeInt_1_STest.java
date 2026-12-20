package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_writeInt_1_STest {

    @Test
    public void testWriteInt() {
        // Prepare a buffer large enough for two int writes
        byte[] buffer = new byte[8];

        // Write Integer.MAX_VALUE (0x7fffffff) at offset 0
        ByteArrayUtil.writeInt(buffer, 0, Integer.MAX_VALUE);
        assertEquals((byte) 0x7f, buffer[0]); // most‑significant byte
        assertEquals((byte) 0xff, buffer[1]);
        assertEquals((byte) 0xff, buffer[2]);
        assertEquals((byte) 0xff, buffer[3]); // least‑significant byte

        // Write Integer.MIN_VALUE (0x80000000) at offset 4
        ByteArrayUtil.writeInt(buffer, 4, Integer.MIN_VALUE);
        assertEquals((byte) 0x80, buffer[4]); // most‑significant byte (sign bit set)
        assertEquals((byte) 0x00, buffer[5]);
        assertEquals((byte) 0x00, buffer[6]);
        assertEquals((byte) 0x00, buffer[7]); // least‑significant byte

        // Verify that the two writes did not interfere with each other
        // (bytes 0‑3 should still represent Integer.MAX_VALUE)
        assertEquals((byte) 0x7f, buffer[0]);
        assertEquals((byte) 0xff, buffer[1]);
        assertEquals((byte) 0xff, buffer[2]);
        assertEquals((byte) 0xff, buffer[3]);
    }
}

package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_writeInt_1_SBTest {

    @Test
    public void testWriteInt() {
        // ----- Scenario 1: write a positive int into the middle of a larger array -----
        byte[] buffer = new byte[8];
        // Fill with a sentinel value to detect unintended modifications
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) 0x7F;
        }

        int value = 0x01020304; // Expected byte order: 01 02 03 04 (big‑endian)
        ByteArrayUtil.writeInt(buffer, 2, value);

        // Verify the four bytes written at the correct offset
        assertEquals(0x01, buffer[2] & 0xFF);
        assertEquals(0x02, buffer[3] & 0xFF);
        assertEquals(0x03, buffer[4] & 0xFF);
        assertEquals(0x04, buffer[5] & 0xFF);

        // Verify that bytes outside the written region remain unchanged
        assertEquals(0x7F, buffer[0] & 0xFF);
        assertEquals(0x7F, buffer[1] & 0xFF);
        assertEquals(0x7F, buffer[6] & 0xFF);
        assertEquals(0x7F, buffer[7] & 0xFF);

        // ----- Scenario 2: write the maximum negative int (all bits set) at offset 0 -----
        byte[] smallBuffer = new byte[4];
        ByteArrayUtil.writeInt(smallBuffer, 0, -1); // -1 == 0xFFFFFFFF

        // Expected result: four bytes each equal to 0xFF
        byte[] expectedAllOnes = new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF };
        assertArrayEquals(expectedAllOnes, smallBuffer);
    }
}

package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ByteArrayUtil_writeInt_1_STest {

    @Test
    public void testWriteInt() {
        // Prepare a buffer filled with a sentinel value
        byte[] buffer = new byte[8];
        Arrays.fill(buffer, (byte) 0x7F);

        // Value to write: 0x01020304 (big‑endian representation 01 02 03 04)
        int posValue = 0x01020304;
        ByteArrayUtil.writeInt(buffer, 2, posValue);

        // Verify the four bytes written at the correct offset
        assertEquals((byte) 0x01, buffer[2]);
        assertEquals((byte) 0x02, buffer[3]);
        assertEquals((byte) 0x03, buffer[4]);
        assertEquals((byte) 0x04, buffer[5]);

        // Verify that bytes outside the written region remain unchanged
        assertEquals((byte) 0x7F, buffer[0]);
        assertEquals((byte) 0x7F, buffer[1]);
        assertEquals((byte) 0x7F, buffer[6]);
        assertEquals((byte) 0x7F, buffer[7]);

        // Now test a negative integer (two's complement)
        int negValue = -0x01020304; // 0xFEFDFCFCh in hex
        ByteArrayUtil.writeInt(buffer, 0, negValue);

        // Expected big‑endian bytes: FE FD FC FC
        assertEquals((byte) 0xFE, buffer[0]);
        assertEquals((byte) 0xFD, buffer[1]);
        assertEquals((byte) 0xFC, buffer[2]);
        assertEquals((byte) 0xFC, buffer[3]);

        // Ensure the rest of the array (positions 4‑7) stayed as before
        assertEquals((byte) 0x03, buffer[4]);
        assertEquals((byte) 0x04, buffer[5]);
        assertEquals((byte) 0x7F, buffer[6]);
        assertEquals((byte) 0x7F, buffer[7]);
    }
}

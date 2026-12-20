package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_writeInt_1_STest {

    @Test
    public void testWriteInt() {
        // Test 1: write a positive int at offset 0
        byte[] array1 = new byte[4];
        int value1 = 0x01020304; // expected bytes: 01 02 03 04
        ByteArrayUtil.writeInt(array1, 0, value1);
        assertEquals((byte)0x01, array1[0]);
        assertEquals((byte)0x02, array1[1]);
        assertEquals((byte)0x03, array1[2]);
        assertEquals((byte)0x04, array1[3]);

        // Test 2: write a negative int (all bits set) at offset 0
        byte[] array2 = new byte[4];
        int value2 = -1; // expected bytes: FF FF FF FF
        ByteArrayUtil.writeInt(array2, 0, value2);
        for (int i = 0; i < 4; i++) {
            assertEquals((byte)0xFF, array2[i]);
        }

        // Test 3: write an int at a non‑zero offset and ensure surrounding bytes are untouched
        byte[] array3 = new byte[6];
        // Fill the whole array with a sentinel value
        for (int i = 0; i < array3.length; i++) {
            array3[i] = (byte)0x7A;
        }
        int value3 = 0x0A0B0C0D; // expected bytes: 0A 0B 0C 0D
        ByteArrayUtil.writeInt(array3, 2, value3);
        // Bytes before the offset should remain unchanged
        assertEquals((byte)0x7A, array3[0]);
        assertEquals((byte)0x7A, array3[1]);
        // Bytes written by writeInt
        assertEquals((byte)0x0A, array3[2]);
        assertEquals((byte)0x0B, array3[3]);
        assertEquals((byte)0x0C, array3[4]);
        assertEquals((byte)0x0D, array3[5]);
    }
}

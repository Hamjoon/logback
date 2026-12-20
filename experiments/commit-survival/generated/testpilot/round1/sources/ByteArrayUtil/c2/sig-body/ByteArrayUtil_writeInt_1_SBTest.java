package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ByteArrayUtil_writeInt_1_SBTest {

    @Test
    public void testWriteInt() {
        // Prepare a buffer larger than needed and fill it with a sentinel value.
        byte[] buffer = new byte[10];
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) 0x7A; // arbitrary non‑zero sentinel
        }

        // Test a positive integer that maps cleanly to distinct bytes.
        int value = 0x01020304;
        int offset = 2;
        ByteArrayUtil.writeInt(buffer, offset, value);

        // Verify that the four bytes starting at the offset contain the expected big‑endian representation.
        assertEquals((byte) 0x01, buffer[offset]);
        assertEquals((byte) 0x02, buffer[offset + 1]);
        assertEquals((byte) 0x03, buffer[offset + 2]);
        assertEquals((byte) 0x04, buffer[offset + 3]);

        // Verify that bytes outside the written region remain unchanged.
        assertEquals((byte) 0x7A, buffer[0]);
        assertEquals((byte) 0x7A, buffer[1]);
        assertEquals((byte) 0x7A, buffer[6]);
        assertEquals((byte) 0x7A, buffer[9]);

        // Test a negative integer (all bits set) to ensure sign extension is handled correctly.
        int negativeValue = -1; // 0xFFFFFFFF
        ByteArrayUtil.writeInt(buffer, offset, negativeValue);

        // All four bytes should now be 0xFF.
        for (int i = 0; i < 4; i++) {
            assertEquals((byte) 0xFF, buffer[offset + i]);
        }

        // Ensure the surrounding bytes are still the sentinel value.
        assertEquals((byte) 0x7A, buffer[0]);
        assertEquals((byte) 0x7A, buffer[1]);
        assertEquals((byte) 0x7A, buffer[6]);
        assertEquals((byte) 0x7A, buffer[9]);
    }
}

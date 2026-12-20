package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link ByteArrayUtil#writeInt(java.io.ByteArrayOutputStream, int)}.
 */
public class ByteArrayUtil_writeInt_2_STest {

    @Test
    public void testWriteInt() {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: write three different integers
        ByteArrayUtil.writeInt(baos, 0x01020304); // normal positive value
        ByteArrayUtil.writeInt(baos, 0);          // zero
        ByteArrayUtil.writeInt(baos, -1);         // all bits set (0xFFFFFFFF)

        // Assert: the output should be the big‑endian byte representation of the three ints
        byte[] expected = new byte[] {
                0x01, 0x02, 0x03, 0x04,   // 0x01020304
                0x00, 0x00, 0x00, 0x00,   // 0
                (byte)0xFF, (byte)0xFF, (byte)0xFF, (byte)0xFF // -1 (0xFFFFFFFF)
        };

        assertArrayEquals("ByteArrayOutputStream should contain the correct big‑endian bytes",
                expected, baos.toByteArray());
    }
}

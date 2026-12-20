package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import java.io.ByteArrayOutputStream;

public class ByteArrayUtil_writeInt_2_SBTest {

    @Test
    public void testWriteInt() {
        // Arrange: a fresh ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act: write three distinct int values
        ByteArrayUtil.writeInt(baos, 0x01020304);          // normal positive value
        ByteArrayUtil.writeInt(baos, -1);                  // all bits set
        ByteArrayUtil.writeInt(baos, Integer.MIN_VALUE);  // 0x80000000

        // Assert: the resulting byte array matches the expected big‑endian representation
        byte[] expected = new byte[] {
                0x01, 0x02, 0x03, 0x04,               // 0x01020304
                (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, // -1
                (byte) 0x80, 0x00, 0x00, 0x00        // Integer.MIN_VALUE
        };
        byte[] actual = baos.toByteArray();

        assertArrayEquals("ByteArrayUtil.writeInt should write the int in big‑endian order", expected, actual);
    }
}

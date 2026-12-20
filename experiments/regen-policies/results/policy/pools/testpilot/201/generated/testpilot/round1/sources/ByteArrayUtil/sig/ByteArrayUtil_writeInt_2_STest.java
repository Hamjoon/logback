package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;

public class ByteArrayUtil_writeInt_2_STest {

    @Test
    public void testWriteInt() {
        // Helper to compute expected big‑endian byte array for an int
        java.util.function.IntFunction<byte[]> expectedBytes = i -> new byte[] {
                (byte) ((i >>> 24) & 0xFF),
                (byte) ((i >>> 16) & 0xFF),
                (byte) ((i >>> 8) & 0xFF),
                (byte) (i & 0xFF)
        };

        int[] testValues = {
                0,
                1,
                -1,
                0x7F_FF_FF_FF,   // Integer.MAX_VALUE
                0x80_00_00_00,   // Integer.MIN_VALUE
                0x12_34_56_78,
                -0x12_34_56_78
        };

        for (int value : testValues) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ByteArrayUtil.writeInt(baos, value);
            byte[] actual = baos.toByteArray();
            byte[] expected = expectedBytes.apply(value);

            // Verify length
            assertEquals("Byte array length should be 4 for value " + value, 4, actual.length);
            // Verify content byte‑by‑byte
            assertArrayEquals("Incorrect byte representation for value " + value, expected, actual);
        }
    }
}

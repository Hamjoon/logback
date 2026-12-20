package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;

public class ByteArrayUtil_writeInt_2_STest {

    @Test
    public void testWriteInt() {
        // A set of representative int values, covering edge cases and typical values.
        int[] testValues = new int[] {
                0,                      // all zeroes
                1,                      // simple positive
                -1,                     // all bits set
                Integer.MAX_VALUE,     // 0x7fffffff
                Integer.MIN_VALUE,     // 0x80000000
                0x01020304,            // distinct byte pattern
                0xA5A5A5A5             // alternating pattern
        };

        for (int value : testValues) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ByteArrayUtil.writeInt(baos, value);
            byte[] actual = baos.toByteArray();

            // Expected big‑endian representation of the int.
            byte[] expected = new byte[] {
                    (byte) ((value >>> 24) & 0xFF),
                    (byte) ((value >>> 16) & 0xFF),
                    (byte) ((value >>> 8) & 0xFF),
                    (byte) (value & 0xFF)
            };

            assertArrayEquals(
                    "Byte representation mismatch for value: " + value,
                    expected,
                    actual
            );
        }
    }
}

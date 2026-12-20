package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;

public class ByteArrayUtil_writeInt_2_SBTest {

    @Test
    public void testWriteInt() {
        // Test data: a set of ints covering typical, boundary and negative cases
        int[] testValues = new int[] {
                0,
                1,
                -1,
                Integer.MAX_VALUE,
                Integer.MIN_VALUE,
                0x01020304,
                0xA0B0C0D0
        };

        for (int value : testValues) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ByteArrayUtil.writeInt(baos, value);
            byte[] actual = baos.toByteArray();

            // Expected big‑endian representation
            byte[] expected = new byte[4];
            expected[0] = (byte) (value >>> 24);
            expected[1] = (byte) (value >>> 16);
            expected[2] = (byte) (value >>> 8);
            expected[3] = (byte) value;

            assertArrayEquals(
                    "Byte representation mismatch for value: " + value,
                    expected,
                    actual);
        }
    }
}

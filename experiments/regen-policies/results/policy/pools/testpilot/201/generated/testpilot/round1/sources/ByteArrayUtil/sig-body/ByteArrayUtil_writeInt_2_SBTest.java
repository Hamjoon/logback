package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;

public class ByteArrayUtil_writeInt_2_SBTest {

    @Test
    public void testWriteInt() {
        // Test a variety of int values, including edge cases.
        int[] testValues = {
                0,
                1,
                -1,
                0x7F_FF_FF_FF, // Integer.MAX_VALUE
                0x80_00_00_00, // Integer.MIN_VALUE
                0x12_34_56_78,
                0xFF_FF_FF_FF  // -1 again, but explicit hex
        };

        for (int value : testValues) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ByteArrayUtil.writeInt(baos, value);
            byte[] actual = baos.toByteArray();

            // Build the expected big‑endian representation manually.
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

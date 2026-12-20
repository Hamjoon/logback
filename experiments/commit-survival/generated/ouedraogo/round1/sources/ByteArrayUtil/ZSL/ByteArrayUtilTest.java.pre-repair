package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayOutputStream;

public class ByteArrayUtilTest {

    // ----------------------------------------------------------------------
    // writeInt(byte[], int, int)  &  readInt(byte[], int)
    // ----------------------------------------------------------------------
    @Test
    public void testWriteAndReadIntAtZeroOffset() {
        int[] testValues = {
                0,
                1,
                -1,
                Integer.MAX_VALUE,
                Integer.MIN_VALUE,
                0x00FF00FF,
                0xFF00FF00
        };
        for (int value : testValues) {
            byte[] buffer = new byte[4];
            ByteArrayUtil.writeInt(buffer, 0, value);
            int readBack = ByteArrayUtil.readInt(buffer, 0);
            assertEquals("Round‑trip failed for value: " + value, value, readBack);
        }
    }

    @Test
    public void testWriteIntWithNonZeroOffset() {
        byte[] buffer = new byte[8];
        // initialise with a known pattern
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) i;
        }

        int value = 0xA1B2C3D4;
        int offset = 2;
        ByteArrayUtil.writeInt(buffer, offset, value);

        // bytes before the offset must stay unchanged
        assertEquals(0, buffer[0]);
        assertEquals(1, buffer[1]);

        // verify the written 4 bytes
        assertEquals((byte) 0xA1, buffer[2]);
        assertEquals((byte) 0xB2, buffer[3]);
        assertEquals((byte) 0xC3, buffer[4]);
        assertEquals((byte) 0xD4, buffer[5]);

        // bytes after the written region must stay unchanged
        assertEquals(6, buffer[6]);
        assertEquals(7, buffer[7]);

        // reading back from the same offset yields the original int
        int readBack = ByteArrayUtil.readInt(buffer, offset);
        assertEquals(value, readBack);
    }

    // ----------------------------------------------------------------------
    // writeInt(ByteArrayOutputStream, int)
    // ----------------------------------------------------------------------
    @Test
    public void testWriteIntToByteArrayOutputStream() {
        int[] testValues = {
                0x01020304,
                0xFFFFFFFF,
                0x00000000,
                -123456789
        };
        for (int value : testValues) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ByteArrayUtil.writeInt(baos, value);
            byte[] bytes = baos.toByteArray();
            assertEquals("ByteArrayOutputStream should contain exactly 4 bytes", 4, bytes.length);
            // Build the expected byte array manually (big‑endian)
            byte[] expected = new byte[] {
                    (byte) (value >>> 24),
                    (byte) (value >>> 16),
                    (byte) (value >>> 8),
                    (byte) value
            };
            assertArrayEquals("Written bytes differ for value: " + value, expected, bytes);
        }
    }

    // ----------------------------------------------------------------------
    // toHexString(byte[])
    // ----------------------------------------------------------------------
    @Test
    public void testToHexStringEmptyArray() {
        byte[] empty = new byte[0];
        assertEquals("", ByteArrayUtil.toHexString(empty));
    }

    @Test
    public void testToHexStringSingleByte() {
        byte[] data = new byte[] { (byte) 0x0A };
        assertEquals("0a", ByteArrayUtil.toHexString(data));
    }

    @Test
    public void testToHexStringMultipleBytes() {
        byte[] data = new byte[] {
                (byte) 0x00,
                (byte) 0x0F,
                (byte) 0x10,
                (byte) 0x7F,
                (byte) 0x80,
                (byte) 0xFF
        };
        // Expected string: 00 0f 10 7f 80 ff -> "000f107f80ff"
        assertEquals("000f107f80ff", ByteArrayUtil.toHexString(data));
    }

    // ----------------------------------------------------------------------
    // hexStringToByteArray(String)
    // ----------------------------------------------------------------------
    @Test
    public void testHexStringToByteArrayRoundTrip() {
        byte[] original = new byte[] {
                (byte) 0x00,
                (byte) 0x7A,
                (byte) 0xFF,
                (byte) 0x13,
                (byte) 0x80
        };
        String hex = ByteArrayUtil.toHexString(original);
        byte[] result = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals("Round‑trip conversion failed", original, result);
    }

    @Test
    public void testHexStringToByteArrayUpperAndLowerCase() {
        String mixedCase = "aBcDeF0123";
        // The expected byte array is: 0xAB, 0xCD, 0xEF, 0x01, 0x23
        byte[] expected = new byte[] {
                (byte) 0xAB,
                (byte) 0xCD,
                (byte) 0xEF,
                (byte) 0x01,
                (byte) 0x23
        };
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray(mixedCase));
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArrayInvalidCharacters() {
        // Contains 'G' which is not a valid hex digit
        ByteArrayUtil.hexStringToByteArray("00G1");
    }

    // ----------------------------------------------------------------------
    // Integration test: writeInt -> toHexString -> hexStringToByteArray -> readInt
    // ----------------------------------------------------------------------
    @Test
    public void testFullCycleIntegration() {
        int[] values = {
                0,
                123456,
                -654321,
                Integer.MAX_VALUE,
                Integer.MIN_VALUE
        };
        for (int value : values) {
            // 1. write int to a byte array
            byte[] buffer = new byte[4];
            ByteArrayUtil.writeInt(buffer, 0, value);

            // 2. convert to hex string
            String hex = ByteArrayUtil.toHexString(buffer);

            // 3. convert back to byte array
            byte[] roundTrip = ByteArrayUtil.hexStringToByteArray(hex);

            // 4. read int back
            int readBack = ByteArrayUtil.readInt(roundTrip, 0);

            assertEquals("Full cycle failed for value: " + value, value, readBack);
        }
    }
}

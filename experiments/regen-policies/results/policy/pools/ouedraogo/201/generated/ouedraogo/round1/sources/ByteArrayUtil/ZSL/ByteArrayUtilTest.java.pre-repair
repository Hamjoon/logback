package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayOutputStream;
import java.util.Random;

public class ByteArrayUtilTest {

    // Helper to compute expected big‑endian byte representation of an int
    private static byte[] intToBytesBigEndian(int value) {
        byte[] b = new byte[4];
        for (int j = 0; j < 4; j++) {
            int shift = 24 - j * 8;
            b[j] = (byte) (value >>> shift);
        }
        return b;
    }

    @Test
    public void testWriteIntAndReadInt_RoundTripAtZeroOffset() {
        int[] testValues = {
                0,
                1,
                -1,
                Integer.MAX_VALUE,
                Integer.MIN_VALUE,
                0x12345678,
                0x7F000001
        };

        for (int value : testValues) {
            byte[] buffer = new byte[4];
            ByteArrayUtil.writeInt(buffer, 0, value);
            int readBack = ByteArrayUtil.readInt(buffer, 0);
            assertEquals("Round‑trip failed for value: " + value, value, readBack);
        }
    }

    @Test
    public void testWriteInt_WithOffset() {
        int value = 0x0A0B0C0D;
        byte[] buffer = new byte[10]; // extra space before and after
        int offset = 3;
        ByteArrayUtil.writeInt(buffer, offset, value);
        // Verify surrounding bytes are unchanged (remain zero)
        for (int i = 0; i < offset; i++) {
            assertEquals(0, buffer[i]);
        }
        for (int i = offset + 4; i < buffer.length; i++) {
            assertEquals(0, buffer[i]);
        }
        // Verify the written bytes match the expected big‑endian representation
        byte[] expected = intToBytesBigEndian(value);
        for (int i = 0; i < 4; i++) {
            assertEquals(expected[i], buffer[offset + i]);
        }
        // Read back using the same offset
        int readBack = ByteArrayUtil.readInt(buffer, offset);
        assertEquals(value, readBack);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testReadInt_InsufficientArrayLength_ShouldThrow() {
        byte[] tooSmall = new byte[3]; // less than 4 bytes
        ByteArrayUtil.readInt(tooSmall, 0);
    }

    @Test
    public void testWriteInt_ByteArrayOutputStream() {
        int[] testValues = {
                0,
                -1,
                0x01020304,
                0x7FFFFFFF,
                Integer.MIN_VALUE
        };

        for (int value : testValues) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ByteArrayUtil.writeInt(baos, value);
            byte[] written = baos.toByteArray();
            assertEquals("ByteArrayOutputStream should contain exactly 4 bytes", 4, written.length);
            byte[] expected = intToBytesBigEndian(value);
            assertArrayEquals("Incorrect byte sequence for value " + value, expected, written);
        }
    }

    @Test
    public void testToHexString_BasicCases() {
        // Single byte values
        assertEquals("00", ByteArrayUtil.toHexString(new byte[]{0x00}));
        assertEquals("0a", ByteArrayUtil.toHexString(new byte[]{0x0A}));
        assertEquals("ff", ByteArrayUtil.toHexString(new byte[]{(byte) 0xFF}));

        // Multiple bytes, including leading zeros
        byte[] mixed = new byte[]{0x00, (byte) 0xAB, 0x0F, (byte) 0xFF};
        assertEquals("00ab0fff", ByteArrayUtil.toHexString(mixed));
    }

    @Test
    public void testHexStringToByteArray_RoundTrip() {
        byte[] original = new byte[]{0x00, (byte) 0xAB, 0x0F, (byte) 0xFF, (byte) 0x80};
        String hex = ByteArrayUtil.toHexString(original);
        byte[] result = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals("Hex round‑trip did not produce original array", original, result);
    }

    @Test
    public void testHexStringToByteArray_KnownValues() {
        String hex = "deadbeef";
        byte[] expected = new byte[]{(byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF};
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray(hex));
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArray_InvalidCharacters_ShouldThrow() {
        ByteArrayUtil.hexStringToByteArray("zz");
    }

    @Test
    public void testHexStringToByteArray_OddLength_IgnoresTrailingChar() {
        // According to the implementation, the trailing character is ignored.
        String odd = "abc"; // length 3 -> only "ab" is parsed, "c" is dropped
        byte[] result = ByteArrayUtil.hexStringToByteArray(odd);
        assertEquals(1, result.length);
        assertArrayEquals(new byte[]{(byte) 0xAB}, result);
    }

    @Test
    public void testWriteAndReadInt_RandomValues() {
        Random rng = new Random(12345L);
        for (int i = 0; i < 1000; i++) {
            int value = rng.nextInt();
            byte[] buffer = new byte[8];
            int offset = rng.nextInt(5); // ensure offset + 4 <= 8
            ByteArrayUtil.writeInt(buffer, offset, value);
            int read = ByteArrayUtil.readInt(buffer, offset);
            assertEquals("Mismatch at iteration " + i, value, read);
        }
    }

    @Test
    public void testToHexString_EmptyArray() {
        assertEquals("", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test
    public void testHexStringToByteArray_EmptyString() {
        assertArrayEquals(new byte[0], ByteArrayUtil.hexStringToByteArray(""));
    }
}

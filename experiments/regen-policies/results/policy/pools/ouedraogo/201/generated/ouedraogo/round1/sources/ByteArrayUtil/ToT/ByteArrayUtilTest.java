package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link ByteArrayUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>writeInt into a raw byte array at various offsets</li>
 *   <li>writeInt into a {@link ByteArrayOutputStream}</li>
 *   <li>readInt from a raw byte array (including negative and extreme values)</li>
 *   <li>toHexString for normal, empty and single‑byte arrays</li>
 *   <li>hexStringToByteArray for valid inputs, odd‑length strings and malformed hex digits</li>
 *   <li>Round‑trip conversions between the hex utilities</li>
 * </ul>
 *
 * No external mocking frameworks are used – only the public API that
 * exists in {@code ByteArrayUtil} and standard JDK classes.
 */
public class ByteArrayUtilTest {

    // -------------------------------------------------------------------------
    // writeInt(byte[], int, int)  &  readInt(byte[], int)
    // -------------------------------------------------------------------------

    @Test
    public void testWriteAndReadIntAtZeroOffset() {
        byte[] buffer = new byte[4];
        int original = 0x01020304; // 16909060 decimal

        ByteArrayUtil.writeInt(buffer, 0, original);
        int readBack = ByteArrayUtil.readInt(buffer, 0);

        assertEquals("Read value must equal the written value", original, readBack);
        // Verify the actual byte pattern (big‑endian)
        assertArrayEquals(new byte[] {0x01, 0x02, 0x03, 0x04}, buffer);
    }

    @Test
    public void testWriteAndReadIntWithOffset() {
        byte[] buffer = new byte[10]; // extra space before and after
        int value = -123456789; // 0xF8A432EB

        // write at offset 3
        ByteArrayUtil.writeInt(buffer, 3, value);
        // read back from the same offset
        int readBack = ByteArrayUtil.readInt(buffer, 3);

        assertEquals("Value read from offset must match the written one", value, readBack);
        // Verify that surrounding bytes are untouched (remain zero)
        for (int i = 0; i < buffer.length; i++) {
            if (i >= 3 && i < 7) {
                continue; // those bytes were written
            }
            assertEquals("Byte at index " + i + " should stay zero", 0, buffer[i]);
        }
    }

    @Test
    public void testWriteIntBoundaryValues() {
        byte[] buffer = new byte[8];

        // Integer.MAX_VALUE = 0x7fffffff
        ByteArrayUtil.writeInt(buffer, 0, Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, ByteArrayUtil.readInt(buffer, 0));

        // Integer.MIN_VALUE = 0x80000000
        ByteArrayUtil.writeInt(buffer, 4, Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, ByteArrayUtil.readInt(buffer, 4));
    }

    // -------------------------------------------------------------------------
    // writeInt(ByteArrayOutputStream, int)
    // -------------------------------------------------------------------------

    @Test
    public void testWriteIntToByteArrayOutputStream() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int value = 0xA1B2C3D4; // arbitrary

        ByteArrayUtil.writeInt(baos, value);
        byte[] result = baos.toByteArray();

        assertEquals("Four bytes must be written", 4, result.length);
        assertArrayEquals(new byte[] {(byte)0xA1, (byte)0xB2, (byte)0xC3, (byte)0xD4}, result);
    }

    // -------------------------------------------------------------------------
    // toHexString(byte[])
    // -------------------------------------------------------------------------

    @Test
    public void testToHexStringTypical() {
        byte[] data = new byte[] {0x00, 0x0F, (byte)0xA5, (byte)0xFF};
        String hex = ByteArrayUtil.toHexString(data);
        assertEquals("Hex representation must be zero‑padded", "000fa5ff", hex);
    }

    @Test
    public void testToHexStringEmptyArray() {
        assertEquals("Empty array should yield empty string", "", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test
    public void testToHexStringSingleByte() {
        assertEquals("Single byte 0x0A must become \"0a\"", "0a", ByteArrayUtil.toHexString(new byte[] {0x0A}));
    }

    // -------------------------------------------------------------------------
    // hexStringToByteArray(String)
    // -------------------------------------------------------------------------

    @Test
    public void testHexStringToByteArrayTypical() {
        String hex = "deadbeef";
        byte[] expected = new byte[] {(byte)0xDE, (byte)0xAD, (byte)0xBE, (byte)0xEF};

        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals("Conversion from hex string to byte array must match expected bytes", expected, actual);
    }

    @Test
    public void testHexStringToByteArrayRoundTrip() {
        byte[] original = new byte[] {0x01, (byte)0xFF, 0x00, 0x7A};
        String hex = ByteArrayUtil.toHexString(original);
        byte[] roundTrip = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals("Round‑trip through toHexString / hexStringToByteArray must preserve data", original, roundTrip);
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArrayInvalidCharacters() {
        // Contains 'G' which is not a valid hex digit
        ByteArrayUtil.hexStringToByteArray("01G2");
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testHexStringToByteArrayOddLength() {
        // Odd number of characters – the method will try to access substring(j, j+2) beyond the end
        ByteArrayUtil.hexStringToByteArray("ABC");
    }

    @Test(expected = NullPointerException.class)
    public void testHexStringToByteArrayNullInput() {
        ByteArrayUtil.hexStringToByteArray(null);
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks combining utilities
    // -------------------------------------------------------------------------

    @Test
    public void testWriteReadIntAndHexConversionCombined() {
        int value = -42; // 0xFFFFFFD6
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ByteArrayUtil.writeInt(baos, value);
        byte[] intBytes = baos.toByteArray();

        // Convert to hex and back
        String hex = ByteArrayUtil.toHexString(intBytes);
        byte[] back = ByteArrayUtil.hexStringToByteArray(hex);

        // The byte arrays must be identical
        assertArrayEquals("Hex conversion must be lossless", intBytes, back);

        // Finally, read the int back
        int roundTrip = ByteArrayUtil.readInt(back, 0);
        assertEquals("Final int read must equal original", value, roundTrip);
    }

    // -------------------------------------------------------------------------
    // Defensive checks for offset bounds (should throw ArrayIndexOutOfBoundsException)
    // -------------------------------------------------------------------------

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testWriteIntOffsetOutOfBounds() {
        byte[] buffer = new byte[4];
        // offset 2 would require bytes at indices 2,3,4,5 -> out of range
        ByteArrayUtil.writeInt(buffer, 2, 123);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testReadIntOffsetOutOfBounds() {
        byte[] buffer = new byte[4];
        // offset 1 would need bytes 1..4, the last index is 4 (out of range)
        ByteArrayUtil.readInt(buffer, 1);
    }
}

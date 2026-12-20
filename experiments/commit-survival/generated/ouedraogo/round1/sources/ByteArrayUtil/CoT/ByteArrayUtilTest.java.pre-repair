package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.io.ByteArrayOutputStream;

/**
 * Test suite for {@link ByteArrayUtil}.
 *
 * The test cases cover:
 * <ul>
 *   <li>Public API: {@code toHexString} and {@code hexStringToByteArray}</li>
 *   <li>Package‑private helpers: {@code writeInt}, {@code readInt}</li>
 *   <li>Edge cases such as empty inputs, null arguments, odd‑length hex strings,
 *       non‑hex characters and array bounds.</li>
 * </ul>
 */
public class ByteArrayUtilTest {

    /** --------------------------------------------------------------------
     *  1. List of public methods (extracted from ByteArrayUtil)
     *  --------------------------------------------------------------------
     *  public static String toHexString(byte[] ba)
     *  public static byte[] hexStringToByteArray(String s)
     *  --------------------------------------------------------------------
     */

    // --------------------------------------------------------------------
    // Basic functionality tests for the public methods
    // --------------------------------------------------------------------
    @Test
    public void testToHexString_basic() {
        byte[] data = new byte[] { (byte)0x00, (byte)0x0F, (byte)0xA5, (byte)0xFF };
        String hex = ByteArrayUtil.toHexString(data);
        assertEquals("000fa5ff", hex);
    }

    @Test
    public void testHexStringToByteArray_basic() {
        String hex = "deadbeef";
        byte[] bytes = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(new byte[] { (byte)0xDE, (byte)0xAD, (byte)0xBE, (byte)0xEF }, bytes);
    }

    // --------------------------------------------------------------------
    // Round‑trip tests for the public methods
    // --------------------------------------------------------------------
    @Test
    public void testHexStringRoundTrip_randomBytes() {
        byte[] original = new byte[16];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i * 13); // deterministic pseudo‑random data
        }
        String hex = ByteArrayUtil.toHexString(original);
        byte[] restored = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(original, restored);
    }

    // --------------------------------------------------------------------
    // Edge‑case tests for the public methods
    // --------------------------------------------------------------------
    @Test
    public void testToHexString_emptyArray() {
        assertEquals("", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test(expected = NullPointerException.class)
    public void testToHexString_nullArray() {
        ByteArrayUtil.toHexString(null);
    }

    @Test
    public void testHexStringToByteArray_emptyString() {
        assertArrayEquals(new byte[0], ByteArrayUtil.hexStringToByteArray(""));
    }

    @Test(expected = NullPointerException.class)
    public void testHexStringToByteArray_nullString() {
        ByteArrayUtil.hexStringToByteArray(null);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testHexStringToByteArray_oddLength() {
        // Length 3 -> the loop will try to access substring(2,4) which is out of bounds
        ByteArrayUtil.hexStringToByteArray("ABC");
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArray_invalidCharacters() {
        ByteArrayUtil.hexStringToByteArray("GG"); // 'G' is not a valid hex digit
    }

    // --------------------------------------------------------------------
    // Tests for package‑private writeInt/readInt helpers (same package -> accessible)
    // --------------------------------------------------------------------
    @Test
    public void testWriteAndReadInt_usingByteArray() {
        byte[] buffer = new byte[8]; // enough space for two ints
        int first = 0x12345678;
        int second = -1; // 0xFFFFFFFF

        ByteArrayUtil.writeInt(buffer, 0, first);
        ByteArrayUtil.writeInt(buffer, 4, second);

        assertEquals(first, ByteArrayUtil.readInt(buffer, 0));
        assertEquals(second, ByteArrayUtil.readInt(buffer, 4));
    }

    @Test
    public void testWriteAndReadInt_boundaryOffsets() {
        byte[] buffer = new byte[4];
        int value = Integer.MIN_VALUE; // 0x80000000
        ByteArrayUtil.writeInt(buffer, 0, value);
        assertEquals(value, ByteArrayUtil.readInt(buffer, 0));
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testWriteInt_arrayTooSmall() {
        byte[] buffer = new byte[3]; // not enough space for 4 bytes
        ByteArrayUtil.writeInt(buffer, 0, 0);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testReadInt_arrayTooSmall() {
        byte[] buffer = new byte[3];
        // The method will attempt to read 4 bytes starting at offset 0
        ByteArrayUtil.readInt(buffer, 0);
    }

    @Test
    public void testWriteInt_toByteArrayOutputStream() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int value = 0x0A0B0C0D;
        ByteArrayUtil.writeInt(baos, value);
        byte[] result = baos.toByteArray();
        assertEquals(4, result.length);
        // Verify that the bytes are big‑endian
        assertThat(result, is(new byte[] { 0x0A, 0x0B, 0x0C, 0x0D }));
    }

    @Test
    public void testWriteInt_toByteArrayOutputStream_multipleWrites() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ByteArrayUtil.writeInt(baos, 0x01020304);
        ByteArrayUtil.writeInt(baos, 0xAABBCCDD);
        byte[] result = baos.toByteArray();
        assertThat(result, is(new byte[] {
                0x01, 0x02, 0x03, 0x04,
                (byte)0xAA, (byte)0xBB, (byte)0xCC, (byte)0xDD
        }));
    }

    // --------------------------------------------------------------------
    // Additional edge cases for writeInt/readInt with non‑zero offsets
    // --------------------------------------------------------------------
    @Test
    public void testWriteInt_withNonZeroOffsetAndExactFit() {
        byte[] buffer = new byte[6];
        // leave first two bytes untouched, write int at offset 2
        ByteArrayUtil.writeInt(buffer, 2, 0x11223344);
        // Verify that the first two bytes remain zero (default) and the rest match
        assertArrayEquals(new byte[] {0,0,0x11,0x22,0x33,0x44}, buffer);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testWriteInt_offsetCausesOverflow() {
        byte[] buffer = new byte[5];
        // offset 2 + 4 bytes = 6 > length 5 -> overflow
        ByteArrayUtil.writeInt(buffer, 2, 0);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testReadInt_offsetCausesOverflow() {
        byte[] buffer = new byte[5];
        // offset 2 + 4 bytes > length 5
        ByteArrayUtil.readInt(buffer, 2);
    }

    // --------------------------------------------------------------------
    // Verification that hex conversion preserves sign bits correctly
    // --------------------------------------------------------------------
    @Test
    public void testHexStringSignedBytes() {
        byte[] signed = new byte[] { (byte)0x80, (byte)0xFF }; // -128, -1
        String hex = ByteArrayUtil.toHexString(signed);
        assertEquals("80ff", hex);
        assertArrayEquals(signed, ByteArrayUtil.hexStringToByteArray(hex));
    }
}

package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;

/**
 * Comprehensive JUnit‑4 test suite for {@link ByteArrayUtil}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods (toHexString, hexStringToByteArray)</li>
 *   <li>Package‑private utility methods (writeInt, readInt) – accessible because the test resides in the same package.</li>
 *   <li>Typical use cases, edge‑cases (empty inputs, boundary offsets, extreme int values) and error scenarios
 *       (null arguments, odd‑length hex strings, malformed characters, out‑of‑bounds offsets).</li>
 * </ul>
 */
public class ByteArrayUtilTest {

    /* -------------------------------------------------------------
     *  Helper utilities for the test class
     * ------------------------------------------------------------- */

    /** Returns a 4‑byte big‑endian representation of the supplied int. */
    private static byte[] intToBytesBigEndian(int value) {
        return new byte[] {
                (byte) (value >>> 24),
                (byte) (value >>> 16),
                (byte) (value >>> 8),
                (byte) value
        };
    }

    /** Reads a 4‑byte big‑endian int from the supplied array starting at offset. */
    private static int bytesToIntBigEndian(byte[] arr, int offset) {
        return ((arr[offset] & 0xFF) << 24) |
               ((arr[offset + 1] & 0xFF) << 16) |
               ((arr[offset + 2] & 0xFF) << 8) |
               (arr[offset + 3] & 0xFF);
    }

    /* -------------------------------------------------------------
     *  Tests for writeInt(byte[], int, int)
     * ------------------------------------------------------------- */

    @Test
    public void testWriteIntIntoByteArray_Normal() {
        byte[] buffer = new byte[8];               // larger than needed
        int offset = 2;
        int value = 0x11223344;
        ByteArrayUtil.writeInt(buffer, offset, value);
        // Expected bytes at positions 2‑5
        byte[] expected = intToBytesBigEndian(value);
        assertArrayEquals(expected, Arrays.copyOfRange(buffer, offset, offset + 4));
        // Ensure surrounding bytes are untouched (remain zero)
        assertEquals(0, buffer[0]);
        assertEquals(0, buffer[1]);
        assertEquals(0, buffer[6]);
        assertEquals(0, buffer[7]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testWriteIntIntoByteArray_OffsetOutOfBounds() {
        byte[] buffer = new byte[4];
        // offset 2 would need bytes at 2,3,4,5 → index 5 is out of range
        ByteArrayUtil.writeInt(buffer, 2, 0xAABBCCDD);
    }

    @Test(expected = NullPointerException.class)
    public void testWriteIntIntoByteArray_NullArray() {
        ByteArrayUtil.writeInt(null, 0, 123);
    }

    /* -------------------------------------------------------------
     *  Tests for writeInt(ByteArrayOutputStream, int)
     * ------------------------------------------------------------- */

    @Test
    public void testWriteIntIntoByteArrayOutputStream() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int value = 0xDEADBEEF;
        ByteArrayUtil.writeInt(baos, value);
        byte[] expected = intToBytesBigEndian(value);
        assertArrayEquals(expected, baos.toByteArray());
    }

    @Test(expected = NullPointerException.class)
    public void testWriteIntIntoByteArrayOutputStream_NullStream() {
        ByteArrayUtil.writeInt(null, 0);
    }

    /* -------------------------------------------------------------
     *  Tests for readInt(byte[], int)
     * ------------------------------------------------------------- */

    @Test
    public void testReadInt_Normal() {
        int[] testValues = {
                0,                     // all zeroes
                1,
                -1,                    // 0xFFFFFFFF
                Integer.MAX_VALUE,
                Integer.MIN_VALUE,
                0x01020304,
                0xA5A5A5A5
        };
        for (int expected : testValues) {
            byte[] buf = intToBytesBigEndian(expected);
            int actual = ByteArrayUtil.readInt(buf, 0);
            assertEquals("Failed for value: " + Integer.toHexString(expected), expected, actual);
        }
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testReadInt_OffsetOutOfBounds() {
        byte[] buf = new byte[4];
        ByteArrayUtil.readInt(buf, 1); // need bytes 1‑4, index 4 is out of bounds
    }

    @Test(expected = NullPointerException.class)
    public void testReadInt_NullArray() {
        ByteArrayUtil.readInt(null, 0);
    }

    /* -------------------------------------------------------------
     *  Tests for toHexString(byte[])
     * ------------------------------------------------------------- */

    @Test
    public void testToHexString_Typical() {
        byte[] data = { (byte)0x00, (byte)0x0F, (byte)0x10, (byte)0xAB, (byte)0xFF };
        String hex = ByteArrayUtil.toHexString(data);
        assertEquals("000f10abff", hex);
    }

    @Test
    public void testToHexString_EmptyArray() {
        assertEquals("", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test
    public void testToHexString_AllByteValues() {
        byte[] all = new byte[256];
        for (int i = 0; i < 256; i++) {
            all[i] = (byte) i;
        }
        String hex = ByteArrayUtil.toHexString(all);
        // Build expected string programmatically
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 256; i++) {
            String h = Integer.toHexString(i);
            if (h.length() == 1) sb.append('0');
            sb.append(h);
        }
        assertEquals(sb.toString(), hex);
    }

    @Test(expected = NullPointerException.class)
    public void testToHexString_NullArray() {
        ByteArrayUtil.toHexString(null);
    }

    /* -------------------------------------------------------------
     *  Tests for hexStringToByteArray(String)
     * ------------------------------------------------------------- */

    @Test
    public void testHexStringToByteArray_Typical() {
        String hex = "00ff7a1c";
        byte[] expected = { 0x00, (byte)0xFF, 0x7A, 0x1C };
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray(hex));
    }

    @Test
    public void testHexStringToByteArray_EmptyString() {
        assertArrayEquals(new byte[0], ByteArrayUtil.hexStringToByteArray(""));
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testHexStringToByteArray_OddLength() {
        ByteArrayUtil.hexStringToByteArray("ABC"); // length 3 → illegal
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArray_InvalidCharacters() {
        ByteArrayUtil.hexStringToByteArray("GG"); // 'G' not a hex digit
    }

    @Test(expected = NullPointerException.class)
    public void testHexStringToByteArray_NullString() {
        ByteArrayUtil.hexStringToByteArray(null);
    }

    /* -------------------------------------------------------------
     *  Round‑trip tests (hexString ↔ byte array)
     * ------------------------------------------------------------- */

    @Test
    public void testHexStringRoundTrip_RandomData() {
        // Random but deterministic data
        byte[] original = new byte[32];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i * 7 + 13);
        }
        String hex = ByteArrayUtil.toHexString(original);
        byte[] roundTrip = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals("Round‑trip conversion failed", original, roundTrip);
    }
}

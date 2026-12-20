package ch.qos.logback.core.encoder;

// Required imports
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;

public class ByteArrayUtilTest {

    /*--------------------------------------------------------------------
     *  Public method signatures (extracted from ByteArrayUtil)
     *--------------------------------------------------------------------
     * static public String toHexString(byte[] ba)
     * static public byte[] hexStringToByteArray(String s)
     *
     * Package‑private (but accessible from the same package) helpers:
     * static void writeInt(byte[] byteArray, int offset, int i)
     * static void writeInt(ByteArrayOutputStream baos, int i)
     * static int readInt(byte[] byteArray, int offset)
     *--------------------------------------------------------------------*/

    // --------------------------------------------------------------------
    // Basic functionality tests
    // --------------------------------------------------------------------
    @Test
    public void testWriteIntAndReadInt_RoundTrip_OffsetZero() {
        byte[] buf = new byte[4];
        int value = 0x12345678;
        ByteArrayUtil.writeInt(buf, 0, value);
        int read = ByteArrayUtil.readInt(buf, 0);
        assertEquals("Round‑trip value should be identical", value, read);
    }

    @Test
    public void testWriteIntAndReadInt_RoundTrip_NonZeroOffset() {
        byte[] buf = new byte[8]; // extra space before and after
        int value = -0x1A2B3C4D;   // negative value to ensure sign handling
        int offset = 2;
        ByteArrayUtil.writeInt(buf, offset, value);
        int read = ByteArrayUtil.readInt(buf, offset);
        assertEquals("Round‑trip with offset should preserve value", value, read);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testWriteInt_OffsetOutOfBounds() {
        byte[] buf = new byte[4];
        // offset 2 would need bytes at indices 2,3,4,5 -> out of range
        ByteArrayUtil.writeInt(buf, 2, 0xDEADBEEF);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testReadInt_OffsetOutOfBounds() {
        byte[] buf = new byte[4];
        // Same reasoning as above
        ByteArrayUtil.readInt(buf, 2);
    }

    @Test
    public void testWriteIntToByteArrayOutputStream() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int value = 0x0A0B0C0D;
        ByteArrayUtil.writeInt(baos, value);
        byte[] expected = new byte[] {
                (byte)0x0A, (byte)0x0B, (byte)0x0C, (byte)0x0D
        };
        assertArrayEquals("ByteArrayOutputStream should contain big‑endian bytes",
                expected, baos.toByteArray());
    }

    @Test
    public void testToHexString_Basic() {
        byte[] data = new byte[] { (byte)0x00, (byte)0x0F, (byte)0x10, (byte)0xFF };
        String hex = ByteArrayUtil.toHexString(data);
        assertEquals("Hex representation should be zero‑padded", "000f10ff", hex);
    }

    @Test
    public void testToHexString_EmptyArray() {
        assertEquals("Empty array should yield empty string",
                "", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test
    public void testToHexString_NegativeBytes() {
        byte[] data = new byte[] { (byte)-1, (byte)-128 };
        // -1 -> 0xFF, -128 -> 0x80
        assertEquals("Negative byte values must be treated unsigned",
                "ff80", ByteArrayUtil.toHexString(data));
    }

    @Test(expected = NullPointerException.class)
    public void testToHexString_NullArray() {
        ByteArrayUtil.toHexString(null);
    }

    @Test
    public void testHexStringToByteArray_Basic() {
        String hex = "deadbeef";
        byte[] expected = new byte[] {
                (byte)0xDE, (byte)0xAD, (byte)0xBE, (byte)0xEF
        };
        assertArrayEquals("Parsing hex string should produce correct bytes",
                expected, ByteArrayUtil.hexStringToByteArray(hex));
    }

    @Test
    public void testHexStringToByteArray_EmptyString() {
        assertArrayEquals("Empty string should produce empty byte array",
                new byte[0], ByteArrayUtil.hexStringToByteArray(""));
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArray_InvalidHexCharacter() {
        ByteArrayUtil.hexStringToByteArray("zz");
    }

    @Test
    public void testHexStringToByteArray_OddLengthString_IgnoresLastChar() {
        // According to the implementation the last solitary character is ignored
        String odd = "abc"; // length 3 -> 1 byte (first two chars)
        byte[] result = ByteArrayUtil.hexStringToByteArray(odd);
        assertEquals("Result length should be floor(len/2)", 1, result.length);
        assertArrayEquals("Byte should correspond to first two chars",
                new byte[] { (byte)0xAB }, result);
    }

    @Test(expected = NullPointerException.class)
    public void testHexStringToByteArray_NullString() {
        ByteArrayUtil.hexStringToByteArray(null);
    }

    // --------------------------------------------------------------------
    // Combined round‑trip tests to ensure consistency between the two public APIs
    // --------------------------------------------------------------------
    @Test
    public void testHexRoundTrip_RandomData() {
        byte[] original = new byte[16];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i * 13); // deterministic pseudo‑random pattern
        }
        String hex = ByteArrayUtil.toHexString(original);
        byte[] roundTrip = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals("Hex round‑trip should reproduce original array", original, roundTrip);
    }

    // --------------------------------------------------------------------
    // Additional edge‑case: large integer values (including Integer.MIN_VALUE)
    // --------------------------------------------------------------------
    @Test
    public void testWriteIntAndReadInt_LargeValues() {
        int[] values = { Integer.MAX_VALUE, Integer.MIN_VALUE, 0, -1 };
        byte[] buffer = new byte[4 * values.length];
        for (int i = 0; i < values.length; i++) {
            ByteArrayUtil.writeInt(buffer, i * 4, values[i]);
        }
        for (int i = 0; i < values.length; i++) {
            int read = ByteArrayUtil.readInt(buffer, i * 4);
            assertEquals("Value at index " + i + " should match", values[i], read);
        }
    }
}

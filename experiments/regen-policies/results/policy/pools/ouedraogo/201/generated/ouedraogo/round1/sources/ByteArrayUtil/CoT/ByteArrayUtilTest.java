package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link ByteArrayUtil}.
 *
 * The test class lives in the same package as {@code ByteArrayUtil},
 * therefore it can also access the package‑private static methods
 * {@code writeInt(...)} and {@code readInt(...)}.
 */
public class ByteArrayUtilTest {

    // -----------------------------------------------------------------
    // Public method signatures (extracted from the source)
    // -----------------------------------------------------------------
    // public static String toHexString(byte[] ba)
    // public static byte[] hexStringToByteArray(String s)

    // -----------------------------------------------------------------
    // Package‑private methods (accessible because the test is in the same package)
    // -----------------------------------------------------------------
    // static void writeInt(byte[] byteArray, int offset, int i)
    // static void writeInt(ByteArrayOutputStream baos, int i)
    // static int readInt(byte[] byteArray, int offset)

    // ====================== Basic functionality tests ======================

    @Test
    public void testWriteIntToByteArrayAndReadInt() {
        byte[] buffer = new byte[8];               // extra space to test offset handling
        int offset = 2;
        int value = 0x01020304;                    // known pattern

        ByteArrayUtil.writeInt(buffer, offset, value);
        int readBack = ByteArrayUtil.readInt(buffer, offset);
        assertEquals("Read value should match written value", value, readBack);

        // Verify the exact byte pattern (big‑endian)
        assertEquals((byte) 0x01, buffer[offset]);
        assertEquals((byte) 0x02, buffer[offset + 1]);
        assertEquals((byte) 0x03, buffer[offset + 2]);
        assertEquals((byte) 0x04, buffer[offset + 3]);
    }

    @Test
    public void testWriteIntToByteArrayOutputStream() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int value = 0xA1B2C3D4;

        ByteArrayUtil.writeInt(baos, value);
        byte[] bytes = baos.toByteArray();

        assertEquals("ByteArrayOutputStream should contain exactly 4 bytes", 4, bytes.length);
        assertArrayEquals(new byte[]{
                (byte) 0xA1, (byte) 0xB2, (byte) 0xC3, (byte) 0xD4
        }, bytes);
    }

    @Test
    public void testReadIntFromByteArray() {
        byte[] data = new byte[]{(byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF};
        int result = ByteArrayUtil.readInt(data, 0);
        assertEquals(0xDEADBEEF, result);
    }

    @Test
    public void testToHexStringBasic() {
        byte[] input = new byte[]{(byte) 0x00, (byte) 0x0F, (byte) 0x10, (byte) 0xFF};
        String hex = ByteArrayUtil.toHexString(input);
        assertEquals("000f10ff", hex);
    }

    @Test
    public void testHexStringToByteArrayBasic() {
        String hex = "deadbeef";
        byte[] expected = new byte[]{(byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF};
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testHexStringRoundTrip() {
        byte[] original = new byte[]{(byte) 0x01, (byte) 0x23, (byte) 0x45, (byte) 0x67, (byte) 0x89};
        String hex = ByteArrayUtil.toHexString(original);
        byte[] roundTrip = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(original, roundTrip);
    }

    // ====================== Edge‑case & exception tests ======================

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testWriteIntOffsetOutOfBounds() {
        byte[] buffer = new byte[3]; // not enough space for 4 bytes
        ByteArrayUtil.writeInt(buffer, 0, 0x12345678);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testReadIntOffsetOutOfBounds() {
        byte[] buffer = new byte[2];
        ByteArrayUtil.readInt(buffer, 0);
    }

    @Test
    public void testWriteIntWithNegativeValue() {
        byte[] buffer = new byte[4];
        int value = -1; // 0xFFFFFFFF
        ByteArrayUtil.writeInt(buffer, 0, value);
        assertArrayEquals(new byte[]{
                (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF
        }, buffer);
        int readBack = ByteArrayUtil.readInt(buffer, 0);
        assertEquals(value, readBack);
    }

    @Test
    public void testToHexStringEmptyArray() {
        assertEquals("", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test
    public void testHexStringToByteArrayEmptyString() {
        byte[] result = ByteArrayUtil.hexStringToByteArray("");
        assertArrayEquals(new byte[0], result);
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArrayInvalidCharacters() {
        ByteArrayUtil.hexStringToByteArray("zz");
    }

    @Test
    public void testHexStringToByteArrayOddLength() {
        // Implementation truncates the last character because length/2 is integer division.
        String odd = "abc"; // length 3 -> array length 1
        byte[] result = ByteArrayUtil.hexStringToByteArray(odd);
        assertEquals(1, result.length);
        assertArrayEquals(new byte[]{(byte) 0xAB}, result);
    }

    @Test(expected = NullPointerException.class)
    public void testHexStringToByteArrayNullInput() {
        ByteArrayUtil.hexStringToByteArray(null);
    }

    @Test(expected = NullPointerException.class)
    public void testToHexStringNullInput() {
        ByteArrayUtil.toHexString(null);
    }
}

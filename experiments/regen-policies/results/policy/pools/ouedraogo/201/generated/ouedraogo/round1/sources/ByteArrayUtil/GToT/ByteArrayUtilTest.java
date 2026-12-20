package ch.qos.logback.core.encoder;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public class ByteArrayUtilTest {

    /* -------------------------------------------------------------
     *  Public methods: toHexString(byte[]) and hexStringToByteArray(String)
     * ------------------------------------------------------------- */

    @Test
    public void testToHexStringTypical() {
        byte[] input = new byte[] { (byte) 0x0A, (byte) 0x1F, (byte) 0xFF };
        String hex = ByteArrayUtil.toHexString(input);
        // Expected lower‑case hex with leading zeros where needed
        assertEquals("0a1fff", hex);
    }

    @Test
    public void testToHexStringLeadingZero() {
        byte[] input = new byte[] { (byte) 0x05 };
        String hex = ByteArrayUtil.toHexString(input);
        assertEquals("05", hex);
    }

    @Test
    public void testToHexStringEmptyArray() {
        byte[] input = new byte[0];
        String hex = ByteArrayUtil.toHexString(input);
        assertEquals("", hex);
    }

    @Test(expected = NullPointerException.class)
    public void testToHexStringNullArray() {
        ByteArrayUtil.toHexString(null);
    }

    @Test
    public void testHexStringToByteArrayTypical() {
        String hex = "0a1FFF";
        byte[] expected = new byte[] { (byte) 0x0A, (byte) 0x1F, (byte) 0xFF };
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testHexStringToByteArrayEmptyString() {
        String hex = "";
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(new byte[0], actual);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testHexStringToByteArrayOddLength() {
        // Length 3 -> len/2 = 1, substring(2,4) will exceed the string length
        ByteArrayUtil.hexStringToByteArray("ABC");
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArrayInvalidHex() {
        ByteArrayUtil.hexStringToByteArray("GG");
    }

    /* -------------------------------------------------------------
     *  Package‑private helper methods: writeInt, readInt
     * ------------------------------------------------------------- */

    @Test
    public void testWriteIntAndReadIntRoundTrip() {
        byte[] buffer = new byte[8]; // extra space to test offset handling
        int offset = 2;
        int value = 0x12345678;

        ByteArrayUtil.writeInt(buffer, offset, value);
        int readBack = ByteArrayUtil.readInt(buffer, offset);
        assertEquals(value, readBack);
    }

    @Test
    public void testWriteIntToByteArrayOutputStream() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int value = 0x0A0B0C0D;
        ByteArrayUtil.writeInt(baos, value);
        byte[] bytes = baos.toByteArray();
        assertEquals(4, bytes.length);
        // Verify big‑endian order
        assertEquals((byte) 0x0A, bytes[0]);
        assertEquals((byte) 0x0B, bytes[1]);
        assertEquals((byte) 0x0C, bytes[2]);
        assertEquals((byte) 0x0D, bytes[3]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testWriteIntOffsetOutOfBounds() {
        byte[] buffer = new byte[3]; // not enough space for 4‑byte int
        ByteArrayUtil.writeInt(buffer, 0, 0x11223344);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testReadIntOffsetOutOfBounds() {
        byte[] buffer = new byte[3]; // not enough bytes to read an int
        ByteArrayUtil.readInt(buffer, 0);
    }

    @Test(expected = NullPointerException.class)
    public void testWriteIntNullArray() {
        ByteArrayUtil.writeInt(null, 0, 123);
    }

    @Test(expected = NullPointerException.class)
    public void testReadIntNullArray() {
        ByteArrayUtil.readInt(null, 0);
    }

    /* -------------------------------------------------------------
     *  Combined round‑trip tests for hex conversion and int encoding
     * ------------------------------------------------------------- */

    @Test
    public void testHexStringRoundTrip() {
        byte[] original = new byte[] { (byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF };
        String hex = ByteArrayUtil.toHexString(original);
        byte[] recovered = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(original, recovered);
    }

    @Test
    public void testIntToHexRoundTrip() {
        int original = 0xCAFEBABE;
        byte[] buf = new byte[4];
        ByteArrayUtil.writeInt(buf, 0, original);
        String hex = ByteArrayUtil.toHexString(buf);
        byte[] parsed = ByteArrayUtil.hexStringToByteArray(hex);
        int readBack = ByteArrayUtil.readInt(parsed, 0);
        assertEquals(original, readBack);
    }
}

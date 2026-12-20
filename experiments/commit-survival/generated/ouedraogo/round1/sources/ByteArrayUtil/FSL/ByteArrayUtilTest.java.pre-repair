package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public class ByteArrayUtilTest {

    @Test
    public void testWriteIntAndReadInt_Simple() {
        byte[] buffer = new byte[4];
        int value = 0x01020304; // 16909060
        ByteArrayUtil.writeInt(buffer, 0, value);
        assertEquals(0x01, buffer[0] & 0xFF);
        assertEquals(0x02, buffer[1] & 0xFF);
        assertEquals(0x03, buffer[2] & 0xFF);
        assertEquals(0x04, buffer[3] & 0xFF);

        int readBack = ByteArrayUtil.readInt(buffer, 0);
        assertEquals(value, readBack);
    }

    @Test
    public void testWriteIntWithOffset() {
        byte[] buffer = new byte[8];
        // Fill with a known pattern
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) 0xFF;
        }
        int value = 0x0A0B0C0D;
        int offset = 2;
        ByteArrayUtil.writeInt(buffer, offset, value);

        // bytes before offset must stay untouched
        assertEquals((byte) 0xFF, buffer[0]);
        assertEquals((byte) 0xFF, buffer[1]);

        // bytes written
        assertEquals(0x0A, buffer[2] & 0xFF);
        assertEquals(0x0B, buffer[3] & 0xFF);
        assertEquals(0x0C, buffer[4] & 0xFF);
        assertEquals(0x0D, buffer[5] & 0xFF);

        // bytes after written region must stay untouched
        assertEquals((byte) 0xFF, buffer[6]);
        assertEquals((byte) 0xFF, buffer[7]);

        // read back from same offset
        int readBack = ByteArrayUtil.readInt(buffer, offset);
        assertEquals(value, readBack);
    }

    @Test
    public void testWriteIntByteArrayOutputStream() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int value = 0x11223344;
        ByteArrayUtil.writeInt(baos, value);
        byte[] actual = baos.toByteArray();

        assertEquals(4, actual.length);
        assertEquals(0x11, actual[0] & 0xFF);
        assertEquals(0x22, actual[1] & 0xFF);
        assertEquals(0x33, actual[2] & 0xFF);
        assertEquals(0x44, actual[3] & 0xFF);
    }

    @Test
    public void testReadInt_NegativeOne() {
        byte[] buffer = new byte[4];
        int value = -1; // 0xFFFFFFFF
        ByteArrayUtil.writeInt(buffer, 0, value);
        int readBack = ByteArrayUtil.readInt(buffer, 0);
        assertEquals(value, readBack);
    }

    @Test
    public void testToHexString_EmptyArray() {
        byte[] empty = new byte[0];
        String hex = ByteArrayUtil.toHexString(empty);
        assertEquals("", hex);
    }

    @Test
    public void testToHexString_SingleByte() {
        byte[] data = new byte[] { 0x0A };
        assertEquals("0a", ByteArrayUtil.toHexString(data));

        byte[] data2 = new byte[] { (byte) 0xFF };
        assertEquals("ff", ByteArrayUtil.toHexString(data2));
    }

    @Test
    public void testToHexString_MultipleBytes() {
        byte[] data = new byte[] { (byte)0x00, (byte)0x01, (byte)0x0F, (byte)0x10, (byte)0xAB, (byte)0xCD };
        assertEquals("00010f10abcd", ByteArrayUtil.toHexString(data));
    }

    @Test
    public void testHexStringToByteArray_ValidLowerCase() {
        String hex = "0aff";
        byte[] expected = new byte[] { 0x0A, (byte)0xFF };
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray(hex));
    }

    @Test
    public void testHexStringToByteArray_ValidUpperCase() {
        String hex = "0AFF";
        byte[] expected = new byte[] { 0x0A, (byte)0xFF };
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray(hex));
    }

    @Test
    public void testHexStringToByteArray_RoundTrip() {
        byte[] original = new byte[] { (byte)0x00, (byte)0x7F, (byte)0x80, (byte)0xFF, (byte)0x12, (byte)0x34 };
        String hex = ByteArrayUtil.toHexString(original);
        byte[] roundTrip = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(original, roundTrip);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testHexStringToByteArray_OddLength() {
        // Length 3 -> odd, should trigger substring out‑of‑bounds
        ByteArrayUtil.hexStringToByteArray("abc");
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArray_InvalidCharacters() {
        // 'g' is not a valid hex digit
        ByteArrayUtil.hexStringToByteArray("0g");
    }

    @Test(expected = NullPointerException.class)
    public void testHexStringToByteArray_NullInput() {
        ByteArrayUtil.hexStringToByteArray(null);
    }

    @Test(expected = NullPointerException.class)
    public void testToHexString_NullInput() {
        ByteArrayUtil.toHexString(null);
    }

    @Test
    public void testWriteAndReadInt_BoundaryOffsets() {
        byte[] buffer = new byte[12]; // enough space for three ints
        int first = 0x12345678;
        int second = 0x9ABCDEF0;
        int third = 0x0;

        // write at offsets 0, 4, 8
        ByteArrayUtil.writeInt(buffer, 0, first);
        ByteArrayUtil.writeInt(buffer, 4, second);
        ByteArrayUtil.writeInt(buffer, 8, third);

        // read back
        assertEquals(first, ByteArrayUtil.readInt(buffer, 0));
        assertEquals(second, ByteArrayUtil.readInt(buffer, 4));
        assertEquals(third, ByteArrayUtil.readInt(buffer, 8));
    }
}

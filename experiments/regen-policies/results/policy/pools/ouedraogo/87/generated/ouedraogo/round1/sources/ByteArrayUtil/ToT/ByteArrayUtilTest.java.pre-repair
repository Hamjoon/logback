package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;

public class ByteArrayUtilTest {

    // -----------------------------------------------------------------
    // writeInt(byte[], int, int)  &  readInt(byte[], int) round‑trip tests
    // -----------------------------------------------------------------
    @Test
    public void testWriteAndReadInt_RoundTripVariousValues() {
        int[] testValues = {
                0,
                1,
                -1,
                Integer.MAX_VALUE,
                Integer.MIN_VALUE,
                0x01020304,
                0xA5A5A5A5
        };
        for (int value : testValues) {
            byte[] buffer = new byte[8]; // extra space to test offset handling
            int offset = 2; // non‑zero offset to ensure correct indexing
            ByteArrayUtil.writeInt(buffer, offset, value);
            int readBack = ByteArrayUtil.readInt(buffer, offset);
            assertEquals("Round‑trip failed for value: " + value, value, readBack);
        }
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testWriteInt_OffsetOutOfBounds() {
        byte[] buffer = new byte[3]; // too small for 4‑byte write
        ByteArrayUtil.writeInt(buffer, 0, 12345);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testReadInt_OffsetOutOfBounds() {
        byte[] buffer = new byte[3]; // too small for 4‑byte read
        ByteArrayUtil.readInt(buffer, 0);
    }

    // -----------------------------------------------------------------
    // writeInt(ByteArrayOutputStream, int)  &  readInt from its byte array
    // -----------------------------------------------------------------
    @Test
    public void testWriteIntToByteArrayOutputStream() {
        int[] values = {0, 255, -256, 0x7F7F7F7F, Integer.MIN_VALUE, Integer.MAX_VALUE};
        for (int v : values) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ByteArrayUtil.writeInt(baos, v);
            byte[] bytes = baos.toByteArray();
            assertEquals("ByteArrayOutputStream should contain exactly 4 bytes", 4, bytes.length);
            int readBack = ByteArrayUtil.readInt(bytes, 0);
            assertEquals("Value written to ByteArrayOutputStream does not match read value", v, readBack);
        }
    }

    // -----------------------------------------------------------------
    // toHexString(byte[]) basic and edge cases
    // -----------------------------------------------------------------
    @Test
    public void testToHexString_EmptyArray() {
        assertEquals("Hex string of empty array should be empty", "", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test
    public void testToHexString_SingleByteValues() {
        assertEquals("00", ByteArrayUtil.toHexString(new byte[]{0x00}));
        assertEquals("0a", ByteArrayUtil.toHexString(new byte[]{0x0A}));
        assertEquals("ff", ByteArrayUtil.toHexString(new byte[]{(byte) 0xFF}));
    }

    @Test
    public void testToHexString_MultipleBytes() {
        byte[] data = {(byte) 0x01, (byte) 0xAB, (byte) 0x00, (byte) 0xFF};
        assertEquals("01ab00ff", ByteArrayUtil.toHexString(data));
    }

    // -----------------------------------------------------------------
    // hexStringToByteArray(String) basic, round‑trip and error cases
    // -----------------------------------------------------------------
    @Test
    public void testHexStringToByteArray_ValidEvenLength() {
        String hex = "01ab00ff";
        byte[] expected = {(byte) 0x01, (byte) 0xAB, (byte) 0x00, (byte) 0xFF};
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray(hex));
    }

    @Test
    public void testHexStringToByteArray_RoundTrip() {
        byte[] original = {(byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF, (byte) 0x00};
        String hex = ByteArrayUtil.toHexString(original);
        byte[] roundTrip = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals("Round‑trip via toHexString/hexStringToByteArray failed", original, roundTrip);
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArray_InvalidHexCharacter() {
        ByteArrayUtil.hexStringToByteArray("zz"); // 'z' is not a valid hex digit
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testHexStringToByteArray_OddLengthString() {
        // The implementation assumes an even length; odd length will cause substring overflow
        ByteArrayUtil.hexStringToByteArray("abc");
    }

    // -----------------------------------------------------------------
    // Additional sanity check: large offset handling for writeInt/readInt
    // -----------------------------------------------------------------
    @Test
    public void testWriteReadInt_WithLargeOffset() {
        byte[] buffer = new byte[100];
        int offset = 96; // last possible offset that still fits 4 bytes
        int value = 0x12345678;
        ByteArrayUtil.writeInt(buffer, offset, value);
        int read = ByteArrayUtil.readInt(buffer, offset);
        assertEquals(value, read);
    }
}

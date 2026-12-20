package ch.qos.logback.core.encoder;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteArrayUtilTest {

    // ----------------------------------------------------------------------
    // 1. List of public methods (extracted from ByteArrayUtil)
    // ----------------------------------------------------------------------
    // public static String toHexString(byte[] ba)
    // public static byte[] hexStringToByteArray(String s)

    // ----------------------------------------------------------------------
    // 2. Basic test cases for each method
    // ----------------------------------------------------------------------

    @Test
    public void testWriteIntAndReadInt_SimpleRoundTrip() {
        byte[] buffer = new byte[8]; // give some spare space
        int offset = 2;
        int original = 0x12345678;
        ByteArrayUtil.writeInt(buffer, offset, original);
        int readBack = ByteArrayUtil.readInt(buffer, offset);
        assertEquals("Round‑trip via writeInt/readInt must preserve value", original, readBack);
    }

    @Test
    public void testWriteIntAtZeroOffset() {
        byte[] buffer = new byte[4];
        int value = 0x0A0B0C0D;
        ByteArrayUtil.writeInt(buffer, 0, value);
        // Expected big‑endian byte order
        assertArrayEquals(new byte[] {
                (byte)0x0A, (byte)0x0B, (byte)0x0C, (byte)0x0D
        }, buffer);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testWriteIntWithInvalidOffset() {
        byte[] buffer = new byte[4];
        // offset 2 would need 4 bytes (indices 2‑5) → out of bounds
        ByteArrayUtil.writeInt(buffer, 2, 0x11223344);
    }

    @Test
    public void testWriteIntToByteArrayOutputStream() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int value = 0xDEADBEEF;
        ByteArrayUtil.writeInt(baos, value);
        byte[] result = baos.toByteArray();
        assertEquals("ByteArrayOutputStream must contain exactly 4 bytes", 4, result.length);
        assertArrayEquals(new byte[] {
                (byte)0xDE, (byte)0xAD, (byte)0xBE, (byte)0xEF
        }, result);
    }

    @Test
    public void testReadIntSimple() {
        byte[] data = new byte[] { (byte)0x7F, (byte)0x00, (byte)0x00, (byte)0x01 };
        int value = ByteArrayUtil.readInt(data, 0);
        assertEquals("Interpret bytes as big‑endian int", 0x7F000001, value);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testReadIntWithInvalidOffset() {
        byte[] data = new byte[4];
        // offset 1 would need bytes 1‑4 → out of bounds
        ByteArrayUtil.readInt(data, 1);
    }

    @Test
    public void testToHexStringEmptyArray() {
        assertEquals("Empty byte array should yield empty string", "", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test
    public void testToHexStringTypicalValues() {
        byte[] data = new byte[] { (byte)0x00, (byte)0x0F, (byte)0x10, (byte)0xAB, (byte)0xCD };
        String hex = ByteArrayUtil.toHexString(data);
        assertEquals("Hex representation must be zero‑padded", "000f10abcd", hex);
    }

    @Test(expected = NullPointerException.class)
    public void testToHexStringNullInput() {
        ByteArrayUtil.toHexString(null);
    }

    @Test
    public void testHexStringToByteArrayEmptyString() {
        byte[] result = ByteArrayUtil.hexStringToByteArray("");
        assertEquals("Empty string should produce empty array", 0, result.length);
    }

    @Test
    public void testHexStringToByteArrayTypical() {
        String hex = "00ff7aC3";
        byte[] expected = new byte[] { 0x00, (byte)0xFF, 0x7A, (byte)0xC3 };
        assertArrayEquals("Conversion from hex string to byte array", expected,
                ByteArrayUtil.hexStringToByteArray(hex));
    }

    @Test(expected = NumberFormatException.class)
    public void testHexStringToByteArrayInvalidCharacters() {
        ByteArrayUtil.hexStringToByteArray("GG");
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testHexStringToByteArrayOddLength() {
        // Length 3 → len/2 == 1, loop runs once, but substring(2,4) exceeds length
        ByteArrayUtil.hexStringToByteArray("ABC");
    }

    // ----------------------------------------------------------------------
    // 3. Edge‑case specific tests (identified above)
    // ----------------------------------------------------------------------
    // The tests marked with expected exceptions cover the edge cases:
    //   - negative/too‑large offsets for read/write int
    //   - null input for toHexString
    //   - empty and odd‑length strings for hexStringToByteArray
    //   - non‑hex characters causing NumberFormatException
    //   - verification of big‑endian ordering and zero‑padding in hex output
    // ----------------------------------------------------------------------
}

package ch.qos.logback.core.encoder;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ByteArrayUtilTest {

    /* -------------------------------------------------------------
     *  Tests for writeInt(byte[], int, int) and readInt(byte[], int)
     * ------------------------------------------------------------- */

    @Test
    public void writeIntAndReadInt_ShouldRoundTripTypicalValues() {
        byte[] buffer = new byte[8]; // enough space for two ints
        int[] values = {0, 1, -1, Integer.MAX_VALUE, Integer.MIN_VALUE, 0x12345678};

        int offset = 0;
        for (int v : values) {
            ByteArrayUtil.writeInt(buffer, offset, v);
            int readBack = ByteArrayUtil.readInt(buffer, offset);
            assertEquals("Round‑trip failed for value: " + v, v, readBack);
            offset += 4;
        }
    }

    @Test
    public void writeInt_WithNonZeroOffset_ShouldWriteAtCorrectPosition() {
        byte[] buffer = new byte[10];
        // fill with a sentinel value
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) 0xAA;
        }

        int value = 0x0F0E0D0C;
        int offset = 3;
        ByteArrayUtil.writeInt(buffer, offset, value);

        // bytes before offset must stay unchanged
        for (int i = 0; i < offset; i++) {
            assertEquals((byte) 0xAA, buffer[i]);
        }

        // verify the four bytes written are the big‑endian representation
        assertEquals((byte) 0x0F, buffer[3]);
        assertEquals((byte) 0x0E, buffer[4]);
        assertEquals((byte) 0x0D, buffer[5]);
        assertEquals((byte) 0x0C, buffer[6]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void writeInt_WithInsufficientSpace_ShouldThrowException() {
        byte[] buffer = new byte[4];
        // offset 2 leaves only two bytes available, but writeInt needs four
        ByteArrayUtil.writeInt(buffer, 2, 0x11223344);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void readInt_WithInsufficientSpace_ShouldThrowException() {
        byte[] buffer = new byte[3]; // less than 4 bytes
        ByteArrayUtil.readInt(buffer, 0);
    }

    /* -------------------------------------------------------------
     *  Tests for writeInt(ByteArrayOutputStream, int)
     * ------------------------------------------------------------- */

    @Test
    public void writeIntToByteArrayOutputStream_ShouldProduceBigEndianBytes() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int value = 0xA1B2C3D4;
        ByteArrayUtil.writeInt(baos, value);
        byte[] result = baos.toByteArray();

        assertEquals(4, result.length);
        assertThat(result, is(new byte[] {(byte)0xA1, (byte)0xB2, (byte)0xC3, (byte)0xD4}));
    }

    @Test
    public void writeMultipleIntsToByteArrayOutputStream_ShouldAppendInOrder() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int[] values = {0x01020304, 0xAABBCCDD};

        for (int v : values) {
            ByteArrayUtil.writeInt(baos, v);
        }

        byte[] result = baos.toByteArray();
        assertEquals(8, result.length);
        byte[] expected = {
                0x01, 0x02, 0x03, 0x04,
                (byte)0xAA, (byte)0xBB, (byte)0xCC, (byte)0xDD
        };
        assertArrayEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Tests for toHexString(byte[])
     * ------------------------------------------------------------- */

    @Test
    public void toHexString_ShouldConvertBytesToLowerCaseHexWithLeadingZeros() {
        byte[] data = {(byte)0x00, (byte)0x0F, (byte)0x10, (byte)0xFF};
        String hex = ByteArrayUtil.toHexString(data);
        assertEquals("000f10ff", hex);
    }

    @Test
    public void toHexString_EmptyArray_ShouldReturnEmptyString() {
        assertEquals("", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test
    public void toHexString_NegativeBytes_ShouldTreatAsUnsigned() {
        byte[] data = {(byte)-1, (byte)-128}; // 0xFF, 0x80
        String hex = ByteArrayUtil.toHexString(data);
        assertEquals("ff80", hex);
    }

    /* -------------------------------------------------------------
     *  Tests for hexStringToByteArray(String)
     * ------------------------------------------------------------- */

    @Test
    public void hexStringToByteArray_ShouldParseEvenLengthHexCorrectly() {
        String hex = "deadbeef00";
        byte[] expected = {(byte)0xDE, (byte)0xAD, (byte)0xBE, (byte)0xEF, (byte)0x00};
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray(hex));
    }

    @Test
    public void hexStringToByteArray_EmptyString_ShouldReturnEmptyArray() {
        assertArrayEquals(new byte[0], ByteArrayUtil.hexStringToByteArray(""));
    }

    @Test
    public void hexStringToByteArray_OddLengthString_ShouldIgnoreLastChar() {
        // According to the implementation, len/2 truncates the last half‑byte.
        String oddHex = "ABC"; // length 3 -> len/2 == 1, parses "AB"
        byte[] expected = {(byte)0xAB};
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray(oddHex));
    }

    @Test(expected = NumberFormatException.class)
    public void hexStringToByteArray_InvalidCharacters_ShouldThrowNumberFormatException() {
        ByteArrayUtil.hexStringToByteArray("GG");
    }

    /* -------------------------------------------------------------
     *  Integration style test: round‑trip between toHexString and hexStringToByteArray
     * ------------------------------------------------------------- */

    @Test
    public void hexStringRoundTrip_ShouldYieldOriginalByteArray() {
        byte[] original = {
                (byte)0x00, (byte)0x7F, (byte)0x80, (byte)0xFF,
                (byte)0x12, (byte)0x34, (byte)0x56, (byte)0x78
        };
        String hex = ByteArrayUtil.toHexString(original);
        byte[] roundTrip = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(original, roundTrip);
    }
}

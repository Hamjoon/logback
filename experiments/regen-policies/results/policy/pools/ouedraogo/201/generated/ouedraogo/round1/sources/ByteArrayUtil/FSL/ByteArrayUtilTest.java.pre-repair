package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public class ByteArrayUtilTest {

    // Helper to create an int array of expected bytes for a given int (big‑endian)
    private static byte[] intToBigEndianBytes(int value) {
        return new byte[] {
                (byte) (value >>> 24),
                (byte) (value >>> 16),
                (byte) (value >>> 8),
                (byte) value
        };
    }

    @Test
    public void writeIntToByteArray_writesCorrectBigEndianBytes() {
        int[] testValues = {
                0,
                1,
                -1,
                Integer.MAX_VALUE,
                Integer.MIN_VALUE,
                0x01020304,
                0xA0B0C0D0
        };
        for (int v : testValues) {
            byte[] buffer = new byte[4];
            ByteArrayUtil.writeInt(buffer, 0, v);
            assertArrayEquals("Failed for value: " + v, intToBigEndianBytes(v), buffer);
        }
    }

    @Test
    public void writeIntToByteArray_respectsOffset() {
        byte[] buffer = new byte[8]; // larger than needed
        // fill with sentinel value
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) 0x7F;
        }
        int value = 0x11223344;
        ByteArrayUtil.writeInt(buffer, 2, value);
        // bytes 0‑1 should stay untouched
        assertEquals((byte) 0x7F, buffer[0]);
        assertEquals((byte) 0x7F, buffer[1]);
        // bytes 2‑5 should contain the int
        byte[] expected = intToBigEndianBytes(value);
        for (int i = 0; i < 4; i++) {
            assertEquals("Byte at offset " + (2 + i) + " mismatch", expected[i], buffer[2 + i]);
        }
        // bytes 6‑7 should stay untouched
        assertEquals((byte) 0x7F, buffer[6]);
        assertEquals((byte) 0x7F, buffer[7]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void writeIntToByteArray_throwsWhenArrayTooSmall() {
        byte[] buffer = new byte[3]; // not enough space for 4 bytes
        ByteArrayUtil.writeInt(buffer, 0, 123);
    }

    @Test
    public void writeIntToByteArrayOutputStream_producesSameBytesAsArrayVersion() {
        int[] testValues = {0, 0x7F7F7F7F, -12345678, Integer.MIN_VALUE, Integer.MAX_VALUE};
        for (int v : testValues) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ByteArrayUtil.writeInt(baos, v);
            byte[] fromBaos = baos.toByteArray();
            assertArrayEquals("ByteArrayOutputStream result differs for " + v,
                    intToBigEndianBytes(v), fromBaos);
        }
    }

    @Test
    public void readIntFromByteArray_returnsOriginalValue() {
        int[] testValues = {0, 1, -1, 0x01020304, 0xA0B0C0D0, Integer.MAX_VALUE, Integer.MIN_VALUE};
        for (int v : testValues) {
            byte[] buffer = new byte[8];
            // write at offset 2 to also test offset handling
            ByteArrayUtil.writeInt(buffer, 2, v);
            int read = ByteArrayUtil.readInt(buffer, 2);
            assertEquals("Read value differs for " + v, v, read);
        }
    }

    @Test
    public void toHexString_producesLowerCaseTwoDigitHexForEachByte() {
        byte[] data = {(byte) 0x00, (byte) 0x0F, (byte) 0x10, (byte) 0x7A, (byte) 0xFF, (byte) 0x80};
        String hex = ByteArrayUtil.toHexString(data);
        assertEquals("000f107aff80", hex);
    }

    @Test
    public void toHexString_handlesEmptyArray() {
        assertEquals("", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test
    public void hexStringToByteArray_convertsValidHexCorrectly() {
        String hex = "00 0f 10 7a ff 80".replace(" ", "");
        byte[] expected = {(byte) 0x00, (byte) 0x0F, (byte) 0x10, (byte) 0x7A, (byte) 0xFF, (byte) 0x80};
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void hexStringToByteArray_isCaseInsensitive() {
        String lower = "deadbeef";
        String upper = "DEADBEEF";
        assertArrayEquals(ByteArrayUtil.hexStringToByteArray(lower),
                ByteArrayUtil.hexStringToByteArray(upper));
    }

    @Test
    public void hexStringToByteArray_emptyStringReturnsEmptyArray() {
        assertArrayEquals(new byte[0], ByteArrayUtil.hexStringToByteArray(""));
    }

    @Test
    public void roundTrip_toHexString_thenHexStringToByteArray_preservesData() {
        byte[] original = new byte[256];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) i;
        }
        String hex = ByteArrayUtil.toHexString(original);
        byte[] recovered = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals("Round‑trip conversion failed", original, recovered);
    }

    @Test(expected = NumberFormatException.class)
    public void hexStringToByteArray_invalidCharactersThrowException() {
        ByteArrayUtil.hexStringToByteArray("zz");
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void hexStringToByteArray_oddLengthStringThrowsException() {
        // The implementation assumes even length; an odd length will cause substring to exceed bounds.
        ByteArrayUtil.hexStringToByteArray("abc");
    }
}

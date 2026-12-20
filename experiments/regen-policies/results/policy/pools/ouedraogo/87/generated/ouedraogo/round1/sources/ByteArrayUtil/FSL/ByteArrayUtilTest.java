package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

public class ByteArrayUtilTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for writeInt(byte[], int, int) and readInt(byte[], int)         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testWriteAndReadInt_BigEndian_PositiveValues() {
        byte[] buffer = new byte[8]; // extra space to check offset handling
        // fill with sentinel values
        Arrays.fill(buffer, (byte) 0x7F);

        // write at offset 0
        ByteArrayUtil.writeInt(buffer, 0, 0x01020304);
        // write at offset 4
        ByteArrayUtil.writeInt(buffer, 4, 0xA0B0C0D0);

        // verify raw bytes (big‑endian)
        byte[] expected = new byte[] {
                0x01, 0x02, 0x03, 0x04,
                (byte)0xA0, (byte)0xB0, (byte)0xC0, (byte)0xD0
        };
        assertArrayEquals("bytes written must match big‑endian order", expected, buffer);

        // read back the values
        int v1 = ByteArrayUtil.readInt(buffer, 0);
        int v2 = ByteArrayUtil.readInt(buffer, 4);
        assertEquals(0x01020304, v1);
        assertEquals(0xA0B0C0D0, v2);
    }

    @Test
    public void testWriteAndReadInt_NegativeAndZero() {
        byte[] buf = new byte[4];
        ByteArrayUtil.writeInt(buf, 0, 0);                // zero
        assertEquals(0, ByteArrayUtil.readInt(buf, 0));

        ByteArrayUtil.writeInt(buf, 0, -1);               // all bits set
        assertEquals(-1, ByteArrayUtil.readInt(buf, 0));

        ByteArrayUtil.writeInt(buf, 0, Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, ByteArrayUtil.readInt(buf, 0));

        ByteArrayUtil.writeInt(buf, 0, Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, ByteArrayUtil.readInt(buf, 0));
    }

    @Test
    public void testWriteInt_ByteArrayOutputStream_MatchesArrayVersion() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int value = 0xDEADBEEF;
        ByteArrayUtil.writeInt(baos, value);
        byte[] fromBaos = baos.toByteArray();

        byte[] expected = new byte[4];
        ByteArrayUtil.writeInt(expected, 0, value);

        assertArrayEquals("ByteArrayOutputStream output must equal array version", expected, fromBaos);
    }

    @Test
    public void testWriteInt_Array_OffsetDoesNotAffectOtherBytes() {
        byte[] buf = new byte[6];
        // initialise with a known pattern
        Arrays.fill(buf, (byte) 0x55);
        // write at offset 1
        ByteArrayUtil.writeInt(buf, 1, 0x11223344);
        // expected: first byte unchanged, then 0x11 0x22 0x33 0x44, last byte unchanged
        byte[] expected = new byte[] {
                0x55,
                0x11, 0x22, 0x33, 0x44,
                0x55
        };
        assertArrayEquals(expected, buf);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toHexString(byte[])                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToHexString_EmptyArray() {
        assertEquals("", ByteArrayUtil.toHexString(new byte[0]));
    }

    @Test
    public void testToHexString_SingleByte_LeadingZero() {
        byte[] data = new byte[] { 0x0A };
        assertEquals("0a", ByteArrayUtil.toHexString(data));
    }

    @Test
    public void testToHexString_MultipleBytes_MixedValues() {
        byte[] data = new byte[] {
                (byte)0x00, (byte)0xFF, (byte)0x7A, (byte)0x05, (byte)0xB3
        };
        // Expected string: "00ff7a05b3"
        assertEquals("00ff7a05b3", ByteArrayUtil.toHexString(data));
    }

    @Test
    public void testToHexString_AllPossibleByteValues() {
        byte[] all = new byte[256];
        for (int i = 0; i < 256; i++) {
            all[i] = (byte) i;
        }
        String hex = ByteArrayUtil.toHexString(all);
        // length must be 512 characters (2 per byte)
        assertThat(hex.length(), is(512));
        // first and last two characters check the boundaries
        assertThat(hex.substring(0, 2), is("00"));
        assertThat(hex.substring(510), is("ff"));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for hexStringToByteArray(String)                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHexStringToByteArray_EmptyString() {
        byte[] result = ByteArrayUtil.hexStringToByteArray("");
        assertArrayEquals(new byte[0], result);
    }

    @Test
    public void testHexStringToByteArray_ValidLowerCase() {
        String hex = "00ff7a05b3";
        byte[] expected = new byte[] {
                0x00, (byte)0xFF, 0x7A, 0x05, (byte)0xB3
        };
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray(hex));
    }

    @Test
    public void testHexStringToByteArray_ValidUpperCaseAndMixed() {
        String hex = "AaBbCcDdEeFf";
        byte[] expected = new byte[] {
                (byte)0xAA, (byte)0xBB, (byte)0xCC, (byte)0xDD, (byte)0xEE, (byte)0xFF
        };
        assertArrayEquals(expected, ByteArrayUtil.hexStringToByteArray(hex));
    }

    @Test
    public void testHexStringToByteArray_RoundTrip_WithToHexString() {
        byte[] original = new byte[] { (byte)0x01, (byte)0x23, (byte)0x45, (byte)0x67, (byte)0x89, (byte)0xAB, (byte)0xCD, (byte)0xEF };
        String hex = ByteArrayUtil.toHexString(original);
        byte[] roundTrip = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals("Round‑trip conversion must preserve data", original, roundTrip);
    }

    @Test
    public void testHexStringToByteArray_OddLengthThrowsException() {
        String odd = "ABC"; // length 3, not divisible by 2
        try {
            ByteArrayUtil.hexStringToByteArray(odd);
            fail("Expected StringIndexOutOfBoundsException for odd‑length input");
        } catch (StringIndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testHexStringToByteArray_InvalidHexDigits() {
        String bad = "zz";
        try {
            ByteArrayUtil.hexStringToByteArray(bad);
            fail("Expected NumberFormatException for non‑hex characters");
        } catch (NumberFormatException e) {
            // expected
        }
    }
}

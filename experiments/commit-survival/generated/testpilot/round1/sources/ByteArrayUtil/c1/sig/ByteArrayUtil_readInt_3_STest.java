package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ByteArrayUtil#readInt(byte[], int)}.
 */
public class ByteArrayUtil_readInt_3_STest {

    @Test
    public void testReadInt() {
        // Simple positive value
        byte[] data1 = new byte[] {0x00, 0x00, 0x00, 0x01};
        assertEquals(1, ByteArrayUtil.readInt(data1, 0));

        // Maximum positive int (0x7fffffff)
        byte[] data2 = new byte[] {0x7F, (byte)0xFF, (byte)0xFF, (byte)0xFF};
        assertEquals(Integer.MAX_VALUE, ByteArrayUtil.readInt(data2, 0));

        // Minimum (most negative) int (0x80000000)
        byte[] data3 = new byte[] {(byte)0x80, 0x00, 0x00, 0x00};
        assertEquals(Integer.MIN_VALUE, ByteArrayUtil.readInt(data3, 0));

        // All bits set => -1
        byte[] data4 = new byte[] {(byte)0xFF, (byte)0xFF, (byte)0xFF, (byte)0xFF};
        assertEquals(-1, ByteArrayUtil.readInt(data4, 0));

        // Verify that offset is honoured
        byte[] mixed = new byte[] {
                0x11, 0x22,               // filler bytes
                0x00, 0x00, 0x01, 0x00,   // the int 256 at offset 2
                0x33, 0x44                // trailing filler
        };
        assertEquals(256, ByteArrayUtil.readInt(mixed, 2));

        // Use Hamcrest matcher for a negative value read from a non‑zero offset
        byte[] mixedNeg = new byte[] {
                0x55, 0x66,               // filler
                (byte)0xFF, (byte)0xFF, (byte)0xFF, (byte)0x80, // -128 at offset 2
                0x77
        };
        int result = ByteArrayUtil.readInt(mixedNeg, 2);
        assertThat(result, Matchers.equalTo(-128));
    }
}

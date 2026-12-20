package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;

public class ByteArrayUtil_writeInt_2_SBTest {

    @Test
    public void testWriteInt() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Write a series of ints covering typical, zero, negative and boundary values
        ByteArrayUtil.writeInt(baos, 0x01020304);               // normal positive
        ByteArrayUtil.writeInt(baos, -1);                       // all bits set
        ByteArrayUtil.writeInt(baos, Integer.MAX_VALUE);       // 0x7fffffff
        ByteArrayUtil.writeInt(baos, Integer.MIN_VALUE);       // 0x80000000

        byte[] actual = baos.toByteArray();

        // Expected byte sequence (big‑endian order, 4 bytes per int)
        byte[] expected = new byte[] {
                // 0x01020304
                (byte)0x01, (byte)0x02, (byte)0x03, (byte)0x04,
                // -1 -> 0xffffffff
                (byte)0xFF, (byte)0xFF, (byte)0xFF, (byte)0xFF,
                // Integer.MAX_VALUE -> 0x7fffffff
                (byte)0x7F, (byte)0xFF, (byte)0xFF, (byte)0xFF,
                // Integer.MIN_VALUE -> 0x80000000
                (byte)0x80, (byte)0x00, (byte)0x00, (byte)0x00
        };

        assertArrayEquals("ByteArrayUtil.writeInt should write ints in big‑endian order", expected, actual);
    }
}

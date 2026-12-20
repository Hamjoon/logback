package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_toHexString_4_STest {

    @Test
    public void testToHexString() {
        // Typical byte array
        byte[] data = new byte[] {0x00, 0x01, 0x02, 0x0A, 0x0F, (byte) 0xFF};
        String hex = ByteArrayUtil.toHexString(data);
        assertEquals("0001020affff", hex);

        // Empty array should yield an empty string
        assertEquals("", ByteArrayUtil.toHexString(new byte[0]));

        // Null argument should throw NullPointerException
        try {
            ByteArrayUtil.toHexString(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}

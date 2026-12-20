package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_toHexString_4_STest {

    @Test
    public void testToHexString() {
        // Normal case: mixed values including boundary bytes
        byte[] data = new byte[] {0x00, 0x01, 0x2F, (byte) 0xFF};
        String hex = ByteArrayUtil.toHexString(data);
        assertEquals("00012FFF", hex);

        // Edge case: empty array should yield an empty string
        assertEquals("", ByteArrayUtil.toHexString(new byte[0]));
    }
}

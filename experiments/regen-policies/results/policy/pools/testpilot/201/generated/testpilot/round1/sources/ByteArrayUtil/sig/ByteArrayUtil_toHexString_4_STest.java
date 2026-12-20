package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_toHexString_4_STest {

    @Test
    public void testToHexString() {
        // Test a typical non‑empty byte array
        byte[] data = new byte[] { 0x00, 0x01, 0x02, 0x0A, 0x0F, (byte) 0xFF };
        String expected = "0001020a0fff";
        String actual = ByteArrayUtil.toHexString(data);
        assertEquals("Hex string conversion failed for a normal byte array", expected, actual);

        // Test an empty byte array – should yield an empty string
        byte[] empty = new byte[0];
        assertEquals("Hex string conversion should return empty string for empty array",
                     "", ByteArrayUtil.toHexString(empty));
    }
}

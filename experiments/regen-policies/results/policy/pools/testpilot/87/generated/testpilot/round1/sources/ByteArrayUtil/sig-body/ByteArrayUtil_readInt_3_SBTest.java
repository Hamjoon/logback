package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_readInt_3_SBTest {

    @Test
    public void testReadInt() {
        // Simple positive value
        byte[] data1 = new byte[] {0x00, 0x00, 0x00, 0x01};
        int result1 = ByteArrayUtil.readInt(data1, 0);
        assertEquals("Reading 0x00000001 should yield 1", 1, result1);

        // All bits set (should be -1 as signed int)
        byte[] data2 = new byte[] {(byte)0xFF, (byte)0xFF, (byte)0xFF, (byte)0xFF};
        int result2 = ByteArrayUtil.readInt(data2, 0);
        assertEquals("Reading 0xFFFFFFFF should yield -1", -1, result2);

        // Offset handling – read from middle of a larger array
        byte[] data3 = new byte[] {
            0x00, 0x01, // padding bytes
            0x02, 0x03, 0x04, 0x05, // the 4‑byte int we want to read
            0x06, 0x07  // trailing bytes
        };
        int result3 = ByteArrayUtil.readInt(data3, 2);
        // Expected value: 0x02030405 = 33_752_069
        int expected3 = (0x02 << 24) | (0```java
package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_readInt_3_SBTest {

    @Test
    public void testReadInt() {
        // Simple positive value
        byte[] data1 = new byte[] {0x00, 0x00, 0x00, 0x01};
        int result1 = ByteArrayUtil.readInt(data1, 0);
        assertEquals("Reading 0x00000001 should yield 1", 1, result1);

        // All bits set (should be -1 as signed int)
        byte[] data2 = new byte[] {(byte)0xFF, (byte)0xFF, (byte)0xFF, (byte)0xFF};
        int result2 = ByteArrayUtil.readInt(data2, 0);
        assertEquals("Reading 0xFFFFFFFF should yield -1", -1, result2);

        // Offset handling – read from middle of a larger array
        byte[] data3 = new byte[] {
            0x00, 0x01, // padding bytes
            0x02, 0x03, 0x04, 0x05, // the 4‑byte int we want to read
            0x06, 0x07  // trailing bytes
        };
        int result3 = ByteArrayUtil.readInt(data3, 2);
        // Expected value: 0x02030405 = 33_752_069
        int expected3 = (0x02 << 24) | (0x03 << 16) | (0x04 << 8) | 0x05;
        assertEquals("Reading with offset 2 should yield 0x02030405", expected3, result3);
    }
}

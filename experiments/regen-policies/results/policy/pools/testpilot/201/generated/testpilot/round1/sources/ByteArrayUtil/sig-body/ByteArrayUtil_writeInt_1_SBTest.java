package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayUtil_writeInt_1_SBTest {

    @Test
    public void testWriteInt() {
        // ------------------------------------------------------------
        // Scenario 1: normal positive int with non‑zero offset
        // ------------------------------------------------------------
        byte[] buffer = new byte[8];
        // fill with a recognizable pattern
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) 0x7A; // 'z'
        }

        int value1 = 0x01020304; // expected bytes: 01 02 03 04
        ByteArrayUtil.writeInt(buffer, 2, value1);

        byte[] expected1 = new byte[] {
                (byte) 0x7A, (byte) 0x7A,
                (byte) 0x01, (byte) 0x02, (byte) 0x03, (byte) 0x04,
                (byte) 0x7A, (byte) 0x7A
        };
        assertArrayEquals("Bytes after writing 0x01020304 at offset 2", expected1, buffer);

        // ------------------------------------------------------------
        // Scenario 2: negative value (-1) at offset 0, ensure sign‑extension works
        // ------------------------------------------------------------
        ByteArrayUtil.writeInt(buffer, 0, -1); // -1 => 0xFF 0xFF 0xFF 0xFF

        byte[] expected2 = new byte[] {
                (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                (byte) 0x03, (byte) 0x04,
                (byte) 0x7A, (byte) 0x7A
        };
        assertArrayEquals("Bytes after writing -1 at offset 0", expected2, buffer);

        // ------------------------------------------------------------
        // Scenario 3: Integer.MIN_VALUE at offset 0 in a fresh 4‑byte array
        // ------------------------------------------------------------
        byte[] smallBuffer = new byte[4];
        ByteArrayUtil.writeInt(smallBuffer, 0, Integer.MIN_VALUE); // 0x80000000

        byte[] expected3 = new byte[] {
                (byte) 0x80, (byte) 0x00, (byte) 0x00, (byte) 0x00
        };
        assertArrayEquals("Bytes after writing Integer.MIN_VALUE", expected3, smallBuffer);

        // ------------------------------------------------------------
        // Scenario 4: Integer.MAX_VALUE at offset 0 in a fresh 4‑byte array
        // ------------------------------------------------------------
        ByteArrayUtil.writeInt(smallBuffer, 0, Integer.MAX_VALUE); // 0x7FFFFFFF

        byte[] expected4 = new byte[] {
                (byte) 0x7F, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF
        };
        assertArrayEquals("Bytes after writing Integer.MAX_VALUE", expected4, smallBuffer);
    }
}

package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public class ByteArrayUtil_writeInt_2_STest {

    @Test
    public void testWriteInt() {
        // Test a typical positive value
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ByteArrayUtil.writeInt(baos, 0x01020304);
        assertArrayEquals(new byte[]{0x01, 0x02, 0x03, 0x04}, baos.toByteArray());

        // Test zero
        baos.reset();
        ByteArrayUtil.writeInt(baos, 0);
        assertArrayEquals(new byte[]{0x00, 0x00, 0x00, 0x00}, baos.toByteArray());

        // Test a negative value (two's complement)
        baos.reset();
        ByteArrayUtil.writeInt(baos, -1);
        assertArrayEquals(new byte[]{(byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF}, baos.toByteArray());
    }
}

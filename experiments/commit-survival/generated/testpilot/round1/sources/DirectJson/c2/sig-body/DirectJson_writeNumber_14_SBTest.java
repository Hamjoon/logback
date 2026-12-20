package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJson_writeNumber_14_SBTest {

    @Test
    public void testWriteNumber() throws Exception {
        // create instance
        DirectJson dj = new DirectJson();

        // access private fields
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

        Field kvSepField = DirectJson.class.getDeclaredField("KV_SEP");
        kvSepField.setAccessible(true);
        byte kvSep = kvSepField.getByte(dj);

        // ---- test with zero ----
        buffer.clear(); // reset position/limit
        dj.writeNumber(0L);

        // verify position (1 digit + KV_SEP)
        assertEquals(2, buffer.position());

        // read written bytes
        ByteBuffer dupZero = buffer.duplicate();
        dupZero.flip();
        byte[] bytesZero = new byte[dupZero.remaining()];
        dupZero.get(bytesZero);
        String resultZero = new String(bytesZero, StandardCharsets.US_ASCII);
        assertEquals("0" + (char) kvSep, resultZero);

        // ---- test with a positive number ----
        buffer.clear();
        long testValue = 12345L;
        dj.writeNumber(testValue);

        // expected length: number of digits + KV_SEP
        int expectedLen = Long.toString(testValue).length() + 1;
        assertEquals(expectedLen, buffer.position());

        ByteBuffer dupPos = buffer.duplicate();
        dupPos.flip();
        byte[] bytesPos = new byte[dupPos.remaining()];
        dupPos.get(bytesPos);
        String resultPos = new String(bytesPos, StandardCharsets.US_ASCII);
        assertEquals(Long.toString(testValue) + (char) kvSep, resultPos);
    }
}

package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJson_writeNumber_15_SBTest {

    @Test
    public void testWriteNumber() throws Exception {
        // create instance (uses default buffer size)
        DirectJson dj = new DirectJson();

        // ---------- test a normal fractional number ----------
        double value1 = 123.45;
        dj.writeNumber(value1);

        // obtain the internal buffer via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

        // obtain the KV separator byte (static field)
        Field kvSepField = DirectJson.class.getDeclaredField("KV_SEP");
        kvSepField.setAccessible(true);
        byte kvSep = (byte) kvSepField.get(null);

        // copy the written bytes
        int pos = buffer.position();
        byte[] written = new byte[pos];
        for (int i = 0; i < pos; i++) {
            written[i] = buffer.get(i);
        }

        // locate the separator (it should be the last byte)
        int sepIndex = -1;
        for (int i = written.length - 1; i >= 0; i--) {
            if (written[i] == kvSep) {
                sepIndex = i;
                break;
            }
        }
        assertTrue("KV separator not found", sepIndex >= 0);

        // the number string is everything before the separator
        String numberStr1 = new String(written, 0, sepIndex, StandardCharsets.UTF_8);
        assertEquals("123.45", numberStr1);

        // ---------- test a whole‑number double ----------
        // reset the DirectJson instance to start from a clean buffer
        Field positionField = DirectJson.class.getDeclaredField("buffer");
        positionField.setAccessible(true);
        // clear the buffer (rewind to position 0)
        ((ByteBuffer) positionField.get(dj)).clear();

        double value2 = 42.0;
        dj.writeNumber(value2);

        // re‑read the buffer contents
        buffer = (ByteBuffer) bufferField.get(dj);
        pos = buffer.position();
        written = new byte[pos];
        for (int i = 0; i < pos; i++) {
            written[i] = buffer.get(i);
        }

        // locate separator again
        sepIndex = -1;
        for (int i = written.length - 1; i >= 0; i--) {
            if (written[i] == kvSep) {
                sepIndex = i;
                break;
            }
        }
        assertTrue("KV separator not found for whole number", sepIndex >= 0);

        String numberStr2 = new String(written, 0, sepIndex, StandardCharsets.UTF_8);
        // According to the implementation a whole number ends with a dot
        assertEquals("42.", numberStr2);
    }
}

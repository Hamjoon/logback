package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Tests for {@link DirectJson#writeBoolean(boolean)}.
 */
public class DirectJson_writeBoolean_20_SBTest {

    @Test
    public void testWriteBoolean() throws Exception {
        // create an instance (DirectJson has a public no‑arg constructor)
        DirectJson directJson = new DirectJson();

        // obtain the private ByteBuffer used by DirectJson
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // obtain the byte constants used by writeBoolean
        Field trueField = DirectJson.class.getDeclaredField("TRUE");
        trueField.setAccessible(true);
        byte TRUE = trueField.getByte(null);

        Field falseField = DirectJson.class.getDeclaredField("FALSE");
        falseField.setAccessible(true);
        byte FALSE = falseField.getByte(null);

        Field kvSepField = DirectJson.class.getDeclaredField("KV_SEP");
        kvSepField.setAccessible(true);
        byte KV_SEP = kvSepField.getByte(null);

        // ---- test true ----
        buffer.clear();                     // reset buffer position/limit
        directJson.writeBoolean(true);      // invoke method under test
        buffer.flip();                      // prepare for reading
        byte[] actualTrue = new byte[buffer.remaining()];
        buffer.get(actualTrue);
        assertArrayEquals(new byte[]{TRUE, KV_SEP}, actualTrue);

        // ---- test false ----
        buffer.clear();
        directJson.writeBoolean(false);
        buffer.flip();
        byte[] actualFalse = new byte[buffer.remaining()];
        buffer.get(actualFalse);
        assertArrayEquals(new byte[]{FALSE, KV_SEP}, actualFalse);
    }
}

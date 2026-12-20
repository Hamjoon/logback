package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.Arrays;

public class DirectJson_writeBoolean_20_SBTest {

    @Test
    public void testWriteBoolean() throws Exception {
        // Create a DirectJson instance (uses the no‑arg constructor)
        DirectJson dj = new DirectJson();

        // Access the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

        // Access the private static byte[] constants TRUE, FALSE and the byte KV_SEP
        Field trueField = DirectJson.class.getDeclaredField("TRUE");
        Field falseField = DirectJson.class.getDeclaredField("FALSE");
        Field kvSepField = DirectJson.class.getDeclaredField("KV_SEP");
        trueField.setAccessible(true);
        falseField.setAccessible(true);
        kvSepField.setAccessible(true);

        // TRUE and FALSE are byte[] (e.g. "true".getBytes()), KV_SEP is a single byte
        byte[] TRUE = (byte[]) trueField.get(null);
        byte[] FALSE = (byte[]) falseField.get(null);
        byte KV_SEP = kvSepField.getByte(null);

        // ---- Test writeBoolean(true) ----
        buffer.clear(); // reset buffer before the first write
        dj.writeBoolean(true);
        buffer.flip(); // prepare for reading
        byte[] resultTrue = new byte[buffer.remaining()];
        buffer.get(resultTrue);
        byte[] expectedTrue = concat(TRUE, new byte[] { KV_SEP });
        assertArrayEquals("writeBoolean(true) should write TRUE followed by KV_SEP",
                expectedTrue, resultTrue);

        // ---- Test writeBoolean(false) ----
        buffer.clear(); // reset buffer before the second write
        dj.writeBoolean(false);
        buffer.flip(); // prepare for reading
        byte[] resultFalse = new byte[buffer.remaining()];
        buffer.get(resultFalse);
        byte[] expectedFalse = concat(FALSE, new byte[] { KV_SEP });
        assertArrayEquals("writeBoolean(false) should write FALSE followed by KV_SEP",
                expectedFalse, resultFalse);
    }

    /**
     * Helper that concatenates two byte arrays.
     */
    private static byte[] concat(byte[] first, byte[] second) {
        byte[] result = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }
}

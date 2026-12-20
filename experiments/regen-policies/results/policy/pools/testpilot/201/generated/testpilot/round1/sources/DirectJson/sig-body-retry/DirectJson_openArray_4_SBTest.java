package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;

public class DirectJson_openArray_4_SBTest {

    @Test
    public void testOpenArray() throws Exception {
        // Create a real DirectJson instance
        DirectJson json = new DirectJson();

        // Replace its internal buffer with a real ByteBuffer of sufficient size
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer realBuffer = ByteBuffer.allocate(256);
        bufferField.set(json, realBuffer);

        // Retrieve the value of the private static final OPEN_ARR constant
        Field openArrField = DirectJson.class.getDeclaredField("OPEN_ARR");
        openArrField.setAccessible(true);
        byte openArrByte = (Byte) openArrField.get(null);

        // Call the method under test
        String testKey = "myKey";
        json.openArray(testKey);

        // After the call, inspect the buffer content
        // The buffer was written to, so flip it to read from the beginning
        realBuffer.flip();
        byte[] written = new byte[realBuffer.remaining()];
        realBuffer.get(written);

        // The last byte written should be the OPEN_ARR byte ('[')
        assertEquals("The last byte should be the OPEN_ARR marker", openArrByte, written[written.length - 1]);

        // Additionally, ensure that the key string appears in the buffer (simple sanity check)
        String bufferAsString = new String(written, "UTF-8");
        assertTrue("Buffer should contain the key string", bufferAsString.contains(testKey));
    }
}

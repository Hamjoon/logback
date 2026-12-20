package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJson_writeNull_21_SBTest {

    @Test
    public void testWriteNull() throws Exception {
        // Arrange: create a fresh DirectJson instance
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test
        directJson.writeNull();

        // Assert: inspect the internal buffer to verify the expected output "null,"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(directJson);

        String result;
        if (bufferObj instanceof ByteBuffer) {
            ByteBuffer byteBuffer = (ByteBuffer) bufferObj;
            // duplicate to avoid altering the original position
            ByteBuffer dup = byteBuffer.duplicate();
            dup.flip(); // prepare for reading
            byte[] bytes = new byte[dup.remaining()];
            dup.get(bytes);
            result = new String(bytes, StandardCharsets.UTF_8);
        } else if (bufferObj instanceof ByteArrayOutputStream) {
            ByteArrayOutputStream baos = (ByteArrayOutputStream) bufferObj;
            result = baos.toString(StandardCharsets.UTF_8.name());
        } else {
            fail("Unsupported buffer type: " + bufferObj.getClass());
            return; // unreachable, but required for compilation
        }

        // The DirectJson implementation appends a comma after null, not a colon.
        assertEquals("null,", result);
    }
}

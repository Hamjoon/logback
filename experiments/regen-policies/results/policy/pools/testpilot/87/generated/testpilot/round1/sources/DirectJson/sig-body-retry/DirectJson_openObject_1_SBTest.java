package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DirectJson_openObject_1_SBTest {

    @Test
    public void testOpenObject() throws Exception {
        // Arrange: create a fresh DirectJson instance
        DirectJson json = new DirectJson();

        // Act: invoke the method under test
        json.openObject();

        // Assert: the internal buffer must contain exactly the opening brace character
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(json);

        String content;
        if (bufferObj instanceof StringBuilder) {
            content = ((StringBuilder) bufferObj).toString();
        } else if (bufferObj instanceof CharBuffer) {
            CharBuffer cb = ((CharBuffer) bufferObj).duplicate();
            cb.flip();
            content = cb.toString();
        } else if (bufferObj instanceof ByteBuffer) {
            // DirectByteBuffer is a subclass of ByteBuffer
            ByteBuffer bb = ((ByteBuffer) bufferObj).duplicate();
            bb.flip(); // prepare for reading
            byte[] bytes = new byte[bb.remaining()];
            bb.get(bytes);
            content = new String(bytes, StandardCharsets.UTF_8);
        } else {
            fail("Unexpected buffer type: " + bufferObj.getClass());
            return; // unreachable, but keeps the compiler happy
        }

        assertEquals("{", content);
    }
}

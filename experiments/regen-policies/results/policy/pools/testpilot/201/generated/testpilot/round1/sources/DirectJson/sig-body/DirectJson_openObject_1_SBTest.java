package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;

/**
 * Tests for {@link DirectJson#openObject()}.
 */
public class DirectJson_openObject_1_SBTest {

    @Test
    public void testOpenObject() throws Exception {
        // Arrange: create a DirectJson instance.
        DirectJson directJson = new DirectJson();

        // Act: invoke the method under test.
        directJson.openObject();

        // Assert: the internal buffer must contain the opening object character '{'.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object buffer = bufferField.get(directJson);

        char firstChar;
        if (buffer instanceof CharBuffer) {
            CharBuffer cb = (CharBuffer) buffer;
            // Prepare the buffer for reading.
            cb.flip();
            firstChar = cb.get();
        } else if (buffer instanceof ByteBuffer) {
            ByteBuffer bb = (ByteBuffer) buffer;
            bb.flip();
            firstChar = (char) bb.get();
        } else if (buffer instanceof StringBuilder) {
            StringBuilder sb = (StringBuilder) buffer;
            firstChar = sb.charAt(0);
        } else {
            fail("Unsupported buffer type: " + buffer.getClass());
            return; // unreachable, but required for compilation
        }

        assertEquals("The first character written by openObject() should be '{'", '{', firstChar);
    }
}

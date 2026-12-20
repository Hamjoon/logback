package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.lang.reflect.Field;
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
        } else if (bufferObj instanceof java.nio.CharBuffer) {
            java.nio.CharBuffer cb = (java.nio.CharBuffer) bufferObj;
            // Ensure the buffer is ready for reading
            cb.flip();
            content = cb.toString();
        } else {
            fail("Unexpected buffer type: " + bufferObj.getClass());
            return; // unreachable, but keeps the compiler happy
        }

        assertEquals("{", content);
    }
}

package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_closeObject_5_SBTest {

    @Test
    public void testCloseObject() throws Exception {
        // Create an instance of DirectJson (uses the default constructor)
        DirectJson directJson = new DirectJson();

        // Access the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);

        // -------------------------------------------------
        // Scenario 1: the character before the current position is a comma ','
        // -------------------------------------------------
        ByteBuffer bufferWithComma = ByteBuffer.allocate(10);
        bufferWithComma.put((byte) ','); // position becomes 1, last byte is ','
        bufferField.set(directJson, bufferWithComma);

        // Invoke the method under test
        directJson.closeObject();

        // The comma should be replaced by the closing object character '}'
        assertEquals((byte) '}', bufferWithComma.get(0));
        // Position should remain unchanged (still 1) because the branch
        // replaces the byte at target without advancing the buffer.
        assertEquals(1, bufferWithComma.position());

        // -------------------------------------------------
        // Scenario 2: the character before the current position is NOT a comma
        // -------------------------------------------------
        ByteBuffer bufferWithoutComma = ByteBuffer.allocate(10);
        bufferWithoutComma.put((byte) 'x'); // position becomes 1, last byte is 'x'
        bufferField.set(directJson, bufferWithoutComma);

        // Invoke the method under test again
        directJson.closeObject();

        // The original byte should stay unchanged
        assertEquals((byte) 'x', bufferWithoutComma.get(0));
        // The closing object character '}' should be written at the current position (index 1)
        assertEquals((byte) '}', bufferWithoutComma.get(1));
        // Position should have advanced by one because buffer.put(CLOSE_OBJ) writes at the
        // current position and increments it.
        assertEquals(2, bufferWithoutComma.position());
    }
}

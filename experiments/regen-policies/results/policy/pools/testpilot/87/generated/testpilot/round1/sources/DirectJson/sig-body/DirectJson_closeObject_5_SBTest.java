package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_closeObject_5_SBTest {

    @Test
    public void testCloseObject() throws Exception {
        // Obtain the private static CLOSE_OBJ byte (expected to be '}')
        Field closeObjField = DirectJson.class.getDeclaredField("CLOSE_OBJ");
        closeObjField.setAccessible(true);
        byte closeObj = (Byte) closeObjField.get(null);

        // ==== Scenario 1: buffer ends with a comma, should replace the comma with CLOSE_OBJ ====
        DirectJson djComma = new DirectJson();

        // Prepare a buffer containing: {a:1,
        ByteBuffer bufComma = ByteBuffer.allocate(10);
        bufComma.put((byte) '{');
        bufComma.put((byte) 'a');
        bufComma.put((byte) ':');
        bufComma.put((byte) '1');
        bufComma.put((byte) ','); // last char is a comma
        // Position is after the comma (index 5)
        bufComma.flip(); // set limit = position, position = 0
        bufComma.position(5); // move position to end for writing

        // Inject the buffer into DirectJson instance
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(djComma, bufComma);

        // Call closeObject()
        djComma.closeObject();

        // Verify that the comma was replaced by CLOSE_OBJ and position unchanged
        assertEquals("Position should remain unchanged when comma is replaced",
                5, bufComma.position());
        assertEquals("Comma should be replaced by CLOSE_OBJ",
                closeObj, bufComma.get(4));

        // ==== Scenario 2: buffer does NOT end with a comma, should append CLOSE_OBJ ====
        DirectJson djNoComma = new DirectJson();

        // Prepare a buffer containing: {a:1
        ByteBuffer bufNoComma = ByteBuffer.allocate(10);
        bufNoComma.put((byte) '{');
        bufNoComma.put((byte) 'a');
        bufNoComma.put((byte) ':');
        bufNoComma.put((byte) '1');
        // Position is after '1' (index 4)
        bufNoComma.flip();
        bufNoComma.position(4);

        // Inject the buffer into DirectJson instance
        bufferField.set(djNoComma, bufNoComma);

        // Call closeObject()
        djNoComma.closeObject();

        // Verify that CLOSE_OBJ was appended and position advanced by one
        assertEquals("Position should advance by one when appending CLOSE_OBJ",
                5, bufNoComma.position());
        assertEquals("CLOSE_OBJ should be appended at the previous position",
                closeObj, bufNoComma.get(4));
    }
}

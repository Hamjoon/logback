package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Tests for {@link DirectJson#closeObject()}.
 */
public class DirectJson_closeObject_5_SBTest {

    @Test
    public void testCloseObject() throws Exception {
        // Create a DirectJson instance (uses the default constructor)
        DirectJson dj = new DirectJson();

        // Access the private fields we need via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Field closeObjField = DirectJson.class.getDeclaredField("CLOSE_OBJ");
        closeObjField.setAccessible(true);
        byte closeObj = closeObjField.getByte(null); // static final byte

        // -------------------------------------------------
        // Scenario 1: the character before the current position is a comma ','
        // -------------------------------------------------
        ByteBuffer bufComma = ByteBuffer.allocate(10);
        bufComma.put((byte) 'a');   // index 0
        bufComma.put((byte) ',');   // index 1, position now 2
        bufferField.set(dj, bufComma);

        // invoke the method under test
        dj.closeObject();

        // The comma should have been replaced by the CLOSE_OBJ character
        assertEquals("Comma should be replaced by CLOSE_OBJ", closeObj, bufComma.get(1));
        // Position should stay unchanged because put(target, byte) does not move the cursor
        assertEquals("Position should remain unchanged after replacement", 2, bufComma.position());

        // -------------------------------------------------
        // Scenario 2: the character before the current position is NOT a comma
        // -------------------------------------------------
        ByteBuffer bufNoComma = ByteBuffer.allocate(10);
        bufNoComma.put((byte) 'b'); // index 0, position now 1
        bufferField.set(dj, bufNoComma);

        // invoke the method under test again
        dj.closeObject();

        // The CLOSE_OBJ character should have been appended at the current position (index 1)
        assertEquals("CLOSE_OBJ should be appended", closeObj, bufNoComma.get(1));
        // Position should have advanced by one because put(byte) increments the cursor
        assertEquals("Position should advance after appending", 2, bufNoComma.position());
    }
}

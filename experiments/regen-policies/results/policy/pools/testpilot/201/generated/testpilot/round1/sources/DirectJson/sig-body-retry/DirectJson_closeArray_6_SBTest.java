package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Tests for {@link DirectJson#closeArray()}.
 */
public class DirectJson_closeArray_6_SBTest {

    @Test
    public void testCloseArray() throws Exception {
        // --------------------------------------------------------------------
        // Helper to create a DirectJson instance with a controllable ByteBuffer
        // --------------------------------------------------------------------
        // DirectJson does not have a public constructor that takes an int, so we
        // use the no‑arg constructor (which exists) and inject our own buffer.
        Constructor<DirectJson> ctor = DirectJson.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Field closeArrField = DirectJson.class.getDeclaredField("CLOSE_ARR");
        closeArrField.setAccessible(true);
        byte CLOSE_ARR = (byte) closeArrField.get(null); // usually ']'

        // -------------------------------------------------
        // Scenario 1: previous character is a comma (',')
        // -------------------------------------------------
        DirectJson djComma = ctor.newInstance();
        ByteBuffer bufComma = ByteBuffer.allocate(64);
        bufferField.set(djComma, bufComma);

        // Build: [1,
        bufComma.put((byte) '[');
        bufComma.put((byte) '1');
        bufComma.put((byte) ','); // position = 3, last char is ','
        assertEquals(3, bufComma.position());

        // Invoke closeArray()
        djComma.closeArray();

        // The comma should be replaced by the closing bracket, position unchanged
        assertEquals(3, bufComma.position());
        assertEquals(CLOSE_ARR, bufComma.get(2));

        // -------------------------------------------------
        // Scenario 2: previous character is NOT a comma
        // -------------------------------------------------
        DirectJson djNoComma = ctor.newInstance();
        ByteBuffer bufNoComma = ByteBuffer.allocate(64);
        bufferField.set(djNoComma, bufNoComma);

        // Build: [2
        bufNoComma.put((byte) '[');
        bufNoComma.put((byte) '2'); // position = 2, last char is '2'
        assertEquals(2, bufNoComma.position());

        // Invoke closeArray()
        djNoComma.closeArray();

        // The closing bracket should be appended, position advanced by one
        assertEquals(3, bufNoComma.position());
        assertEquals(CLOSE_ARR, bufNoComma.get(2));
    }
}

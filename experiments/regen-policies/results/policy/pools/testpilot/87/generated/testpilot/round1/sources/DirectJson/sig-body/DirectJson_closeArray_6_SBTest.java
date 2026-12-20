package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_closeArray_6_SBTest {

    @Test
    public void testCloseArray() throws Exception {
        // Create DirectJson instance
        DirectJson dj = new DirectJson();

        // Access the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

        // -------------------------------------------------
        // Scenario 1: previous character is a comma ','
        // -------------------------------------------------
        buffer.clear();                     // reset position to 0
        buffer.put((byte) ',');             // write a comma at index 0
        // buffer position is now 1
        dj.closeArray();                    // should replace the comma with ']'

        // Verify that the comma was replaced and position unchanged
        assertEquals((byte) ']', buffer.get(0));
        assertEquals(1, buffer.position());

        // -------------------------------------------------
        // Scenario 2: previous character is NOT a comma
        // -------------------------------------------------
        buffer.clear();                     // reset buffer again
        buffer.put((byte) 'a');             // write a non‑comma character
        // buffer position is now 1
        dj.closeArray();                    // should append ']' after the 'a'

        // Verify that the original character remains and ']' is appended
        assertEquals((byte) 'a', buffer.get(0));
        assertEquals((byte) ']', buffer.get(1));
        assertEquals(2, buffer.position());
    }
}

package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#closeObject()}.
 * The method should replace a trailing comma with a closing brace,
 * otherwise it should append a closing brace.
 */
public class DirectJson_closeObject_5_SBTest {

    @Test
    public void testCloseObject() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a DirectJson instance with a writable ByteBuffer.
        // DirectJson has a private field named "buffer". We obtain it via
        // reflection so we can pre‑populate the buffer and later inspect it.
        // -----------------------------------------------------------------
        DirectJson dj = new DirectJson(); // use the no‑arg constructor
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

        // Ensure the buffer is large enough for the test data
        if (buffer.capacity() < 64) {
            ByteBuffer larger = ByteBuffer.allocate(64);
            bufferField.set(dj, larger);
            buffer = larger;
        }

        // -----------------------------------------------------------------
        // Scenario 1: buffer ends with a comma – the comma must be replaced
        // with a closing brace without moving the position.
        // -----------------------------------------------------------------
        buffer.clear();
        buffer.put((byte) 'a');   // some content
        buffer.put((byte) ',');   // trailing comma
        int positionBeforeComma = buffer.position(); // should be 2

        dj.closeObject(); // should replace ',' with '}'

        // Verify the buffer content
        assertEquals("a", new String(new byte[]{buffer.get(0)}));
        assertEquals('}', buffer.get(1));
        // Position must stay unchanged because we only replaced a byte
        assertEquals(positionBeforeComma, buffer.position());

        // -----------------------------------------------------------------
        // Scenario 2: buffer does NOT end with a comma – a closing brace must
        // be appended, advancing the position by one.
        // -----------------------------------------------------------------
        buffer.clear();
        buffer.put((byte) 'b');   // some content, no comma
        int positionBeforeNoComma = buffer.position(); // should be 1

        dj.closeObject(); // should append '}'

        // Verify the buffer content
        assertEquals("b", new String(new byte[]{buffer.get(0)}));
        assertEquals('}', buffer.get(1));
        // Position must have increased by one
        assertEquals(positionBeforeNoComma + 1, buffer.position());
    }
}

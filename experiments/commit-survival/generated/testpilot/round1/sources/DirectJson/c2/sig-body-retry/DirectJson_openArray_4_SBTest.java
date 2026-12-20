package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;

/**
 * Tests the behaviour of {@link DirectJson#openArray(String)}.
 * The method should:
 * <ul>
 *   <li>write the supplied string as a JSON string</li>
 *   <li>write the entry separator (the ':' that separates a name from its value)</li>
 *   <li>append the {@code OPEN_ARR} token ('[') to the underlying buffer</li>
 * </ul>
 */
public class DirectJson_openArray_4_SBTest {

    @Test
    public void testOpenArray() throws Exception {
        // Prepare a buffer that DirectJson will write into.
        ByteBuffer buffer = ByteBuffer.allocate(128);
        DirectJson directJson = new DirectJson(); // use the no‑arg constructor

        // Inject the buffer into the DirectJson instance via reflection (the field is private).
        Field bufField = DirectJson.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        bufField.set(directJson, buffer);

        // Obtain the private static constant that represents the '[' token.
        Field openArrField = DirectJson.class.getDeclaredField("OPEN_ARR");
        openArrField.setAccessible(true);
        byte openArrToken = openArrField.getByte(null); // static field

        // The key we will pass to openArray.
        String key = "myKey";

        // Invoke the method under test.
        directJson.openArray(key);

        // Flip the buffer so we can read what has been written.
        buffer.flip();
        byte[] written = new byte[buffer.remaining()];
        buffer.get(written);
        String json = new String(written, StandardCharsets.UTF_8);

        // 1. The last byte must be the OPEN_ARR token ('[').
        assertEquals("The buffer should end with the OPEN_ARR token '['",
                openArrToken, written[written.length - 1]);

        // 2. The key must appear quoted in the output.
        assertThat("The key must be written as a JSON string",
                json, Matchers.containsString('"' + key + '"'));

        // 3. The entry separator (':') must appear directly after the quoted key
        //    and before the '[' token.
        int bracketIdx = json.indexOf('[');
        assertTrue("The '[' token must be present in the output", bracketIdx > 0);
        // The character immediately before '[' should be ':' (the entry separator).
        char separator = json.charAt(bracketIdx - 1);
        assertEquals("The character before '[' must be the entry separator ':'",
                ':', separator);
    }
}

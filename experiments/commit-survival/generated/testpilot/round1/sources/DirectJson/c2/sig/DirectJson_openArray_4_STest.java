package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openArray_4_STest {

    @Test
    public void testOpenArray() {
        // Arrange: create a fresh DirectJson instance
        DirectJson json = new DirectJson();

        // Act: open an array with a specific name
        json.openArray("myArray");

        // Assert: the internal JSON representation should contain exactly the expected fragment
        // DirectJson writes the name, a colon and an opening square bracket without surrounding braces.
        assertEquals("\"myArray\":[", json.toString());
    }
}

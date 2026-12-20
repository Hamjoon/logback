package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.lang.reflect.Field;

/**
 * Fixed test for DirectJson.openArray() when called twice without closing the first array.
 * The original test failed because DirectJson in this project only provides a no‑arg constructor.
 * The test now creates the instance with the no‑arg constructor and injects the
 * {@link StringWriter} into the private {@code writer} field via reflection.
 */
public class DirectJson_openArray_2_STest {

    @Test
    public void testOpenArray() throws Exception {
        // Arrange: a StringWriter to capture the JSON output
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(); // no‑arg constructor

        // Inject the writer into the DirectJson instance using reflection
        Field writerField = DirectJson.class.getDeclaredField("writer");
        writerField.setAccessible(true);
        writerField.set(directJson, writer);

        // Act: open the first array
        directJson.openArray();

        // Assert: the writer should contain exactly the opening bracket
        assertEquals("[", writer.toString());

        // Act: open a second array without closing the first one.
        // According to DirectJson's contract, a comma is emitted before a new
        // structural element if one has already been written.
        directJson.openArray();

        // Assert: the writer now contains the first opening bracket,
        // a comma separator, and the second opening bracket.
        assertEquals("[,[", writer.toString());
    }
}

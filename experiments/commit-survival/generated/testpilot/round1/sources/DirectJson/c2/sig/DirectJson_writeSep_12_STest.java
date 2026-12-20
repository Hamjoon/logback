package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code writeSep()} method of {@link DirectJson}.
 *
 * The test builds a simple JSON array by writing the first element,
 * invoking {@code writeSep()}, writing the second element and finally
 * closing the array. The expected output is {@code [1,2]}, which
 * proves that {@code writeSep()} correctly emits a comma separator.
 */
public class DirectJson_writeSep_12_STest {

    @Test
    public void testWriteSep() throws Exception {
        // Arrange: a byte buffer to capture the JSON output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DirectJson json = new DirectJson(baos);

        // Act: build a JSON array with two numbers, inserting a separator manually
        json.writeStartArray();   // writes '['
        json.writeNumber(1);      // writes '1'
        json.writeSep();          // should write ','
        json.writeNumber(2);      // writes '2'
        json.writeEndArray();     // writes ']'

        // Assert: the resulting JSON string must contain the comma separator
        String result = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("[1,2]", result);
    }
}

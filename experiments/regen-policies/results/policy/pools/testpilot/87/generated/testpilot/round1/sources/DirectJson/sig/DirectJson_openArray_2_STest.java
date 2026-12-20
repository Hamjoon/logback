package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

public class DirectJson_openArray_2_STest {

    @Test
    public void testOpenArray() {
        // Arrange: a StringWriter to capture the JSON output
        StringWriter writer = new StringWriter();
        DirectJson directJson = new DirectJson(writer);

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

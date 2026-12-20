package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openObject_1_STest {

    @Test
    public void testOpenObject() {
        // Arrange: a StringBuilder to capture the JSON output
        StringBuilder sb = new StringBuilder();
        DirectJson json = new DirectJson(sb);

        // Act: open an object, write a single field/value pair and close the object
        json.openObject();
        json.writeFieldName("foo");
        json.writeString("bar");
        json.closeObject();

        // Assert: the produced JSON matches the expected minimal representation
        assertEquals("{\"foo\":\"bar\"}", sb.toString());
    }
}

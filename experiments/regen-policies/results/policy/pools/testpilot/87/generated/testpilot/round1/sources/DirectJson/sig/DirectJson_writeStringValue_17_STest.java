package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeStringValue_17_STest {

    @Test
    public void testWriteStringValue() throws Exception {
        // Simple key/value pair
        StringBuilder sb1 = new StringBuilder();
        DirectJson json1 = new DirectJson(sb1);
        json1.writeStartObject();
        json1.writeStringValue("key", "value");
        json1.writeEndObject();
        assertEquals("{\"key\":\"value\"}", sb1.toString());

        // Value containing characters that must be escaped in JSON
        StringBuilder sb2 = new StringBuilder();
        DirectJson json2 = new DirectJson(sb2);
        json2.writeStartObject();
        json2.writeStringValue("escaped", "He said \"Hello\" \\ test");
        json2.writeEndObject();
        // Expected JSON: {"escaped":"He said \"Hello\" \\ test"}
        // In a Java string the backslashes and quotes themselves must be escaped.
        String expectedEscaped = "{\"escaped\":\"He said \\\"Hello\\\" \\\\ test\"}";
        assertEquals(expectedEscaped, sb2.toString());

        // Multiple consecutive calls to ensure commas are inserted correctly
        StringBuilder sb3 = new StringBuilder();
        DirectJson json3 = new DirectJson(sb3);
        json3.writeStartObject();
        json3.writeStringValue("first", "1");
        json3.writeStringValue("second", "2");
        json3.writeStringValue("third", "3");
        json3.writeEndObject();
        assertEquals("{\"first\":\"1\",\"second\":\"2\",\"third\":\"3\"}", sb3.toString());
    }
}

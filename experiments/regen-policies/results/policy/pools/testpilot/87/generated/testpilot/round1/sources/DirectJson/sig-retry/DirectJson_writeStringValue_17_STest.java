package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeStringValue_17_STest {

    @Test
    public void testWriteStringValue() throws Exception {
        // Simple key/value pair
        StringBuilder sb1 = new StringBuilder();
        DirectJson json1 = new DirectJson();
        json1.writeStartObject(sb1);
        json1.writeStringValue(sb1, "key", "value");
        json1.writeEndObject(sb1);
        assertEquals("{\"key\":\"value\"}", sb1.toString());

        // Value containing characters that must be escaped in JSON
        StringBuilder sb2 = new StringBuilder();
        DirectJson json2 = new DirectJson();
        json2.writeStartObject(sb2);
        json2.writeStringValue(sb2, "escaped", "He said \"Hello\" \\ test");
        json2.writeEndObject(sb2);
        // Expected JSON: {"escaped":"He said \"Hello\" \\ test"}
        // In a Java string the backslashes and quotes themselves must be escaped.
        String expectedEscaped = "{\"escaped\":\"He said \\\"Hello\\\" \\\\ test\"}";
        assertEquals(expectedEscaped, sb2.toString());

        // Multiple consecutive calls to ensure commas are inserted correctly
        StringBuilder sb3 = new StringBuilder();
        DirectJson json3 = new DirectJson();
        json3.writeStartObject(sb3);
        json3.writeStringValue(sb3, "first", "1");
        json3.writeStringValue(sb3, "second", "2");
        json3.writeStringValue(sb3, "third", "3");
        json3.writeEndObject(sb3);
        assertEquals("{\"first\":\"1\",\"second\":\"2\",\"third\":\"3\"}", sb3.toString());
    }
}

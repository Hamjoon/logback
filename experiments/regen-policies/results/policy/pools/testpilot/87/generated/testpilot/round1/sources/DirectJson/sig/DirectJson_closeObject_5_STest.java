package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#closeObject()}.
 */
public class DirectJson_closeObject_5_STest {

    @Test
    public void testCloseObject() throws Exception {
        // 1. Closing an empty object should produce "{}"
        StringWriter writer1 = new StringWriter();
        DirectJson json1 = new DirectJson(writer1);
        json1.openObject();
        json1.closeObject();
        assertEquals("{}", writer1.toString());

        // 2. Closing an object that already contains a field should produce a well‑formed JSON object
        StringWriter writer2 = new StringWriter();
        DirectJson json2 = new DirectJson(writer2);
        json2.openObject();
        json2.writeString("name", "bob");   // writes: "name":"bob"
        json2.closeObject();
        assertEquals("{\"name\":\"bob\"}", writer2.toString());
    }
}

package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DirectJson#closeObject()}.
 */
public class DirectJson_closeObject_5_STest {

    @Test
    public void testCloseObject() throws Exception {
        // 1. Closing an empty object should produce "{}"
        DirectJson json1 = new DirectJson();
        json1.openObject();
        json1.closeObject();
        assertEquals("{}", json1.toString());

        // 2. Closing an object that already contains a field should produce a well‑formed JSON object
        DirectJson json2 = new DirectJson();
        json2.openObject();
        json2.writeFieldName("name");
        json2.writeString("bob");   // writes: "name":"bob"
        json2.closeObject();
        assertEquals("{\"name\":\"bob\"}", json2.toString());
    }
}

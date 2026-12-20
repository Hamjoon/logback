package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openObject_3_STest {

    @Test
    public void testOpenObject() {
        // Test with a null field name – should just open a JSON object
        DirectJson djNull = new DirectJson();
        djNull.openObject(null);
        assertEquals("{", djNull.toString());

        // Test with a non‑null field name – should write the field name followed by an opening brace
        DirectJson djName = new DirectJson();
        djName.openObject("myField");
        assertEquals("\"myField\":{", djName.toString());
    }
}

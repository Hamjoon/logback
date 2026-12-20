package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openObject_3_STest {

    @Test
    public void testOpenObject() {
        // Test with a null field name – should just open a JSON object
        StringBuilder sbNull = new StringBuilder();
        DirectJson djNull = new DirectJson(sbNull);
        djNull.openObject(null);
        assertEquals("{", sbNull.toString());

        // Test with a non‑null field name – should write the field name followed by an opening brace
        StringBuilder sbName = new StringBuilder();
        DirectJson djName = new DirectJson(sbName);
        djName.openObject("myField");
        assertEquals("\"myField\":{", sbName.toString());
    }
}

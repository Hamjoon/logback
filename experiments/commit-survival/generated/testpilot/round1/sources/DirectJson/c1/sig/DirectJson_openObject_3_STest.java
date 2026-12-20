package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openObject_3_STest {

    @Test
    public void testOpenObject() {
        // 1. When a non‑null name is supplied the output must be {"name":{
        DirectJson jsonWithName = new DirectJson();
        jsonWithName.openObject("myKey");
        assertEquals("{\"myKey\":{", jsonWithName.toString());

        // 2. When a null name is supplied the output must be just {
        DirectJson jsonWithoutName = new DirectJson();
        jsonWithoutName.openObject(null);
        assertEquals("{", jsonWithoutName.toString());

        // 3. Subsequent calls should correctly prepend a comma separator
        DirectJson jsonMultiple = new DirectJson();
        jsonMultiple.openObject("first");
        jsonMultiple.openObject("second");
        // Expected: {"first":{"second":{
        assertEquals("{\"first\":{\"second\":{", jsonMultiple.toString());
    }
}

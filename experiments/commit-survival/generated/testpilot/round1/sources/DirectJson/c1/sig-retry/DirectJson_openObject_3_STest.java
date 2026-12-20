package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openObject_3_STest {

    /**
     * Helper that extracts the JSON text from a {@link DirectJson} instance.
     * In recent Logback versions {@link DirectJson} does not override {@code toString()},
     * but provides {@code getJsonString()} for retrieving the generated content.
     */
    private static String jsonString(DirectJson json) {
        // DirectJson exposes its buffer via getJsonString(); if that method ever
        // disappears the test can be adapted to use the appropriate accessor.
        return json.getJsonString();
    }

    @Test
    public void testOpenObject() {
        // 1. When a non‑null name is supplied the output must be {"name":{
        DirectJson jsonWithName = new DirectJson();
        jsonWithName.openObject("myKey");
        assertEquals("{\"myKey\":{", jsonString(jsonWithName));

        // 2. When a null name is supplied the output must be just {
        DirectJson jsonWithoutName = new DirectJson();
        jsonWithoutName.openObject(null);
        assertEquals("{", jsonString(jsonWithoutName));

        // 3. Subsequent calls should correctly prepend a comma separator
        DirectJson jsonMultiple = new DirectJson();
        jsonMultiple.openObject("first");
        jsonMultiple.openObject("second");
        // Expected: {"first":{"second":{
        assertEquals("{\"first\":{\"second\":{", jsonString(jsonMultiple));
    }
}

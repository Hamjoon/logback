package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getCopyOfPropertyMap_28_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Create a fresh interpretation context
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // Populate it with a couple of properties using the public API
        mic.putProperty("firstKey", "firstValue");
        mic.putProperty("secondKey", "secondValue");

        // Obtain a copy of the internal property map
        Map<String, String> copy = mic.getCopyOfPropertyMap();

        // Verify that the copy contains exactly the entries we added
        assertEquals("Copy should contain two entries", 2, copy.size());
        assertEquals("firstValue", copy.get("firstKey"));
        assertEquals("secondValue", copy.get("secondKey"));

        // Modify the returned copy and ensure it does NOT affect the original context
        copy.put("thirdKey", "thirdValue");
        assertNull("Original context must not see the new key added to the copy",
                mic.getProperty("thirdKey"));

        // Change a value in the original context after the copy was taken
        mic.putProperty("firstKey", "newFirstValue");
        // The copy must still hold the old value (snapshot semantics)
        assertEquals("Copy must retain the original value for firstKey",
                "firstValue", copy.get("firstKey"));
        // The context should reflect the updated value
        assertEquals("Context must reflect the updated value for firstKey",
                "newFirstValue", mic.getProperty("firstKey"));
    }
}

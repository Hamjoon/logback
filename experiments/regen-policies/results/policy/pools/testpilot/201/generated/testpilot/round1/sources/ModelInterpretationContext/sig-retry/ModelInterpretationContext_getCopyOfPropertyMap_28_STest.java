package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getCopyOfPropertyMap_28_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a real Context and a ModelInterpretationContext instance
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act & Assert: initially the property map should be empty
        Map<String, String> copy1 = mic.getCopyOfPropertyMap();
        assertTrue("Property map should be empty initially", copy1.isEmpty());

        // Add a property to the underlying context (the MIC delegates to this context)
        context.putProperty("testKey", "testValue");

        // Retrieve a copy and verify it contains the new entry
        Map<String, String> copy2 = mic.getCopyOfPropertyMap();
        assertEquals("Copy should contain exactly one entry", 1, copy2.size());
        assertEquals("Value should match the one put into the context", "testValue", copy2.get("testKey"));

        // Ensure the returned map is a copy, not the internal map itself
        assertNotSame("Returned map must be a new instance each call", copy1, copy2);

        // Mutate the returned map and verify the internal state is unchanged
        copy2.put("anotherKey", "anotherValue");
        Map<String, String> copy3 = mic.getCopyOfPropertyMap();
        assertFalse("Internal map must not contain the key added to the copy", copy3.containsKey("anotherKey"));
        assertEquals("Internal map must still contain the original key", "testValue", copy3.get("testKey"));
    }
}

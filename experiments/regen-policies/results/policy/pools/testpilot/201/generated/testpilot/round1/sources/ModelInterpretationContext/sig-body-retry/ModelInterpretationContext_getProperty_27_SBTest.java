package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getProperty_27_SBTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a real Context and a ModelInterpretationContext
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "test.key";
        String expectedValue = "testValue";

        // Set the property on the ModelInterpretationContext (not directly on the Context)
        // ModelInterpretationContext inherits the putProperty method from its superclass.
        mic.putProperty(key, expectedValue);

        // Act & Assert: the property should be retrieved via getProperty
        assertEquals("The property value should be returned correctly",
                expectedValue, mic.getProperty(key));

        // Also verify that a non‑existent key yields null
        assertNull("Non‑existent keys should return null", mic.getProperty("unknown.key"));
    }
}

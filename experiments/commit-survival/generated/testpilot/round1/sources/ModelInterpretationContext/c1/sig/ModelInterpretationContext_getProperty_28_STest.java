package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getProperty_28_STest {

    @Test
    public void testGetProperty() {
        // Arrange: create a real Context and set a property on it
        Context context = new ContextBase();
        String key = "test.key";
        String expectedValue = "testValue";
        context.putProperty(key, expectedValue);

        // Act: create the ModelInterpretationContext with the above Context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Assert: the property should be retrievable via getProperty
        assertEquals("Property value should be returned from the underlying Context",
                expectedValue, mic.getProperty(key));

        // Also verify that a non‑existent key yields null
        assertNull("Non‑existent property should return null", mic.getProperty("non.existent"));
    }
}

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getProperty_27_SBTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a real Context and set a known property
        Context context = new ContextBase();
        String key = "test.key";
        String expectedValue = "testValue";
        context.putProperty(key, expectedValue);

        // Act: create the ModelInterpretationContext with this context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Assert: the property should be retrieved via getProperty
        assertEquals("The property value should be returned correctly",
                expectedValue, mic.getProperty(key));

        // Also verify that a non‑existent key yields null
        assertNull("Non‑existent keys should return null", mic.getProperty("unknown.key"));
    }
}

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getProperty_27_STest {

    @Test
    public void testGetProperty() {
        // Create a real Context implementation and set a property on it
        ContextBase context = new ContextBase();
        context.putProperty("ctxKey", "ctxValue");

        // Create the ModelInterpretationContext with the above context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Set a property directly on the ModelInterpretationContext
        // The correct method for adding a local property is addProperty
        mic.addProperty("localKey", "localValue");

        // 1. Property defined locally should be returned
        assertEquals("localValue", mic.getProperty("localKey"));

        // 2. Property defined only in the underlying Context should be returned
        assertEquals("ctxValue", mic.getProperty("ctxKey"));

        // 3. Unknown property should return null
        assertNull(mic.getProperty("nonExistingKey"));
    }
}

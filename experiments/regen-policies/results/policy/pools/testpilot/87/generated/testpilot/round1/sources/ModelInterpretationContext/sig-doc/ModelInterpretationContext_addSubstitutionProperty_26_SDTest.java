package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addSubstitutionProperty_26_SDTest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a simple Context and the ModelInterpretationContext under test
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Pre‑condition: the property must not be present
        assertNull("Property should be absent before addition", mic.getProperty("myKey"));

        // Act: add a substitution property
        mic.addSubstitutionProperty("myKey", "myValue");

        // Assert: the property is now stored and can be retrieved
        assertEquals("myValue", mic.getProperty("myKey"));

        // Act: overwrite the same property with a new value
        mic.addSubstitutionProperty("myKey", "newValue");

        // Assert: the new value replaces the old one
        assertEquals("newValue", mic.getProperty("myKey"));
    }
}

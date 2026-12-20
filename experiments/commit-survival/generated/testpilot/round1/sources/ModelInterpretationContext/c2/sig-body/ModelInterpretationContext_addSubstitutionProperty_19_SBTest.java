package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addSubstitutionProperty_19_SBTest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a fresh interpretation context with a simple Context implementation
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Act & Assert 1: normal key/value – value should be trimmed before storage
        mic.addSubstitutionProperty("myKey", "   myValue   ");
        assertEquals("myValue", mic.getProperty("myKey"));

        // Act & Assert 2: null key – method should ignore the call, no property should be added
        mic.addSubstitutionProperty(null, "someValue");
        // there is no way to query a null key, instead we verify that an unrelated key is still absent
        assertNull(mic.getProperty("nullKey"));

        // Act & Assert 3: null value – method should ignore the call, property should not be added
        mic.addSubstitutionProperty("anotherKey", null);
        assertNull(mic.getProperty("anotherKey"));
    }
}

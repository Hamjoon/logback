package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class ModelInterpretationContext_addSubstitutionProperty_26_STest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add a substitution property
        String key = "testKey";
        String value = "testValue";
        mic.addSubstitutionProperty(key, value);

        // Assert: the property can be retrieved from the internal map
        // ModelInterpretationContext does not expose a direct getter for a single property,
        // but it provides access to the whole map via getSubstitutionPropertyMap().
        assertEquals("The value retrieved should match the one that was added",
                value, mic.getSubstitutionPropertyMap().get(key));
    }
}

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class ModelInterpretationContext_addSubstitutionProperty_26_SBDTest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add a substitution property and verify that it can be resolved
        mic.addSubstitutionProperty("myKey", "myValue");
        String firstResolution = mic.substitute("${myKey}");

        // Assert: the property is correctly substituted
        assertEquals("myValue", firstResolution);

        // Act: overwrite the same property with a new value
        mic.addSubstitutionProperty("myKey", "newValue");
        String secondResolution = mic.substitute("${myKey}");

        // Assert: the new value replaces the old one
        assertEquals("newValue", secondResolution);
    }
}

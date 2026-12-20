package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addSubstitutionProperty_19_STest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Act: add a substitution property
        mic.addSubstitutionProperty("myKey", "myValue");

        // Assert: the property can be retrieved and matches the value supplied
        assertEquals("myValue", mic.getSubstitutionProperty("myKey"));

        // Act: add another property with a different key
        mic.addSubstitutionProperty("anotherKey", "anotherValue");

        // Assert: both properties are present
        assertEquals("myValue", mic.getSubstitutionProperty("myKey"));
        assertEquals("anotherValue", mic.getSubstitutionProperty("anotherKey"));

        // Act: overwrite an existing key
        mic.addSubstitutionProperty("myKey", "newValue");

        // Assert: the value for the key is updated
        assertEquals("newValue", mic.getSubstitutionProperty("myKey"));
    }
}

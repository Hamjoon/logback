package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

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
        Map<String, String> props = mic.getSubstitutionPropertyMap();
        assertEquals("myValue", props.get("myKey"));

        // Act: add another property with a different key
        mic.addSubstitutionProperty("anotherKey", "anotherValue");

        // Assert: both properties are present
        props = mic.getSubstitutionPropertyMap(); // refresh reference in case the map is mutable
        assertEquals("myValue", props.get("myKey"));
        assertEquals("anotherValue", props.get("anotherKey"));

        // Act: overwrite an existing key
        mic.addSubstitutionProperty("myKey", "newValue");

        // Assert: the value for the key is updated
        props = mic.getSubstitutionPropertyMap();
        assertEquals("newValue", props.get("myKey"));
    }
}

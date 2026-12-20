package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class ModelInterpretationContext_addSubstitutionProperty_19_SBTest {

    @Test
    public void testAddSubstitutionProperty() throws Exception {
        // Arrange: mock a Context (the concrete type is not used by the method under test)
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to obtain the private properties map
        Field mapField = ModelInterpretationContext.class.getDeclaredField("propertiesMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> propertiesMap = (Map<String, String>) mapField.get(mic);

        // Ensure the map starts empty
        assertTrue("Map should be empty before any calls", propertiesMap.isEmpty());

        // Act & Assert: null key is ignored
        mic.addSubstitutionProperty(null, "value");
        assertTrue("Map should remain empty when key is null", propertiesMap.isEmpty());

        // Act & Assert: null value is ignored
        mic.addSubstitutionProperty("key", null);
        assertTrue("Map should remain empty when value is null", propertiesMap.isEmpty());

        // Act: normal insertion with surrounding spaces in the value
        mic.addSubstitutionProperty("myKey", "   myValue   ");

        // Assert: the entry is stored and the value is trimmed
        assertThat("Map should contain exactly one entry", propertiesMap.entrySet(), hasSize(1));
        assertThat("Stored value should be trimmed", propertiesMap.get("myKey"), equalTo("myValue"));

        // Act: overwrite existing key with a new trimmed value
        mic.addSubstitutionProperty("myKey", "  newValue  ");

        // Assert: value is updated and still trimmed
        assertThat("Map should still contain exactly one entry after overwrite", propertiesMap.entrySet(), hasSize(1));
        assertThat("Stored value should be updated and trimmed", propertiesMap.get("myKey"), equalTo("newValue"));
    }
}

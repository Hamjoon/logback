package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addSubstitutionProperty_19_SBDTest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a fresh interpretation context
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Helper to fetch the internal substitution map
        Map<String, String> subMap = mic.getSubstitutionPropertyMap();

        // Act & Assert: normal addition – value should be trimmed
        mic.addSubstitutionProperty("key1", "  value1  ");
        assertEquals("value1", subMap.get("key1"));

        // Act & Assert: overwriting an existing key replaces the value
        mic.addSubstitutionProperty("key1", "newValue");
        assertEquals("newValue", subMap.get("key1"));

        // Act & Assert: null key is ignored – no entry should be created
        mic.addSubstitutionProperty(null, "someValue");
        assertFalse(subMap.containsKey(null));
        assertNull(subMap.get(null));

        // Act & Assert: null value is ignored – existing map must not contain the key
        mic.addSubstitutionProperty("key2", null);
        assertFalse(subMap.containsKey("key2"));
        assertNull(subMap.get("key2"));
    }
}

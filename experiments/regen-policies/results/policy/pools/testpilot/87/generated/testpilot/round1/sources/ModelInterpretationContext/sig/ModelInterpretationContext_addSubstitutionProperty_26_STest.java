package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class ModelInterpretationContext_addSubstitutionProperty_26_STest {

    @Test
    public void testAddSubstitutionProperty() throws Exception {
        // Arrange: create a minimal Context implementation (can be a mock)
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add a substitution property
        String key = "myKey";
        String value = "myValue";
        mic.addSubstitutionProperty(key, value);

        // Assert: the internal map must contain the entry.
        // The map is private; we reach it via reflection.
        Field mapField = ModelInterpretationContext.class.getDeclaredField("substitutionProperties");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) mapField.get(mic);

        assertNotNull("Substitution properties map should not be null", map);
        assertTrue("Map should contain the added key", map.containsKey(key));
        assertEquals("Map should contain the correct value for the key", value, map.get(key));
    }
}

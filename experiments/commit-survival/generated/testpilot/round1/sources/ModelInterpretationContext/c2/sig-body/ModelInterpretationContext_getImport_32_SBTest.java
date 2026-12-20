package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getImport(String)}.
 */
public class ModelInterpretationContext_getImport_32_SBTest {

    @Test
    public void testGetImport() {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Populate the import map via the public API
        mic.addImport("stemA", "com.example.ClassA");
        mic.addImport("stemB", "org.sample.ClassB");

        // Act & Assert

        // 1. Null input should return null
        assertNull("getImport(null) should return null", mic.getImport(null));

        // 2. Stem that is not present in the import map should be returned unchanged
        String unknownStem = "unknownStem";
        assertEquals("Stem not in map should be returned unchanged",
                unknownStem, mic.getImport(unknownStem));

        // 3. Stem that is present in the import map should return the mapped value
        assertEquals("Mapped value for stemA is incorrect",
                "com.example.ClassA", mic.getImport("stemA"));
        assertEquals("Mapped value for stemB is incorrect",
                "org.sample.ClassB", mic.getImport("stemB"));
    }
}

package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_30_STest {

    @Test
    public void testAddImport() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext instance. The class
        // does not require any special constructor arguments for the purpose
        // of testing addImport, so we can use the default constructor and set
        // a mock Context (the Context is not used by addImport itself).
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext();
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        mic.setContext(mockContext);               // required by the base class

        // -----------------------------------------------------------------
        // Act – add a first import and then a second import with the same stem
        // -----------------------------------------------------------------
        mic.addImport("stemA", "com.example.FirstClass");
        mic.addImport("stemB", "org.sample.SecondClass");
        // Adding a duplicate stem should replace the previous mapping
        mic.addImport("stemA", "com.example.ReplacedClass");

        // -----------------------------------------------------------------
        // Assert – use reflection to inspect the private import map.
        // The field name in Logback's source is "importMap".
        // -----------------------------------------------------------------
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        // Verify that the map contains exactly the expected entries
        assertEquals("Map should contain exactly two entries", 2, importMap.size());
        assertEquals("com.example.ReplacedClass", importMap.get("stemA"));
        assertEquals("org.sample.SecondClass", importMap.get("stemB"));
    }
}

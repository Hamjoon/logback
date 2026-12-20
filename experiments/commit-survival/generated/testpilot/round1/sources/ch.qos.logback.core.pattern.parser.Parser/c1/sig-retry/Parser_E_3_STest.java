package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link Parser#E()}.
 */
public class Parser_E_3_STest {

    @Test
    public void testE() throws Exception {
        // Arrange: a simple pattern containing a single conversion word
        Parser parser = new Parser("%msg");

        // Act: invoke the method under test
        Object node = parser.E();   // use Object because the concrete Node type is not public

        // Assert: the node must be non‑null and of the expected internal type
        assertNotNull("E() should return a non‑null node", node);
        // The concrete class name for a conversion specifier node ends with "ConverterNode"
        assertTrue("Node should be a ConverterNode",
                node.getClass().getSimpleName().endsWith("ConverterNode"));

        // Use reflection to verify that the parsed converter name is exactly "msg"
        Field converterNameField = node.getClass().getDeclaredField("converterName");
        converterNameField.setAccessible(true);
        String converterName = (String) converterNameField.get(node);
        assertEquals("Converter name parsed by E() should be 'msg'", "msg", converterName);
    }
}

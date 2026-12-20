package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;

import static org.junit.Assert.*;

public class Compiler_compile_1_SBTest {

    @Test
    public void testCompile() {
        // Build a simple literal node: %msg -> "hello"
        Node literalNode = new Node(Node.LITERAL, "hello");
        // No further nodes in the chain
        literalNode.next = null;

        // Create a Compiler with an empty converter map (no composite or simple keywords needed)
        // The Compiler constructor expects a Map<String,String>, so we pass an empty HashMap<String,String>
        Compiler<Object> compiler = new Compiler<>(literalNode,
                new HashMap<String, String>());

        // Provide a mock Context (required by ContextAwareBase)
        Context mockContext = Mockito.mock(Context.class);
        compiler.setContext(mockContext);

        // Execute the compile method
        Converter<Object> result = compiler.compile();

        // Verify that a LiteralConverter was produced and that it contains the expected literal
        assertNotNull("compile() should not return null", result);
        assertTrue("Result should be a LiteralConverter", result instanceof LiteralConverter);

        // The literal value is stored in a private field named 'literal' – access it via reflection
        try {
            java.lang.reflect.Field literalField = LiteralConverter.class.getDeclaredField("literal");
            literalField.setAccessible(true);
            String literalValue = (String) literalField.get(result);
            assertEquals("LiteralConverter should contain the original string", "hello", literalValue);
        } catch (Exception e) {
            fail("Unable to inspect LiteralConverter's literal field: " + e);
        }
    }
}

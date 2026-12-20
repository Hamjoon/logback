package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_compile_1_SBTest {

    /**
     * Verify that {@link Compiler#compile()} correctly builds a linked list of converters
     * from a simple parse tree consisting of a literal node followed by a simple keyword node.
     */
    @Test
    public void testCompile() {
        // ----- 1. Prepare a dummy DynamicConverter for the keyword "msg" -----
        class DummyConverter extends DynamicConverter<Object> {
            @Override
            public String convert(Object event) {
                return "dummy";
            }
        }

        // Map the keyword "msg" to the DummyConverter class
        Map<String, Class<? extends Converter<Object>>> converterMap = new HashMap<>();
        converterMap.put("msg", DummyConverter.class);

        // ----- 2. Build a minimal parse tree: LiteralNode -> SimpleKeywordNode -----
        // Literal node with the text "Hello"
        LiteralNode literalNode = new LiteralNode("Hello");

        // Simple keyword node with the conversion word "msg"
        SimpleKeywordNode keywordNode = new SimpleKeywordNode("msg");

        // Link the nodes (the parser builds a singly‑linked list via the 'next' field)
        literalNode.setNext(keywordNode);
        // The last node must have next == null (already true for a freshly created node)

        // ----- 3. Create the Compiler instance -----
        Compiler<Object> compiler = new Compiler<>(literalNode, converterMap);

        // Provide a (mocked) Context – the compiler only stores it for later use
        Context mockContext = Mockito.mock(Context.class);
        compiler.setContext(mockContext);

        // ----- 4. Execute compile() -----
        Converter<Object> head = compiler.compile();

        // ----- 5. Verify the resulting converter chain -----
        // The head must be a LiteralConverter containing "Hello"
        assertNotNull("Head of the converter chain should not be null", head);
        assertTrue("Head should be a LiteralConverter", head instanceof LiteralConverter);
        // The literal value is stored in a private field; we can verify via toString()
        // (LiteralConverter overrides toString() to return the literal text)
        assertEquals("Hello", head.toString());

        // The next converter must be our DummyConverter
        Converter<Object> second = ((ContextAwareBase) head).getNext();
        assertNotNull("Second converter should not be null", second);
        assertTrue("Second converter should be an instance of DummyConverter", second instanceof DummyConverter);

        // The chain should terminate after the dummy converter
        Converter<Object> third = ((ContextAwareBase) second).getNext();
        assertNull("There should be no further converters after the dummy one", third);
    }
}

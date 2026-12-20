package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_compile_1_SBTest {

    @Test
    public void testCompile() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a real Node instance (type = Node.LITERAL) that returns a known string.
        Node literalNode = new Node();
        literalNode.type = Node.LITERAL;
        String expectedLiteral = "Hello‑World";
        literalNode.value = expectedLiteral;
        literalNode.next = null; // end of list

        // Compiler expects a map of conversion words → class names.
        // For a literal node the map is irrelevant, so we pass an empty map.
        Map<String, String> emptyMap = Collections.emptyMap();

        Compiler<Object> compiler = new Compiler<>(literalNode, emptyMap);
        // No context is required for this simple test; the default (null) is fine.

        // ----- act -----------------------------------------------------------
        Converter<Object> result = compiler.compile();

        // ----- assert ---------------------------------------------------------
        // The result must be a LiteralConverter.
        assertNotNull("compile() should not return null", result);
        assertTrue("Result should be a LiteralConverter", result instanceof LiteralConverter);

        // Verify that the literal stored inside the converter matches the node value.
        // LiteralConverter stores the literal in a private field named "literal".
        Field literalField = LiteralConverter.class.getDeclaredField("literal");
        literalField.setAccessible(true);
        String actualLiteral = (String) literalField.get(result);
        assertEquals("LiteralConverter should contain the node's literal value",
                expectedLiteral, actualLiteral);
    }
}

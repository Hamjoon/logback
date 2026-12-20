package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Parser_parse_2_STest {

    @Test
    public void testParse() throws Exception {
        // Pattern containing a literal followed by a converter
        Parser parser = new Parser("Hello %msg");
        Object root = parser.parse();

        // Basic sanity check
        assertNotNull("Root node should not be null", root);

        // Access the (possibly non‑public) constants LITERAL and CONVERTER via reflection
        Class<?> parserClass = Parser.class;
        Field literalConst = parserClass.getDeclaredField("LITERAL");
        literalConst.setAccessible(true);
        int LITERAL = (int) literalConst.get(null);

        Field converterConst = parserClass.getDeclaredField("CONVERTER");
        converterConst.setAccessible(true);
        int CONVERTER = (int) converterConst.get(null);

        // Access the (possibly non‑public) fields of the node objects via reflection
        Class<?> nodeClass = root.getClass();

        Field typeField = nodeClass.getDeclaredField("type");
        typeField.setAccessible(true);
        Field valueField = nodeClass.getDeclaredField("value");
        valueField.setAccessible(true);
        Field nextField = nodeClass.getDeclaredField("next");
        nextField.setAccessible(true);

        // Verify the first node (literal)
        int rootType = (int) typeField.get(root);
        assertEquals("Root node should be a literal", LITERAL, rootType);
        String rootValue = (String) valueField.get(root);
        assertEquals("Literal value is incorrect", "Hello ", rootValue);

        // Verify the second node (converter)
        Object converterNode = nextField.get(root);
        assertNotNull("Converter node should not be null", converterNode);
        int convType = (int) typeField.get(converterNode);
        assertEquals("Node should be a converter", CONVERTER, convType);
        String convValue = (String) valueField.get(converterNode);
        assertEquals("Converter value is incorrect", "msg", convValue);

        // No further nodes should be present
        Object afterConverter = nextField.get(converterNode);
        assertNull("There should be no node after the converter", afterConverter);
    }
}

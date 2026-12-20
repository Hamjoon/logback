package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Parser_E_3_STest {

    @Test
    public void testE() throws Exception {
        // Simple literal pattern – the parser should produce a single node whose
        // converter is a LiteralConverter and whose next reference is null.
        Parser parser = new Parser("Hello");
        // E() returns a node of a private inner class; we treat it as an Object.
        Object node = parser.E();

        // Verify that a node was created
        assertNotNull("Parser.E() should return a non‑null node", node);

        // Use reflection to inspect the private fields of the node
        Class<?> nodeClass = node.getClass();

        // Verify that the converter attached to the node is a LiteralConverter
        Field converterField = nodeClass.getDeclaredField("converter");
        converterField.setAccessible(true);
        Object converter = converterField.get(node);
        assertTrue("The converter should be a LiteralConverter",
                converter instanceof LiteralConverter);

        // Verify that there is no subsequent node in the linked list
        Field nextField = nodeClass.getDeclaredField("next");
        nextField.setAccessible(true);
        Object next = nextField.get(node);
        assertNull("There should be no next node for a simple literal pattern", next);
    }
}

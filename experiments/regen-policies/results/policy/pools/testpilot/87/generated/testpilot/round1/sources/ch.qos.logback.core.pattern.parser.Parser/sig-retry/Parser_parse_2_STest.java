package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link Parser#parse()} method.
 */
public class Parser_parse_2_STest {

    @Test
    public void testParse() throws ScanException, NoSuchFieldException, IllegalAccessException {
        // A pattern without any conversion specifiers – it should be parsed as a single literal node.
        Parser parser = new Parser("Hello");
        Parser.Node head = parser.parse();

        // The head node must exist.
        assertNotNull("Parser returned a null node", head);

        // Using reflection to obtain the (package‑private) converter field of the node.
        Field converterField = Parser.Node.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        Object converter = converterField.get(head);

        // The converter must be a LiteralConverter (the class that handles plain text).
        assertNotNull("Converter inside the node is null", converter);
        assertEquals("Converter type is not LiteralConverter",
                "ch.qos.logback.core.pattern.LiteralConverter",
                converter.getClass().getName());

        // For a pattern consisting of only literal text there must be no further nodes.
        Field nextField = Parser.Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object next = nextField.get(head);
        assertNull("There should be no next node for a pure literal pattern", next);
    }
}

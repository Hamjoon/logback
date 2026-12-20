package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Parser_T_5_STest {

    /**
     * Helper that extracts the {@code getLiteral()} value from a parser node via reflection.
     */
    private static String getLiteral(Object node) throws Exception {
        Method m = node.getClass().getMethod("getLiteral");
        return (String) m.invoke(node);
    }

    /**
     * Helper that extracts the {@code getConverterClass()} value from a parser node via reflection.
     */
    private static Object getConverterClass(Object node) throws Exception {
        Method m = node.getClass().getMethod("getConverterClass");
        return m.invoke(node);
    }

    @Test
    public void testT() throws Exception {
        // 1. Pattern that contains a literal followed by a conversion specifier
        Parser parser1 = new Parser("Hello %msg");
        Object node1 = parser1.T();               // returns a parser node (type is package‑private)

        assertNotNull("Node should not be null", node1);
        // The literal part should be exactly "Hello "
        assertEquals("Literal text parsed incorrectly", "Hello ", getLiteral(node1));
        // No converter class should be associated with a literal node
        assertNull("Converter class should be null for a literal node", getConverterClass(node1));

        // Verify that the parser's internal cursor has moved to the position of the first '%'
        Field iField = Parser.class.getDeclaredField("i");
        iField.setAccessible(true);
        int cursorPos1 = (int) iField.get(parser1);
        assertEquals("Parser cursor should be positioned at the first '%'",
                "Hello ".length(), cursorPos1);

        // 2. Pattern that consists only of literal text (no conversion specifier)
        Parser parser2 = new Parser("Just text");
        Object node2 = parser2.T();

        assertNotNull("Node should not be null", node2);
        assertEquals("Literal text parsed incorrectly for whole‑string pattern",
                "Just text", getLiteral(node2));
        assertNull("Converter class should be null for a literal node", getConverterClass(node2));

        // Cursor should be at the end of the pattern string
        int cursorPos2 = (int) iField.get(parser2);
        assertEquals("Parser cursor should be at the end of the pattern",
                "Just text".length(), cursorPos2);
    }
}

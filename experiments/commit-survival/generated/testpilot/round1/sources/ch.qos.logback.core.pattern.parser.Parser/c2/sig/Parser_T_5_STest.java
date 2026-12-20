package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Parser_T_5_STest {

    @Test
    public void testT() throws Exception {
        // 1. Pattern that contains a literal followed by a conversion specifier
        Parser parser1 = new Parser("Hello %msg");
        Parser.Node node1 = parser1.T();

        assertNotNull("Node should not be null", node1);
        // The literal part should be exactly "Hello "
        assertEquals("Literal text parsed incorrectly", "Hello ", node1.getLiteral());
        // No converter class should be associated with a literal node
        assertNull("Converter class should be null for a literal node", node1.getConverterClass());

        // Verify that the parser's internal cursor has moved to the position of the first '%'
        Field iField = Parser.class.getDeclaredField("i");
        iField.setAccessible(true);
        int cursorPos1 = (int) iField.get(parser1);
        assertEquals("Parser cursor should be positioned at the first '%'",
                "Hello ".length(), cursorPos1);

        // 2. Pattern that consists only of literal text (no conversion specifier)
        Parser parser2 = new Parser("Just text");
        Parser.Node node2 = parser2.T();

        assertNotNull("Node should not be null", node2);
        assertEquals("Literal text parsed incorrectly for whole‑string pattern",
                "Just text", node2.getLiteral());
        assertNull("Converter class should be null for a literal node", node2.getConverterClass());

        // Cursor should be at the end of the pattern string
        int cursorPos2 = (int) iField.get(parser2);
        assertEquals("Parser cursor should be at the end of the pattern",
                "Just text".length(), cursorPos2);
    }
}

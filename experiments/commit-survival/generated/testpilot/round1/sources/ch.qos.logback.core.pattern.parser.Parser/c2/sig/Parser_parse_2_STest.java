package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Parser_parse_2_STest {

    /**
     * Tests that {@link Parser#parse()} correctly builds a node tree for a valid pattern
     * and that it throws a {@link ScanException} for an invalid pattern.
     */
    @Test
    public void testParse() throws Exception {
        // ---------- valid pattern ----------
        Parser parser = new Parser("%msg%n");
        Parser.Node root = parser.parse();
        assertNotNull("Root node must not be null", root);

        // The root node itself is a dummy node; the first real child holds the first converter.
        Parser.Node first = (Parser.Node) getField(root, "child");
        assertNotNull("First child (msg converter) must not be null", first);
        assertEquals("First node must be a CONVERTER", Parser.CONVERTER, getIntField(first, "type"));
        assertEquals("Converter name must be 'msg'", "msg", getStringField(first, "value"));

        // The next node should be the literal representing a line separator.
        Parser.Node second = (Parser.Node) getField(first, "next");
        assertNotNull("Second node (line separator literal) must not be null", second);
        assertEquals("Second node must be a LITERAL", Parser.LITERAL, getIntField(second, "type"));
        assertEquals("Literal value must be the line separator",
                CoreConstants.LINE_SEPARATOR, getStringField(second, "value"));

        // No further nodes should exist.
        assertNull("There should be no third node", getField(second, "next"));

        // ---------- invalid pattern ----------
        try {
            new Parser("%").parse();
            fail("Expected ScanException for malformed pattern");
        } catch (ScanException e) {
            // Expected path – the parser should reject a stray '%' with no conversion word.
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("Unexpected end of pattern"));
        }
    }

    // -------------------------------------------------------------------------
    // Helper reflection utilities (kept private to avoid polluting the test API)
    // -------------------------------------------------------------------------

    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static int getIntField(Object target, String name) throws Exception {
        return (int) getField(target, name);
    }

    private static String getStringField(Object target, String name) throws Exception {
        return (String) getField(target, name);
    }
}

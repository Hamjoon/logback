package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Parser;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_parse_2_SBTest {

    @Test
    public void testParse() throws ScanException {
        // Pattern uses the %replace composite converter with a literal child.
        Parser parser = new Parser("%replace(Hello){'l','x'}");
        Parser.Node root = parser.parse();

        // Basic sanity checks
        assertNotNull("Root node should not be null", root);

        // ---- Verify the root converter is a ReplacingCompositeConverter ----
        Object rootConverter = getField(root, "converter");
        assertTrue("Root converter should be a ReplacingCompositeConverter",
                rootConverter instanceof ReplacingCompositeConverter);
        ReplacingCompositeConverter<?> rcc = (ReplacingCompositeConverter<?>) rootConverter;

        // The replace options are the regex and the replacement string.
        // They are stored in a protected List<String> field (named either "optionList" or "options").
        @SuppressWarnings("unchecked")
        List<String> options = (List<String>) getFirstExistingField(rcc, "optionList", "options");
        assertNotNull("Option list should not be null", options);
        assertEquals("First option (regex) should be 'l'", "l", options.get(0));
        assertEquals("Second option (replacement) should be 'x'", "x", options.get(1));

        // ---- Verify the child node holds the literal "Hello" ----
        Object childNode = getField(root, "child");
        assertNotNull("Child node of the replace converter should not be null", childNode);

        Object childConverter = getField(childNode, "converter");
        assertTrue("Child converter should be a LiteralConverter",
                childConverter instanceof LiteralConverter);
        LiteralConverter lc = (LiteralConverter) childConverter;

        // The literal stored in the converter must match the text inside the replace parentheses.
        String literal = (String) getField(lc, "literal");
        assertEquals("Literal text should be 'Hello'", "Hello", literal);
    }

    /**
     * Utility method to read a (possibly private) field via reflection.
     *
     * @param target the object from which to read the field
     * @param name   the field name
     * @return the field value
     */
    private static Object getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException e) {
            // Some Node implementations expose the child node via a field named "next" when there is no explicit "child".
            // Fall back to trying "next" for robustness.
            try {
                Field f = target.getClass().getDeclaredField("next");
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to access field '" + name + "' on " + target.getClass(), ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + name + "' on " + target.getClass(), e);
        }
    }

    /**
     * Tries to obtain the value of the first field that exists among the supplied names.
     *
     * @param target the object from which to read the field
     * @param names  possible field names, tried in order
     * @return the field value
     */
    private static Object getFirstExistingField(Object target, String... names) {
        for (String name : names) {
            try {
                return getField(target, name);
            } catch (RuntimeException ignored) {
                // try next name
            }
        }
        throw new RuntimeException("None of the fields " + String.join(", ", names) +
                " could be found on " + target.getClass());
    }
}

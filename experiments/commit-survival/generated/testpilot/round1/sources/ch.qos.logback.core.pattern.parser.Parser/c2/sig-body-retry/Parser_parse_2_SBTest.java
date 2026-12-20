package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Parser_parse_2_SBTest {

    @Test
    public void testParse() throws ScanException, NoSuchFieldException, IllegalAccessException {
        // Simple pattern containing a single conversion word.
        // The core parser knows the %msg conversion (MessageConverter) via the default
        // conversion rule set that lives in the core package.
        Parser parser = new Parser("%msg");
        Object node = parser.parse();   // use Object to avoid compile‑time dependency on the inner class

        // The parse method must never return null for a syntactically correct pattern.
        assertNotNull("The root node should not be null", node);

        // The node should carry a concrete Converter type.
        Field typeField = node.getClass().getDeclaredField("type");
        typeField.setAccessible(true);
        Class<?> type = (Class<?>) typeField.get(node);
        assertNotNull("The node's type should be set", type);
        assertTrue("The node's type must be a subclass of Converter",
                Converter.class.isAssignableFrom(type));

        // For a pattern consisting of a single conversion word there must be no
        // subsequent sibling nodes.
        Field nextField = node.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object next = nextField.get(node);
        assertNull("There should be no next sibling node for a single conversion", next);

        // The node should not have any child nodes because %msg does not contain
        // nested conversion specifications.
        Field childField = node.getClass().getDeclaredField("child");
        childField.setAccessible(true);
        Object child = childField.get(node);
        assertNull("The node should not have a child node for %msg", child);
    }
}

package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for the {@code T()} method of {@link Parser}.
 * The test verifies that literal text (including escaped percent signs) is
 * correctly turned into a {@link Parser.Node} whose stored value matches the
 * expected literal.
 */
public class Parser_T_5_STest {

    @Test
    public void testT() throws Exception {
        // 1. Simple literal without any '%' characters.
        Parser parser1 = new Parser("abc");
        Parser.Node node1 = parser1.T();
        assertNotNull("Node should not be null for simple literal", node1);
        Object value1 = extractNodeValue(node1);
        assertEquals("Literal value should be exactly the input string", "abc", value1);

        // 2. Literal containing an escaped percent sign (\"%%\" should become \"%\").
        Parser parser2 = new Parser("%%");
        Parser.Node node2 = parser2.T();
        assertNotNull("Node should not be null for escaped percent literal", node2);
        Object value2 = extractNodeValue(node2);
        assertEquals("Escaped percent should be unescaped to a single percent sign", "%", value2);
    }

    /**
     * Helper that extracts the stored value from a {@link Parser.Node}.
     * The {@code Node} class does not expose a public accessor in the
     * compiled JAR, so we fall back to reflection (first trying a
     * {@code getValue()} method, then a {@code value} field).
     */
    private static Object extractNodeValue(Parser.Node node) throws Exception {
        // Try a public getValue() method first
        try {
            Method getValueMethod = node.getClass().getMethod("getValue");
            return getValueMethod.invoke(node);
        } catch (NoSuchMethodException ignored) {
            // Fall back to a private field named "value"
            Field valueField = node.getClass().getDeclaredField("value");
            valueField.setAccessible(true);
            return valueField.get(node);
        }
    }
}
